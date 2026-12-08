-- ============================================
-- V031: Offer Lead Time To Days
-- ============================================
-- MP-707 retypes the supplier offer's delivery lead time from free text to a number of days.
-- `lead_time VARCHAR(100)` (V011) invited "15 days", "3 semaines" and "sous quinzaine" into the
-- same column, so nothing could be ordered, compared or aggregated - which is precisely what a
-- buyer wants to do with a delivery time. The product already models this correctly one table
-- away: `alternative_supplier.lead_time_days` has been an `integer` since V002, with the >= 0
-- rule carried by bean validation on the request DTOs. This migration aligns the newer table
-- with the older one and invents nothing.
--
-- Conversion decision: the existing values are DROPPED, not parsed. Reasoning, stated because
-- discarding data is a decision and this one is irreversible:
--   * The recorded lead times are demonstration data. They were entered to try the screen out,
--     and none of them describes a commitment an actual supplier made. There is no correct
--     number hiding inside them to recover.
--   * Parsing free text into an integer would manufacture false precision. "sous quinzaine" is
--     not 15, "3 semaines" is not 21 in any sense a buyer could rely on, and a value that LOOKS
--     measured but was inferred by a migration is worse than an empty field: the emptiness is
--     visible and gets filled in properly, the guess is not and never does.
--   * The PO decided on 2026-09-22 that none of the recorded values is worth preserving. That
--     decision is what authorises the loss; this comment is the record of it.
--   * This is deliberately NOT justified by the table being empty. db-sync.yml restores
--     production-shaped data into PR preview databases, so the migration is written to be
--     correct against populated tables - DROP COLUMN there discards real rows' values, which is
--     exactly the authorised outcome above, not an accident the emptiness would have excused.
-- Stated as two statements (drop, then add) rather than a rename or a USING cast, because the
-- separate statements say what is happening: this is a type change that keeps no data.
--
-- The new column is nullable with no DEFAULT. NULL is the honest value - "no lead time is
-- recorded for this offer" is true of every row the moment this migration runs, and it stays a
-- legal in-domain value afterwards since the field is optional on both request DTOs. ADD COLUMN
-- with neither NOT NULL nor DEFAULT is a metadata-only change in PostgreSQL 17 and cannot abort
-- on existing rows.
--
-- No CHECK constraint: the >= 0 rule lives in bean validation (@PositiveOrZero), matching
-- alternative_supplier.lead_time_days, which carries no database constraint either. Adding one
-- here and not there would leave the two sibling columns enforcing the same rule at different
-- layers.
--
-- No index: lead_time_days is neither filtered, joined nor sorted on. It is read as a column of
-- the offer row that the pricing grid already fetches by rawmaterial_site_id, which
-- idx_offer_rawmaterial_site already serves. MP-703's "shortest lead time" column is what this
-- change makes possible, and is where any index question belongs.

ALTER TABLE rawmaterial_site_offer
    DROP COLUMN lead_time;

ALTER TABLE rawmaterial_site_offer
    ADD COLUMN lead_time_days INTEGER;
