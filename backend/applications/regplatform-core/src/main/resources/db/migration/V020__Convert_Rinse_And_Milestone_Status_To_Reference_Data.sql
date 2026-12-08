-- ============================================
-- V020: Convert Rinse Status and Milestone Status to Reference Data;
--       Add Color to Project Status
-- ============================================
-- 1. Converts Project.rinse_status and ProjectMilestone.status from fixed
--    VARCHAR columns to real reference-data entities (rinse_status,
--    milestone_status tables), matching the ProjectStatus/Lab/
--    FormulationProductType pattern - full CRUD, admin-managed, 'active' flag.
-- 2. Adds a 'color' column to the existing project_status table, matching
--    the InternalStatus (raw materials) pattern: admin-settable hex color,
--    validated at the Java @Pattern level as ^#[0-9A-Fa-f]{6}$, rendered by
--    the frontend directly instead of a hardcoded Tailwind class map.

-- ── project_status: add color ───────────────────────────────────────────
ALTER TABLE project_status ADD COLUMN color VARCHAR(7);

UPDATE project_status SET color = '#2563eb' WHERE name = 'In Progress';  -- blue-600
UPDATE project_status SET color = '#f59e0b' WHERE name = 'On Hold';      -- amber-500
UPDATE project_status SET color = '#22c55e' WHERE name = 'Completed';    -- green-500
UPDATE project_status SET color = '#64748b' WHERE name = 'Cancelled';    -- slate-500

-- Any row that isn't one of the 4 known seed names (e.g. a custom status added via
-- the admin console before this migration ran) still needs a color to satisfy the
-- NOT NULL constraint below - fall back to a neutral gray, admins can change it after.
UPDATE project_status SET color = '#94a3b8' WHERE color IS NULL;  -- slate-400

ALTER TABLE project_status ALTER COLUMN color SET NOT NULL;

-- ── rinse_status ────────────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS rinse_status (
    id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name          VARCHAR(100) NOT NULL,
    active        BOOLEAN NOT NULL DEFAULT TRUE,
    created_date  TIMESTAMP WITH TIME ZONE,
    modified_date TIMESTAMP WITH TIME ZONE,
    created_by    VARCHAR(100),
    modified_by   VARCHAR(100),

    CONSTRAINT uq_rinse_status_name UNIQUE (name)
);

CREATE INDEX IF NOT EXISTS idx_rinse_status_name ON rinse_status (name);

INSERT INTO rinse_status (id, name, active)
VALUES
    (gen_random_uuid(), 'Leave-on', TRUE),
    (gen_random_uuid(), 'Rinse-off', TRUE);

-- Add the new nullable FK column, backfill from the old VARCHAR value,
-- then make it NOT NULL and drop the old column.
ALTER TABLE project ADD COLUMN rinse_status_id UUID;

UPDATE project p
SET rinse_status_id = rs.id
FROM rinse_status rs
WHERE (p.rinse_status = 'LEAVE_ON' AND rs.name = 'Leave-on')
   OR (p.rinse_status = 'RINSE_OFF' AND rs.name = 'Rinse-off');

ALTER TABLE project ALTER COLUMN rinse_status_id SET NOT NULL;
ALTER TABLE project ADD CONSTRAINT fk_project_rinse_status
    FOREIGN KEY (rinse_status_id) REFERENCES rinse_status(id);
CREATE INDEX IF NOT EXISTS idx_project_rinse_status_id ON project (rinse_status_id);

ALTER TABLE project DROP COLUMN rinse_status;

-- ── milestone_status ────────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS milestone_status (
    id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name          VARCHAR(100) NOT NULL,
    active        BOOLEAN NOT NULL DEFAULT TRUE,
    created_date  TIMESTAMP WITH TIME ZONE,
    modified_date TIMESTAMP WITH TIME ZONE,
    created_by    VARCHAR(100),
    modified_by   VARCHAR(100),

    CONSTRAINT uq_milestone_status_name UNIQUE (name)
);

CREATE INDEX IF NOT EXISTS idx_milestone_status_name ON milestone_status (name);

INSERT INTO milestone_status (id, name, active)
VALUES
    (gen_random_uuid(), 'Pending', TRUE),
    (gen_random_uuid(), 'In Progress', TRUE),
    (gen_random_uuid(), 'Done', TRUE);

ALTER TABLE project_milestone ADD COLUMN milestone_status_id UUID;

UPDATE project_milestone pm
SET milestone_status_id = ms.id
FROM milestone_status ms
WHERE (pm.status = 'pending' AND ms.name = 'Pending')
   OR (pm.status = 'in-progress' AND ms.name = 'In Progress')
   OR (pm.status = 'done' AND ms.name = 'Done');

ALTER TABLE project_milestone ALTER COLUMN milestone_status_id SET NOT NULL;
ALTER TABLE project_milestone ADD CONSTRAINT fk_project_milestone_status
    FOREIGN KEY (milestone_status_id) REFERENCES milestone_status(id);
CREATE INDEX IF NOT EXISTS idx_project_milestone_status_id ON project_milestone (milestone_status_id);

ALTER TABLE project_milestone DROP COLUMN status;
