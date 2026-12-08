-- MP-701: create_multisourcing_group_tables
-- Created by ./scripts/new-migration at 2026-10-23T09:22:28Z (UTC).
-- Write the SQL below. Never rename this file. Once it has been pushed it is immutable:
-- correct it with a new migration from ./scripts/new-migration (docs/FLYWAY-AND-PR-PREVIEWS.md).
-- ============================================
-- V035: Multisourcing groups - group, membership and group identity; drop the legacy table
-- ============================================
-- MP-701 (AC4, AC6, AC7, AC8, AC9, AC-E1..AC-E4). Schema design:
-- docs/superpowers/specs/2026-10-14-mp-701-db-schema.md (human-approved DB Review gate); this
-- migration reproduces its §3 exactly. Three new tables:
--   1. multisourcing_group             - the group: code, name, comment and the AC8 lifecycle flag.
--   2. multisourcing_group_member      - membership. One row per member; at most one group per
--                                        raw material, enforced by UNIQUE (rawmaterial_id).
--   3. multisourcing_group_composition - the group's identity: the {substance, percentage} set its
--                                        members share. Outlives every member, which is why it is
--                                        the group's own rows and not a read of a member's
--                                        composition.
-- ...and the removal of the legacy per-material multisourcing stack (AC9), §4 below.
--
-- No existing table is altered: no column is added, widened or made NOT NULL, and no new UNIQUE is
-- imposed over existing rows. The three tables are empty at creation, so there is no backfill and
-- no compatibility step. Two existing *write paths* do change behaviour - see the service
-- obligations at the bottom of this header.
--
-- MULTI-TENANCY - every name here is unqualified. Flyway runs this migration once per tenant
-- schema (HybridFlywayConfig under the `multitenant` profile, `schemas: public` otherwise), so a
-- schema-qualified name would put the object in the wrong schema for every tenant. No table here
-- carries a tenant column; tenancy is schema-based. The DROP is the only statement that depends on
-- a tenant's existing state, and the legacy table it names is one every tenant's schema has had
-- since V002.
--
-- DDL FORM - unguarded, following V030's documented stance and V034's reasoning: Flyway never
-- re-runs a versioned migration, so the only state IF NOT EXISTS / IF EXISTS would cover is "the
-- object unexpectedly already exists" (or is unexpectedly absent), which means the schema has
-- drifted from its history and should fail loudly here rather than skip silently and leave
-- Hibernate's `validate` to reject it with a far less informative message. Design doc §3 and §7.1
-- make the bare form binding on this migration.
--
-- Invariants owned by the database:
--   * At most one group per raw material - uq_multisourcing_group_member_rawmaterial. Enforced for
--     every writer, not only for the service, exactly as uk_rawmaterial_manufacturer_rawmaterial
--     (V010) enforces its own.
--   * A Group Code is unique in ANY letter case, across active AND inactive groups -
--     uq_multisourcing_group_code_lower (AC6, AC-E2).
--   * A stored Group Code is trimmed and non-blank - chk_multisourcing_group_code_trimmed.
--   * One identity row per substance per group - uq_multisourcing_group_composition_substance.
--     This is what makes the AC4 comparison a comparison of two *sets* rather than of two bags.
--   * No negative percentage in a group identity - chk_multisourcing_group_composition_percentage.
--
-- Invariants the DATABASE DOES NOT OWN, and the service obligations this migration creates
-- (design doc §6.5, §8 - each needs a service pre-check so the failure surfaces as a readable 4xx
-- instead of a raw constraint error):
--   1. RawMaterialService.delete must delete the member row AND run the AC8 deactivation step
--      BEFORE deleteById. fk_multisourcing_group_member_rawmaterial is ON DELETE RESTRICT, so the
--      delete aborts otherwise. RESTRICT exists to catch the developer who omits the step, not to
--      be hit at runtime: a CASCADE would let a forgotten call empty a group silently, leaving an
--      active = TRUE group with zero members - a state the approved contract declares impossible,
--      the catalog cannot hide and the candidate query would offer as a join target.
--   2. SubstanceService.delete needs a pre-check against multisourcing_group_composition producing
--      an "in use by a Multisourcing group" refusal, ahead of
--      fk_multisourcing_group_composition_substance's RESTRICT. Because groups are never deleted,
--      that block can be permanent.
--   3. The identity writer must assert the founding composition has NO unrecorded percentage
--      before aggregating: percentage_used is nullable (V004) and SQL SUM ignores NULLs, so
--      `percentage NOT NULL` alone would let a substance present in one list with a percentage and
--      in the other without one record a complete identity over an incomplete composition.
--   4. Deactivating a group when its last member leaves (AC8) is the service's, on BOTH paths (the
--      Leave operation and RawMaterialService.delete). A trigger would hide a rule stated in prose,
--      and this schema deliberately has none.
--   5. `active` is written by nothing but that deactivation: multisourcing_group is user-created
--      domain data with an AC8 lifecycle flag, NOT admin-managed reference data. It carries the
--      `active BOOLEAN NOT NULL DEFAULT TRUE` shape of the convention and nothing else from it - no
--      admin-console registration, no `active` on any request DTO. Either would be a switch that
--      resurrects a retired group under its historical Group Code.

-- ── 1. multisourcing_group - the group (AC6, AC7, AC8, AC-E1..AC-E4) ───────────
-- No rawmaterial_id, no member column, no stored member count, no fingerprint column and no order
-- column: member count is a COUNT projection over multisourcing_group_member (a derivable column
-- with no reader that needs it denormalised), and the identity is the rows of table 3.
CREATE TABLE multisourcing_group (
    id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    code          VARCHAR(50)  NOT NULL,
    name          VARCHAR(150),
    comment       VARCHAR(500),
    active        BOOLEAN      NOT NULL DEFAULT TRUE,
    created_date  TIMESTAMP WITH TIME ZONE,
    modified_date TIMESTAMP WITH TIME ZONE,
    created_by    VARCHAR(100),
    modified_by   VARCHAR(100),

    -- Makes "stored codes are trimmed and non-blank" a property of the DATA rather than of one
    -- service method, which is what lets a single expression serve both uniqueness and the
    -- catalog's order (LOWER(code) = LOWER(BTRIM(code)) on every stored row). Neither operand is
    -- nullable, so the CHECK has no NULL hole.
    --
    -- The character class is enumerated on purpose, because BOTH defaults are wrong here:
    --   * bare BTRIM(code) strips SPACES ONLY, so a code led by a tab would pass;
    --   * Java's String.strip() is defined by Character.isWhitespace, which is FALSE for U+00A0,
    --     U+2007 and U+202F - all three of which the contract's JS trim() strips. So "the service
    --     normalises it away" would be a false guarantee: a code led by U+00A0 survives strip(),
    --     satisfies a bare BTRIM CHECK, and lands beside an existing MSG-1 as a second row with the
    --     same user-visible code.
    -- Hence: space, tab, LF, CR, form feed, vertical tab and the three no-break spaces.
    -- \v is NOT a PostgreSQL escape - it reads as the letter v, so E' \t\n\r\f\v' would trim
    -- `vitamin-blend` to `itamin-blend` and reject it. Vertical tab is \u000B.
    -- The three non-ASCII \u escapes require a UTF-8 server encoding; nothing in this repository
    -- pins one (design doc §2.1, §9 items 5 and 6).
    -- The service normalises over isWhitespace||isSpaceChar - wider than this class, and NOT
    -- String.strip(). The CHECK is the guarantee for a writer that is not the service.
    CONSTRAINT chk_multisourcing_group_code_trimmed
        CHECK (code = BTRIM(code, E' \t\n\r\f\u000B\u00A0\u2007\u202F') AND code <> '')
);

-- AC6 / AC-E2: a duplicate Group Code is refused in ANY letter case, across active AND inactive
-- groups. A unique index on lower(col) is PostgreSQL's documented mechanism for "prevents rows
-- whose values differ only in case", and a functional unique index is already house style
-- (uq_internal_status_single_default, V034). No second plain UNIQUE (code): it would be weaker and
-- redundant. Note lower() is locale-aware, so for a non-ASCII code the folding - and the page order
-- - is only as strong as the cluster's LC_CTYPE / collation (design doc §2.1, §9 item 6).
--
-- This index is ALSO the catalog's ORDER BY key (Q2), and there the expressions really are
-- identical: MultisourcingGroupRepository.findCatalogPage spells `ORDER BY LOWER(g.code)`
-- literally, so the planner can serve the order from this index.
--
-- It does NOT serve the duplicate probe (Q4), contrary to the design doc's Q4 row, which assumed a
-- probe spelled `WHERE LOWER(code) = LOWER(:code)`. The service probes through two derived methods,
-- existsByCodeIgnoreCase and existsByCodeIgnoreCaseAndIdNot, and Spring Data renders IgnoreCase as
-- upper(code) = upper(?). A PostgreSQL expression index is matched only by the identical
-- expression, so upper(code) never reaches an index on lower(code): both probes are sequential
-- scans today. Correctness is unaffected - upper and lower agree for every code this feature
-- accepts - and the index is still the enforcement backstop that refuses a case-different duplicate
-- whichever writer attempts it, service or not, which is the reason it exists.
CREATE UNIQUE INDEX uq_multisourcing_group_code_lower
    ON multisourcing_group (LOWER(code));

-- No index on `active`: no query filters on it alone. The catalog deliberately lists every group,
-- active or not, and the candidate query is already narrowed by the identity rows before `active`
-- is evaluated. A two-valued boolean is also the classic index that never pays.

-- ── 2. multisourcing_group_member - membership (AC8; at most one group per material) ──
-- The junction rawmaterial_manufacturer (V010) already demonstrates this shape. Named
-- rawmaterial_id, as every live junction in this domain spells it.
CREATE TABLE multisourcing_group_member (
    id             UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    group_id       UUID NOT NULL,
    rawmaterial_id UUID NOT NULL,
    created_date   TIMESTAMP WITH TIME ZONE,
    modified_date  TIMESTAMP WITH TIME ZONE,
    created_by     VARCHAR(100),
    modified_by    VARCHAR(100),

    -- "A raw material belongs to at most one group", enforced by the database. Also serves Q1
    -- ("which group does this material belong to") and is the backstop for ALREADY_IN_GROUP - the
    -- service pre-checks membership so the user gets the rule's own message, and this catches the
    -- race.
    CONSTRAINT uq_multisourcing_group_member_rawmaterial UNIQUE (rawmaterial_id),
    -- RESTRICT, not CASCADE: a group is never deleted, so a cascade here would describe an event
    -- that must not happen. RESTRICT makes an attempted group delete fail loudly while members
    -- exist.
    CONSTRAINT fk_multisourcing_group_member_group FOREIGN KEY (group_id)
        REFERENCES multisourcing_group (id) ON DELETE RESTRICT,
    -- RESTRICT, not CASCADE - header obligation 1. Deleting a raw material is a second path into
    -- membership (RawMaterialService.delete removes each child by explicit repository call), and a
    -- new table is by construction not in that hand-maintained list. This is also how the sibling
    -- junction already behaves: fk_rawmaterial_manufacturer_rawmaterial (V010) declares no
    -- ON DELETE, so a raw material with a manufacturer row cannot be deleted either.
    CONSTRAINT fk_multisourcing_group_member_rawmaterial FOREIGN KEY (rawmaterial_id)
        REFERENCES rawmaterial (id) ON DELETE RESTRICT
);

-- The COUNT behind the member count (Q2), the not-already-a-member predicate (Q3) and the
-- last-member check (Q5). Without it each of those is a scan.
CREATE INDEX idx_multisourcing_group_member_group
    ON multisourcing_group_member (group_id);

-- No sourcing order / priority / rank column, and none is reserved: this ticket gives a group
-- members, not a ranking. MP-703 adds the comparative table that sets one, additively on this
-- table - which is one reason membership is its own row rather than a column on rawmaterial.

-- ── 3. multisourcing_group_composition - the group's identity (AC4) ───────────
-- One row per substance of the composition that defines the group. Typed NUMERIC rows rather than a
-- single opaque fingerprint column: a hash loses the substance FK (a merged or deleted substance
-- would leave a fingerprint nobody can resolve) and turns its canonicalisation into an undocumented
-- contract two writers could implement differently. The derivable-column rule is satisfied by
-- NAMING the single writer, not by refusing to store the value: the create-group service method
-- writes these rows once, in the same transaction as the group and its first member, and nothing
-- recomputes them - joining, leaving and the identity PATCH all leave them untouched, which is what
-- lets a group survive losing every member while keeping the composition that defines it.
CREATE TABLE multisourcing_group_composition (
    id            UUID          PRIMARY KEY DEFAULT gen_random_uuid(),
    group_id      UUID          NOT NULL,
    -- The identity is this id, NEVER a substance name: a substance carries several editable names
    -- (EU INCI, US INCI, alias types), so comparing names would give a different answer depending
    -- on which name you looked at, and would change answer when someone renames a substance -
    -- silently redefining who is interchangeable with whom.
    substance_id  UUID          NOT NULL,
    -- The same type and scale as ingredient_composition.percentage_used and
    -- allergen_composition.percentage_used, so two identical compositions cannot look different
    -- through a rounding or a scale difference.
    percentage    NUMERIC(10,6) NOT NULL,
    created_date  TIMESTAMP WITH TIME ZONE,
    modified_date TIMESTAMP WITH TIME ZONE,
    created_by    VARCHAR(100),
    modified_by   VARCHAR(100),

    -- One row per substance: what makes the AC4 comparison a set comparison rather than a bag
    -- comparison, and what makes "the row counts are equal" a meaningful half of it.
    CONSTRAINT uq_multisourcing_group_composition_substance UNIQUE (group_id, substance_id),
    -- CASCADE, unlike a member row: these rows are the group's own identity and are meaningless
    -- without it. Nothing deletes a group, so this fires only if something ever does.
    CONSTRAINT fk_multisourcing_group_composition_group FOREIGN KEY (group_id)
        REFERENCES multisourcing_group (id) ON DELETE CASCADE,
    -- RESTRICT: a substance that defines a live group's identity must not vanish from under it.
    -- This is the explicit choice the convention asks for, where the eleven existing FKs to
    -- substance(id) in the V002 baseline are all implicit NO ACTION. Header obligation 2.
    CONSTRAINT fk_multisourcing_group_composition_substance FOREIGN KEY (substance_id)
        REFERENCES substance (id) ON DELETE RESTRICT,
    -- A negative share of a composition is not a thing. Note the source columns carry NO such
    -- CHECK, so this is stricter than the data it derives from: the writer must validate first
    -- rather than let a 23514 reach a user. percentage is NOT NULL, so no NULL hole.
    CONSTRAINT chk_multisourcing_group_composition_percentage
        CHECK (percentage >= 0)
);

-- A substance-keyed lookup across every group's identity rows. Its reader is the substance-in-use
-- pre-check of header obligation 2: MultisourcingGroupCompositionRepository.existsBySubstanceId,
-- which SubstanceService.delete runs ahead of fk_multisourcing_group_composition_substance's
-- RESTRICT so the refusal reads as "in use by a Multisourcing group" rather than as a raw 23503.
-- The leading column is substance_id because that is what that probe supplies.
--
-- This is NOT the AC4 candidate query's access path, which the design doc's Q3 row assumed it would
-- be. That query's two correlated subplans (MultisourcingGroupSpecification.identityEqualTo) are
-- both keyed on group_id = outer.id - one counting the group's identity rows and one counting
-- those that also satisfy an OR of the {substance, percentage} pairs, underneath that same
-- correlation - so the index the planner reaches for there is
-- uq_multisourcing_group_composition_substance (group_id, substance_id), whose leading column is
-- the correlated one. The trailing percentage column here is a residue of that pair-probe intent;
-- it stays because it is the approved schema, and it costs one narrow column on a table written
-- once per group. No access-path claim is made here for the candidate read.
CREATE INDEX idx_multisourcing_group_composition_substance
    ON multisourcing_group_composition (substance_id, percentage);

-- ── 4. The legacy stack's table, removed with the rest of it (AC9) ────────────
-- The legacy per-material multisourcing stack (table at V002:696-705) goes, together with its
-- entity, DTOs, mapper, repository, service, controller and the RawMaterialService call site - in
-- this same change, because ddl-auto is `validate` (and `none` under the `multitenant` profile,
-- which only makes the failure quieter, not better).
--
-- EXISTING ROWS ARE INTENTIONALLY DISCARDED, and that is justified against POPULATED tables rather
-- than by the table being empty: db-sync.yml restores production-shaped data into PR preview
-- databases, so this statement must be correct where rows exist, and it is. The legacy grain is one
-- code plus one mandatory multisourcing_order per raw material, which carries no information the
-- group model needs - and this ticket forbids recording an order at all, so there is nothing to
-- carry forward even in principle.
--
-- Plain DROP, no CASCADE: nothing references this table. Its only FK is its own
-- raw_material_id -> rawmaterial (V002:3311-3312), which goes with the table; grepping the
-- migrations for a REFERENCES of it returns nothing, and the schema has no views or triggers. Not
-- guarded with IF EXISTS, for the reason V033 gives for its own drop.
--
-- This statement is the ONE allowed occurrence of the identifier outside the immutable V002
-- baseline, exactly as V033__Drop_Formula_Qsp_Complete leaves the name of the thing it removed in a
-- migration file. None of the three new table or column names above contains it.
DROP TABLE rawmaterial_multisourcing;
