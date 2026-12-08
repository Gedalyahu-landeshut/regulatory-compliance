-- V012: Add previous_code_date column to rawmaterial_code_history
-- Stores the original date when the previous code was assigned,
-- so the code history table shows the original assignment date
-- instead of the modification date.

ALTER TABLE rawmaterial_code_history
    ADD COLUMN IF NOT EXISTS previous_code_date TIMESTAMP WITH TIME ZONE;
