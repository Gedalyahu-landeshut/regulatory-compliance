-- V005: Replace selected_cas_number (FK to cas_number.value) with selected_substance_identifier_id (FK to substance_identifier.id)
-- This migration supports the switch from selecting a single CAS number to selecting a SubstanceIdentifier group.

-- Ingredient composition
ALTER TABLE ingredient_composition DROP COLUMN IF EXISTS selected_cas_number;
ALTER TABLE ingredient_composition ADD COLUMN selected_substance_identifier_id uuid;
ALTER TABLE ingredient_composition ADD CONSTRAINT fk_ingredient_selected_identifier
    FOREIGN KEY (selected_substance_identifier_id) REFERENCES substance_identifier(id);
CREATE INDEX idx_ingredient_selected_identifier ON ingredient_composition(selected_substance_identifier_id);

-- Allergen composition
ALTER TABLE allergen_composition DROP COLUMN IF EXISTS selected_cas_number;
ALTER TABLE allergen_composition ADD COLUMN selected_substance_identifier_id uuid;
ALTER TABLE allergen_composition ADD CONSTRAINT fk_allergen_selected_identifier
    FOREIGN KEY (selected_substance_identifier_id) REFERENCES substance_identifier(id);
CREATE INDEX idx_allergen_selected_identifier ON allergen_composition(selected_substance_identifier_id);
