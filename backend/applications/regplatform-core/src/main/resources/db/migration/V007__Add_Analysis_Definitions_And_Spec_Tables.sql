-- V007: Add analysis_definition table (shared reference data) and
--       rawmaterial_specification_version / rawmaterial_specification_row tables.
--
-- analysis_definition is shared reference data used across modules.
-- The spec tables belong to the raw-material domain.

-- ============================================================
-- analysis_definition
-- ============================================================

CREATE TABLE analysis_definition (
    id                  uuid            NOT NULL,
    name                varchar(200)    NOT NULL,
    result_type         varchar(50)     NOT NULL,
    controlled_values   jsonb,
    active              boolean         NOT NULL DEFAULT true,
    created_by          varchar(100),
    created_date        timestamptz(6),
    modified_by         varchar(100),
    modified_date       timestamptz(6),
    CONSTRAINT pk_analysis_definition PRIMARY KEY (id),
    CONSTRAINT chk_controlled_values CHECK (
        result_type != 'TEXT_CONTROLLED'
        OR (controlled_values IS NOT NULL AND jsonb_array_length(controlled_values) > 0)
    )
);

CREATE UNIQUE INDEX idx_analysis_definition_name ON analysis_definition (name);

-- ============================================================
-- rawmaterial_specification_version
-- ============================================================

CREATE TABLE rawmaterial_specification_version (
    id              uuid     NOT NULL,
    rawmaterial_id  uuid     NOT NULL REFERENCES rawmaterial(id) ON DELETE CASCADE,
    version_number  integer  NOT NULL,
    created_by      varchar(100),
    created_date    timestamptz(6),
    modified_by     varchar(100),
    modified_date   timestamptz(6),
    CONSTRAINT pk_rm_spec_version PRIMARY KEY (id),
    CONSTRAINT uq_rm_spec_version UNIQUE (rawmaterial_id, version_number)
);

CREATE INDEX idx_rm_spec_version_rm ON rawmaterial_specification_version (rawmaterial_id);

-- ============================================================
-- rawmaterial_specification_row
-- ============================================================

CREATE TABLE rawmaterial_specification_row (
    id                      uuid          NOT NULL,
    version_id              uuid          NOT NULL REFERENCES rawmaterial_specification_version(id) ON DELETE CASCADE,
    analysis_definition_id  uuid          NOT NULL REFERENCES analysis_definition(id),
    type                    varchar(50)   NOT NULL,
    text_value              varchar(500),
    numeric_value           numeric(20, 6),
    min_value               numeric(20, 6),
    max_value               numeric(20, 6),
    reference_method        varchar(500),
    method                  varchar(500),
    comment                 text,
    created_by              varchar(100),
    created_date            timestamptz(6),
    modified_by             varchar(100),
    modified_date           timestamptz(6),
    CONSTRAINT pk_rm_spec_row PRIMARY KEY (id),
    CONSTRAINT chk_spec_value_exclusivity CHECK (
        NOT (text_value IS NOT NULL AND numeric_value IS NOT NULL)
    ),
    CONSTRAINT chk_spec_min_max CHECK (
        min_value IS NULL OR max_value IS NULL OR min_value <= max_value
    )
);

CREATE INDEX idx_rm_spec_row_version ON rawmaterial_specification_row (version_id);
