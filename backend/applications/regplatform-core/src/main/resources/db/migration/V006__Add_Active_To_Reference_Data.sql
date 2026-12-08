-- V006: Add 'active' boolean column to all reference data tables
-- DocumentType already has this column; this migration covers the remaining 21 tables.
-- All existing rows receive active = true via the DEFAULT clause.

ALTER TABLE substance_family           ADD COLUMN active BOOLEAN NOT NULL DEFAULT true;
ALTER TABLE substance_class            ADD COLUMN active BOOLEAN NOT NULL DEFAULT true;
ALTER TABLE substance_function         ADD COLUMN active BOOLEAN NOT NULL DEFAULT true;
ALTER TABLE substance_function_inventory ADD COLUMN active BOOLEAN NOT NULL DEFAULT true;
ALTER TABLE substance_allergen_group   ADD COLUMN active BOOLEAN NOT NULL DEFAULT true;
ALTER TABLE substance_alias_type       ADD COLUMN active BOOLEAN NOT NULL DEFAULT true;
ALTER TABLE substance_application_and_use ADD COLUMN active BOOLEAN NOT NULL DEFAULT true;

ALTER TABLE site                       ADD COLUMN active BOOLEAN NOT NULL DEFAULT true;
ALTER TABLE internal_status            ADD COLUMN active BOOLEAN NOT NULL DEFAULT true;
ALTER TABLE product_type               ADD COLUMN active BOOLEAN NOT NULL DEFAULT true;
ALTER TABLE chemical_category          ADD COLUMN active BOOLEAN NOT NULL DEFAULT true;
ALTER TABLE origin_type                ADD COLUMN active BOOLEAN NOT NULL DEFAULT true;
ALTER TABLE carbon_footprint_unit      ADD COLUMN active BOOLEAN NOT NULL DEFAULT true;
ALTER TABLE unit                       ADD COLUMN active BOOLEAN NOT NULL DEFAULT true;
ALTER TABLE reach_status               ADD COLUMN active BOOLEAN NOT NULL DEFAULT true;

ALTER TABLE spm_status                 ADD COLUMN active BOOLEAN NOT NULL DEFAULT true;
ALTER TABLE rawmaterial_property_definitions ADD COLUMN active BOOLEAN NOT NULL DEFAULT true;

ALTER TABLE country                    ADD COLUMN active BOOLEAN NOT NULL DEFAULT true;
ALTER TABLE main_origin                ADD COLUMN active BOOLEAN NOT NULL DEFAULT true;

ALTER TABLE restriction_list           ADD COLUMN active BOOLEAN NOT NULL DEFAULT true;

ALTER TABLE alert_label                ADD COLUMN active BOOLEAN NOT NULL DEFAULT true;
