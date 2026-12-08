-- ============================================
-- V021: Add Active to Milestone Label
-- ============================================
-- Brings MilestoneLabel in line with the mandatory Reference Data Convention
-- (every reference-data entity needs an 'active' boolean) - it was created in
-- V017 without one. Existing labels default to active so nothing currently
-- selectable disappears from the autocomplete pickers.

ALTER TABLE milestone_label ADD COLUMN active BOOLEAN NOT NULL DEFAULT TRUE;

CREATE INDEX IF NOT EXISTS idx_milestone_label_active ON milestone_label (active);
