-- V012: Make percentage_used column optional in composition tables
-- This allows substances to be added without specifying a percentage initially

-- Alter ingredient_composition table
ALTER TABLE ingredient_composition
    ALTER COLUMN percentage_used DROP NOT NULL;

-- Alter allergen_composition table
ALTER TABLE allergen_composition
    ALTER COLUMN percentage_used DROP NOT NULL;
