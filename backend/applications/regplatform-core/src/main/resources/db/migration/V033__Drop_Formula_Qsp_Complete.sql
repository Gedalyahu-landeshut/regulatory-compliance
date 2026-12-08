-- ============================================
-- V033: Drop formula.qsp_complete
-- ============================================
-- MP-709 removed the QSP = 100% check on the Development -> In submission status change: the
-- PO decided the composition total no longer blocks any status change ("anything that exists
-- only to perform the 100% check is removed"). `formula.qsp_complete` (V028) existed only to
-- back that check, as a stored flag nothing ever recomputed from the composition. With the check
-- gone it has no reader and no writer, so it is dropped together with the `Formula.qspComplete`
-- entity field (ddl-auto is `validate`, so the two must land together).
--
-- Existing rows: the column's values are discarded. That loss is intended - the flag was never
-- derived from the composition (V028 notes it defaulted FALSE pending MP-690's grid), so it holds
-- no information that the formula's phases and lines do not already state authoritatively. This
-- is not justified by the table being empty: db-sync.yml restores production-shaped data into PR
-- preview databases, and the drop is correct against populated tables.
--
-- Dependent objects: none. V028 declared the column `BOOLEAN NOT NULL DEFAULT FALSE` with no
-- CHECK, index, or foreign key on it, and the schema has no views or triggers; the column's
-- DEFAULT and NOT NULL go with it. No later migration references it.
--
-- Not guarded with IF EXISTS: V028 creates the column in every tenant schema, so its absence
-- would mean the schema has drifted from its history, which should fail loudly here rather than
-- be skipped silently.

ALTER TABLE formula
    DROP COLUMN qsp_complete;
