-- ============================================
-- V015: Add Active Flag To Company
-- ============================================
-- Adds an 'active' boolean to the company table so consumers (e.g. the
-- Formulation Projects Subcontractor dropdown) can filter to active companies
-- only, matching the Reference Data Convention already used elsewhere.

ALTER TABLE company ADD COLUMN active BOOLEAN NOT NULL DEFAULT TRUE;

CREATE INDEX IF NOT EXISTS idx_company_active ON company (active);
