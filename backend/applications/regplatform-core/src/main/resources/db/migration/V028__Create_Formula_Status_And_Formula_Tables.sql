-- ============================================
-- V028: Formula Status / Audit Event Type reference data + Formula, audit trail & pre-mix use
-- ============================================
-- Schema for MP-612 (Formulation module - Formulas - Ticket 1: attributes, creation, statuses
-- and audit trail). The Formula is the regulatory unit of record: level 3 in the formulation
-- hierarchy (Project -> Variant -> Formula -> Batch). Five tables:
--   1. formula_status            - the §4.1 status workflow as admin-managed reference data.
--   2. formula_audit_event_type  - the six §6.2 event kinds, also reference data. Mirrors the
--                                  choice already made for the batch audit trail (V027).
--   3. formula                   - the core entity: the §2.1 header attributes.
--   4. formula_audit_event       - the read-only §6 History trail, append-only.
--   5. formula_premix_use        - which pre-mix formulas a formula consumes, backing the §4.5
--                                  "used in X daughter formulas" alert.
--
-- Per backend/CLAUDE.md's "Enums vs. Reference Data" rule, both closed value sets above are
-- reference-data tables rather than Java enums. For formula_status this is not hypothetical:
-- §4.1 states outright that "Administrators can define additional custom statuses via the admin
-- panel", so the set is admin-extensible by specification, not merely by precedent.
--
-- Three existing lists are reused rather than re-created:
--   * Industrial Site (§2.1) -> the existing `site` table. It already carries the code/name/active
--     shape the mock's IndustrialSite type needs (active added in V006), and per-site raw-material
--     codes and prices already hang off it (rawmaterial_site) - which is precisely what §2.1 says
--     the industrial site determines for the composition grid.
--   * Formulator (§2.1) -> the existing `team_member` table, the same list the Formulation
--     Project team assignment uses (V016).
--   * Variant (§3.3) -> the existing `variant` table (V023).
--
-- Deletion policy is deliberately RESTRICT upward and CASCADE downward: deleting a Variant (and
-- therefore a Project, which cascades to its Variants) is REFUSED once it has Formulas, because a
-- Formula is the regulatory unit of record and must not disappear as a side effect of deleting
-- something above it. A Formula's own audit trail, by contrast, cascades with it - the trail has
-- no meaning without its Formula.

-- ── formula_status (§4.1) ───────────────────────────────────────────────
-- `locks_composition` carries the §4.4 lock behaviour as data, so a custom status added later by
-- an admin declares its own lock semantics instead of the application inferring it from a code.
-- `standard` marks the seven statuses the specification defines; §4.1 forbids deleting them or
-- altering their lock behaviour, which the service layer enforces against this flag.
-- `display_order` gives the workflow a stable presentation order and is where §4.1's "custom
-- statuses are inserted into the workflow at a position defined by the admin" lands.
CREATE TABLE IF NOT EXISTS formula_status (
    id                UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    code              VARCHAR(50) NOT NULL,
    label             VARCHAR(100) NOT NULL,
    color             VARCHAR(7) NOT NULL,
    locks_composition BOOLEAN NOT NULL DEFAULT FALSE,
    display_order     INTEGER NOT NULL,
    standard          BOOLEAN NOT NULL DEFAULT FALSE,
    active            BOOLEAN NOT NULL DEFAULT TRUE,
    created_date      TIMESTAMP WITH TIME ZONE,
    modified_date     TIMESTAMP WITH TIME ZONE,
    created_by        VARCHAR(100),
    modified_by       VARCHAR(100),

    CONSTRAINT uq_formula_status_code UNIQUE (code),
    CONSTRAINT chk_formula_status_color CHECK (color ~ '^#[0-9A-Fa-f]{6}$')
);

CREATE INDEX IF NOT EXISTS idx_formula_status_code ON formula_status (code);

-- The seven statuses of §4.1 plus Archived (§4.2's terminal state, reached automatically when
-- another formula of the same Variant becomes Validated - Active). Archived locks the composition:
-- a formula only ever reaches it from Validated - Active, which is itself locked, so leaving it
-- unlocked would silently re-open a composition that was locked a moment earlier.
INSERT INTO formula_status (code, label, color, locks_composition, display_order, standard, active)
VALUES
    ('DEVELOPMENT',         'Development',         '#DBEAFE', FALSE, 10, TRUE, TRUE),
    ('IN_SUBMISSION',       'In submission',       '#FDE68A', FALSE, 20, TRUE, TRUE),
    ('SUBMISSION_ACCEPTED', 'Submission accepted', '#BBF7D0', FALSE, 30, TRUE, TRUE),
    ('SUBMISSION_REJECTED', 'Submission rejected', '#FECACA', FALSE, 40, TRUE, TRUE),
    ('VALIDATED',           'Validated',           '#A7F3D0', TRUE,  50, TRUE, TRUE),
    ('VALIDATED_ACTIVE',    'Validated - Active',  '#6EE7B7', TRUE,  60, TRUE, TRUE),
    ('ARCHIVED',            'Archived',            '#E2E8F0', TRUE,  70, TRUE, TRUE);

-- ── formula_audit_event_type (§6.2) ─────────────────────────────────────
CREATE TABLE IF NOT EXISTS formula_audit_event_type (
    id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    code          VARCHAR(50) NOT NULL,
    label         VARCHAR(150) NOT NULL,
    active        BOOLEAN NOT NULL DEFAULT TRUE,
    created_date  TIMESTAMP WITH TIME ZONE,
    modified_date TIMESTAMP WITH TIME ZONE,
    created_by    VARCHAR(100),
    modified_by   VARCHAR(100),

    CONSTRAINT uq_formula_audit_event_type_code UNIQUE (code)
);

CREATE INDEX IF NOT EXISTS idx_formula_audit_event_type_code ON formula_audit_event_type (code);

-- The six events of §6.2. INGREDIENT_ADDED / INGREDIENT_REMOVED are seeded here even though the
-- composition grid that raises them ships in MP-690: they are specified as Formula audit events
-- in this ticket's §6.2, and seeding the vocabulary now avoids a second migration for two rows.
INSERT INTO formula_audit_event_type (code, label, active)
VALUES
    ('CREATED',               'Formula created',            TRUE),
    ('STATUS_CHANGED',        'Status changed',             TRUE),
    ('COMPOSITION_UNLOCKED',  'Composition unlocked',       TRUE),
    ('ATTRIBUTE_MODIFIED',    'Formula attribute modified', TRUE),
    ('INGREDIENT_ADDED',      'Ingredient added',           TRUE),
    ('INGREDIENT_REMOVED',    'Ingredient removed',         TRUE);

-- ── formula (§2.1, §3.3) ────────────────────────────────────────────────
-- `code` is unique GLOBALLY, not per Variant: §2.1 says so explicitly, and §3.2's "duplicate from
-- another formula" search spans all Projects and Variants, so codes must identify a formula on
-- their own. `duplicated_from_code` stores the source formula's CODE rather than an FK, per §2.1
-- ("Stores the source formula code") - provenance must survive the source formula being renamed
-- or deleted, which an FK would either block or null out.
-- `qsp_complete` backs the §4.2 "requires QSP = 100%" guard on Development -> In submission. Until
-- MP-690's composition grid can derive it, it is a stored flag; it defaults FALSE so a formula
-- cannot leave Development by accident before the grid exists.
CREATE TABLE IF NOT EXISTS formula (
    id                   UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    variant_id           UUID NOT NULL,
    code                 VARCHAR(100) NOT NULL,
    external_code        VARCHAR(100),
    name                 VARCHAR(255),
    site_id              UUID NOT NULL,
    formulator_id        UUID NOT NULL,
    formula_status_id    UUID NOT NULL,
    reference_weight_g   NUMERIC(12,3) NOT NULL DEFAULT 100,
    notes                TEXT,
    is_premix            BOOLEAN NOT NULL DEFAULT FALSE,
    duplicated_from_code VARCHAR(100),
    qsp_complete         BOOLEAN NOT NULL DEFAULT FALSE,
    created_date         TIMESTAMP WITH TIME ZONE,
    modified_date        TIMESTAMP WITH TIME ZONE,
    created_by           VARCHAR(100),
    modified_by          VARCHAR(100),

    CONSTRAINT uq_formula_code UNIQUE (code),
    CONSTRAINT fk_formula_variant FOREIGN KEY (variant_id)
        REFERENCES variant(id) ON DELETE RESTRICT,
    CONSTRAINT fk_formula_site FOREIGN KEY (site_id)
        REFERENCES site(id) ON DELETE RESTRICT,
    CONSTRAINT fk_formula_formulator FOREIGN KEY (formulator_id)
        REFERENCES team_member(id) ON DELETE RESTRICT,
    CONSTRAINT fk_formula_status FOREIGN KEY (formula_status_id)
        REFERENCES formula_status(id) ON DELETE RESTRICT,
    CONSTRAINT chk_formula_reference_weight_positive
        CHECK (reference_weight_g > 0)
);

CREATE INDEX IF NOT EXISTS idx_formula_variant_id ON formula (variant_id);
CREATE INDEX IF NOT EXISTS idx_formula_code ON formula (code);
CREATE INDEX IF NOT EXISTS idx_formula_site_id ON formula (site_id);
CREATE INDEX IF NOT EXISTS idx_formula_formulator_id ON formula (formulator_id);
CREATE INDEX IF NOT EXISTS idx_formula_status_id ON formula (formula_status_id);
-- Backs the "Pre-mix only" filter of the formulas list; partial, since only the TRUE rows are
-- ever selected on and they are the minority.
CREATE INDEX IF NOT EXISTS idx_formula_is_premix ON formula (is_premix) WHERE is_premix = TRUE;

-- §4.1's "only one formula per Variant can hold Validated - Active" is enforced in the SERVICE
-- layer, not here. It cannot be a partial unique index without a denormalized mirror column,
-- because an index predicate must be IMMUTABLE and so cannot resolve the VALIDATED_ACTIVE row's
-- generated UUID; a CHECK cannot contain that subquery either. More to the point, it is a
-- workflow rule rather than a shape rule: §4.2 has the transition archive the previously active
-- formula, so the service performs both writes in one transaction and is the natural place to
-- assert the invariant. idx_formula_variant_id above serves the lookup it needs.

-- ── formula_audit_event (§6) ────────────────────────────────────────────
-- Append-only: never updated, never deleted (§6.1), and carries no modified_* audit columns
-- because a row that changes would contradict that. It disappears only with its Formula.
-- `event_user` is a plain username rather than an FK to team_member because §6.3 requires the
-- literal value 'System' for automatically triggered events, which is not a team member.
-- from_status_id / to_status_id are FKs so a renamed status renames correctly throughout the
-- history, while attribute/previous_value/new_value cover §6.2's "Formula attribute modified"
-- and `detail` covers the free-form cases ("Duplicated from PRJ5234MA-1.03", ingredient names).
CREATE TABLE IF NOT EXISTS formula_audit_event (
    id             UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    formula_id     UUID NOT NULL,
    event_type_id  UUID NOT NULL,
    event_date     TIMESTAMP WITH TIME ZONE NOT NULL,
    event_user     VARCHAR(100) NOT NULL,
    from_status_id UUID,
    to_status_id   UUID,
    attribute      VARCHAR(100),
    previous_value TEXT,
    new_value      TEXT,
    reason         TEXT,
    detail         TEXT,

    CONSTRAINT fk_formula_audit_event_formula FOREIGN KEY (formula_id)
        REFERENCES formula(id) ON DELETE CASCADE,
    CONSTRAINT fk_formula_audit_event_type FOREIGN KEY (event_type_id)
        REFERENCES formula_audit_event_type(id) ON DELETE RESTRICT,
    CONSTRAINT fk_formula_audit_event_from_status FOREIGN KEY (from_status_id)
        REFERENCES formula_status(id) ON DELETE RESTRICT,
    CONSTRAINT fk_formula_audit_event_to_status FOREIGN KEY (to_status_id)
        REFERENCES formula_status(id) ON DELETE RESTRICT
);

-- Leads with formula_id to serve §6.3's "history for this formula, most recent first".
CREATE INDEX IF NOT EXISTS idx_formula_audit_event_formula_id_date
    ON formula_audit_event (formula_id, event_date DESC);
CREATE INDEX IF NOT EXISTS idx_formula_audit_event_type_id
    ON formula_audit_event (event_type_id);

-- ── formula_premix_use (§4.5, §5.1) ─────────────────────────────────────
-- Which pre-mix formulas a formula consumes as an ingredient. This is the one piece of
-- composition Ticket 1 needs: it answers §4.5's "this formula is used as a pre-mix in X daughter
-- formula(s)". The ingredient rows themselves (quantities, percentages, lots) are MP-690.
--
-- ON DELETE CASCADE on the daughter side (deleting a formula drops its own references) and
-- RESTRICT on the pre-mix side (a pre-mix still in use cannot be deleted out from under its
-- daughters). The self-reference guard is a plain CHECK for the direct case only; §5.2's
-- maximum nesting depth of 5 spans arbitrarily many rows and is enforced in the service layer on
-- save, not here - a recursive constraint is not expressible as a table CHECK.
CREATE TABLE IF NOT EXISTS formula_premix_use (
    id                 UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    formula_id         UUID NOT NULL,
    premix_formula_id  UUID NOT NULL,
    created_date       TIMESTAMP WITH TIME ZONE,
    modified_date      TIMESTAMP WITH TIME ZONE,
    created_by         VARCHAR(100),
    modified_by        VARCHAR(100),

    CONSTRAINT uq_formula_premix_use UNIQUE (formula_id, premix_formula_id),
    CONSTRAINT fk_formula_premix_use_formula FOREIGN KEY (formula_id)
        REFERENCES formula(id) ON DELETE CASCADE,
    CONSTRAINT fk_formula_premix_use_premix FOREIGN KEY (premix_formula_id)
        REFERENCES formula(id) ON DELETE RESTRICT,
    CONSTRAINT chk_formula_premix_use_not_self
        CHECK (formula_id <> premix_formula_id)
);

CREATE INDEX IF NOT EXISTS idx_formula_premix_use_formula_id
    ON formula_premix_use (formula_id);
-- Backs the §4.5 lookup in the direction that matters: "which daughters use this pre-mix".
CREATE INDEX IF NOT EXISTS idx_formula_premix_use_premix_formula_id
    ON formula_premix_use (premix_formula_id);
