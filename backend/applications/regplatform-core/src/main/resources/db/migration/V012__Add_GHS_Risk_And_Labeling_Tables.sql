-- ============================================================================
-- V012: GHS (Globally Harmonized System) Reference Data + Raw Material GHS
--
-- Structure:
--   Reference Data (7 tables — managed via admin console):
--     ghs_classification         (28 rows — hazard category names)
--     ghs_risk_code              (9 rows  — GHS01..GHS09 pictogram codes)
--     ghs_signal_word            (3 rows  — None / Warning / Danger)
--     ghs_euh_code               (17 rows — EUH supplemental hazard statements)
--     ghs_p_code                 (~150 rows — precautionary statements)
--     ghs_h_code                 (~90 rows  — hazard statements incl. HMIS)
--     ghs_ppe                    (~32 rows  — personal protective equipment)
--
--   Raw Material GHS (junction-based, 1:1 + M:M):
--     rawmaterial_ghs_risk                    (1:1 with rawmaterial — signal word + comment)
--     rawmaterial_ghs_risk_classification     (M:M junction)
--     rawmaterial_ghs_risk_code               (M:M junction)
--     rawmaterial_ghs_risk_euh_code           (M:M junction)
--     rawmaterial_ghs_risk_p_code             (M:M junction)
--     rawmaterial_ghs_labeling                (1:1 with rawmaterial)
--     rawmaterial_ghs_labeling_h_code         (M:M junction)
--     rawmaterial_ghs_labeling_ppe            (M:M junction)
-- ============================================================================

-- ----------------------------------------------------------------------------
-- 1. ghs_classification — 28 GHS hazard categories
-- ----------------------------------------------------------------------------

CREATE TABLE ghs_classification (
    id            UUID         PRIMARY KEY,
    name          VARCHAR(255) NOT NULL,
    active        BOOLEAN      NOT NULL DEFAULT TRUE,

    created_date  TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    modified_date TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    created_by    VARCHAR(255) NOT NULL DEFAULT 'system',
    modified_by   VARCHAR(255) NOT NULL DEFAULT 'system',

    CONSTRAINT uq_ghs_classification_name UNIQUE (name)
);

CREATE INDEX idx_ghs_classification_name ON ghs_classification (name);

INSERT INTO ghs_classification (id, name) VALUES
    (gen_random_uuid(), 'Explosives'),
    (gen_random_uuid(), 'Flammable Gases'),
    (gen_random_uuid(), 'Aerosols'),
    (gen_random_uuid(), 'Oxidizing Gases'),
    (gen_random_uuid(), 'Gases Under Pressure'),
    (gen_random_uuid(), 'Flammable Liquids'),
    (gen_random_uuid(), 'Flammable Solids'),
    (gen_random_uuid(), 'Self-reactive Substances and Mixtures'),
    (gen_random_uuid(), 'Pyrophoric Liquids'),
    (gen_random_uuid(), 'Pyrophoric Solids'),
    (gen_random_uuid(), 'Self-heating Substances and Mixtures'),
    (gen_random_uuid(), 'Substances and Mixtures which in Contact with Water Emit Flammable Gases'),
    (gen_random_uuid(), 'Oxidizing Liquids'),
    (gen_random_uuid(), 'Oxidizing Solids'),
    (gen_random_uuid(), 'Organic Peroxides'),
    (gen_random_uuid(), 'Corrosive to Metals'),
    (gen_random_uuid(), 'Acute Toxicity'),
    (gen_random_uuid(), 'Skin Corrosion / Irritation'),
    (gen_random_uuid(), 'Serious Eye Damage / Eye Irritation'),
    (gen_random_uuid(), 'Respiratory or Skin Sensitisation'),
    (gen_random_uuid(), 'Germ Cell Mutagenicity'),
    (gen_random_uuid(), 'Carcinogenicity'),
    (gen_random_uuid(), 'Reproductive Toxicity'),
    (gen_random_uuid(), 'Specific Target Organ Toxicity – Single Exposure'),
    (gen_random_uuid(), 'Specific Target Organ Toxicity – Repeated Exposure'),
    (gen_random_uuid(), 'Aspiration Hazard'),
    (gen_random_uuid(), 'Hazardous to the Aquatic Environment'),
    (gen_random_uuid(), 'Hazardous to the Ozone Layer');

-- ----------------------------------------------------------------------------
-- 2. ghs_risk_code — 9 GHS pictogram codes (pictogram uploaded via admin console)
-- ----------------------------------------------------------------------------

CREATE TABLE ghs_risk_code (
    id                     UUID        PRIMARY KEY,
    code                   VARCHAR(10) NOT NULL,
    name                   VARCHAR(100) NOT NULL,
    pictogram_document_id  UUID,
    active                 BOOLEAN     NOT NULL DEFAULT TRUE,

    created_date  TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    modified_date TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    created_by    VARCHAR(255) NOT NULL DEFAULT 'system',
    modified_by   VARCHAR(255) NOT NULL DEFAULT 'system',

    CONSTRAINT uq_ghs_risk_code_code UNIQUE (code)
);

CREATE INDEX idx_ghs_risk_code_code ON ghs_risk_code (code);

INSERT INTO ghs_risk_code (id, code, name) VALUES
    (gen_random_uuid(), 'GHS01', 'Exploding Bomb'),
    (gen_random_uuid(), 'GHS02', 'Flame'),
    (gen_random_uuid(), 'GHS03', 'Flame over Circle'),
    (gen_random_uuid(), 'GHS04', 'Gas Cylinder'),
    (gen_random_uuid(), 'GHS05', 'Corrosion'),
    (gen_random_uuid(), 'GHS06', 'Skull and Crossbones'),
    (gen_random_uuid(), 'GHS07', 'Exclamation Mark'),
    (gen_random_uuid(), 'GHS08', 'Health Hazard'),
    (gen_random_uuid(), 'GHS09', 'Environment');

-- ----------------------------------------------------------------------------
-- 3. ghs_signal_word — 3 signal words
-- ----------------------------------------------------------------------------

CREATE TABLE ghs_signal_word (
    id            UUID        PRIMARY KEY,
    name          VARCHAR(50) NOT NULL,
    active        BOOLEAN     NOT NULL DEFAULT TRUE,

    created_date  TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    modified_date TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    created_by    VARCHAR(255) NOT NULL DEFAULT 'system',
    modified_by   VARCHAR(255) NOT NULL DEFAULT 'system',

    CONSTRAINT uq_ghs_signal_word_name UNIQUE (name)
);

INSERT INTO ghs_signal_word (id, name) VALUES
    (gen_random_uuid(), 'None'),
    (gen_random_uuid(), 'Warning'),
    (gen_random_uuid(), 'Danger');

-- ----------------------------------------------------------------------------
-- 4. ghs_euh_code — 17 EUH supplemental hazard statements
-- ----------------------------------------------------------------------------

CREATE TABLE ghs_euh_code (
    id          UUID        PRIMARY KEY,
    code        VARCHAR(20) NOT NULL,
    legal_text  TEXT        NOT NULL,
    active      BOOLEAN     NOT NULL DEFAULT TRUE,

    created_date  TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    modified_date TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    created_by    VARCHAR(255) NOT NULL DEFAULT 'system',
    modified_by   VARCHAR(255) NOT NULL DEFAULT 'system',

    CONSTRAINT uq_ghs_euh_code_code UNIQUE (code)
);

CREATE INDEX idx_ghs_euh_code_code ON ghs_euh_code (code);

INSERT INTO ghs_euh_code (id, code, legal_text) VALUES
    (gen_random_uuid(), 'EUH001', 'Explosive when dry'),
    (gen_random_uuid(), 'EUH006', 'Explosive with or without contact with air'),
    (gen_random_uuid(), 'EUH014', 'Reacts violently with water'),
    (gen_random_uuid(), 'EUH018', 'In use may form flammable/explosive vapour-air mixture'),
    (gen_random_uuid(), 'EUH019', 'May form explosive peroxides'),
    (gen_random_uuid(), 'EUH029', 'Contact with water liberates toxic gas'),
    (gen_random_uuid(), 'EUH031', 'Contact with acids liberates toxic gas'),
    (gen_random_uuid(), 'EUH032', 'Contact with acids liberates very toxic gas'),
    (gen_random_uuid(), 'EUH044', 'Risk of explosion if heated under confinement'),
    (gen_random_uuid(), 'EUH059', 'Hazardous to the ozone layer'),
    (gen_random_uuid(), 'EUH066', 'Repeated exposure may cause skin dryness or cracking'),
    (gen_random_uuid(), 'EUH070', 'Toxic by eye contact'),
    (gen_random_uuid(), 'EUH071', 'Corrosive to the respiratory tract'),
    (gen_random_uuid(), 'EUH201', 'Contains lead. Should not be used on surfaces liable to be chewed or sucked by children'),
    (gen_random_uuid(), 'EUH201A', 'Warning! Contains lead'),
    (gen_random_uuid(), 'EUH202', 'Cyanoacrylate. Danger. Bonds skin and eyes in seconds. Keep out of the reach of children'),
    (gen_random_uuid(), 'EUH203', 'Contains chromium(VI). May produce an allergic reaction');

-- ----------------------------------------------------------------------------
-- 5. ghs_p_code — ~150 precautionary statements
-- ----------------------------------------------------------------------------

CREATE TABLE ghs_p_code (
    id             UUID        PRIMARY KEY,
    code           VARCHAR(30) NOT NULL,
    safety_phrase  TEXT        NOT NULL,
    active         BOOLEAN     NOT NULL DEFAULT TRUE,

    created_date  TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    modified_date TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    created_by    VARCHAR(255) NOT NULL DEFAULT 'system',
    modified_by   VARCHAR(255) NOT NULL DEFAULT 'system',

    CONSTRAINT uq_ghs_p_code_code UNIQUE (code)
);

CREATE INDEX idx_ghs_p_code_code ON ghs_p_code (code);

INSERT INTO ghs_p_code (id, code, safety_phrase) VALUES
    -- General
    (gen_random_uuid(), 'P101', 'If medical advice is needed, have product container or label at hand'),
    (gen_random_uuid(), 'P102', 'Keep out of reach of children'),
    (gen_random_uuid(), 'P103', 'Read label before use'),
    -- Prevention
    (gen_random_uuid(), 'P201', 'Obtain special instructions before use'),
    (gen_random_uuid(), 'P202', 'Do not handle until all safety precautions have been read and understood'),
    (gen_random_uuid(), 'P210', 'Keep away from heat, hot surfaces, sparks, open flames and other ignition sources. No smoking'),
    (gen_random_uuid(), 'P211', 'Do not spray on an open flame or other ignition source'),
    (gen_random_uuid(), 'P212', 'Avoid heating under confinement or reduction of headspace'),
    (gen_random_uuid(), 'P220', 'Keep away from clothing and other combustible materials'),
    (gen_random_uuid(), 'P221', 'Take precautionary measures against mixing with combustibles'),
    (gen_random_uuid(), 'P222', 'Do not allow contact with air'),
    (gen_random_uuid(), 'P223', 'Do not allow contact with water'),
    (gen_random_uuid(), 'P230', 'Keep wetted with ...'),
    (gen_random_uuid(), 'P231', 'Handle and store contents under inert gas/...'),
    (gen_random_uuid(), 'P232', 'Protect from moisture'),
    (gen_random_uuid(), 'P233', 'Keep container tightly closed'),
    (gen_random_uuid(), 'P234', 'Keep only in original container'),
    (gen_random_uuid(), 'P235', 'Keep cool'),
    (gen_random_uuid(), 'P240', 'Ground and bond container and receiving equipment'),
    (gen_random_uuid(), 'P241', 'Use explosion-proof electrical/ventilating/lighting equipment'),
    (gen_random_uuid(), 'P242', 'Use non-sparking tools'),
    (gen_random_uuid(), 'P243', 'Take action to prevent static discharges'),
    (gen_random_uuid(), 'P244', 'Keep valves and fittings free from oil and grease'),
    (gen_random_uuid(), 'P250', 'Do not subject to grinding/shock/friction/...'),
    (gen_random_uuid(), 'P251', 'Do not pierce or burn, even after use'),
    (gen_random_uuid(), 'P260', 'Do not breathe dust/fume/gas/mist/vapours/spray'),
    (gen_random_uuid(), 'P261', 'Avoid breathing dust/fume/gas/mist/vapours/spray'),
    (gen_random_uuid(), 'P262', 'Do not get in eyes, on skin, or on clothing'),
    (gen_random_uuid(), 'P263', 'Avoid contact during pregnancy and while nursing'),
    (gen_random_uuid(), 'P264', 'Wash ... thoroughly after handling'),
    (gen_random_uuid(), 'P265', 'Do not touch eyes'),
    (gen_random_uuid(), 'P270', 'Do not eat, drink or smoke when using this product'),
    (gen_random_uuid(), 'P271', 'Use only outdoors or in a well-ventilated area'),
    (gen_random_uuid(), 'P272', 'Contaminated work clothing should not be allowed out of the workplace'),
    (gen_random_uuid(), 'P273', 'Avoid release to the environment'),
    (gen_random_uuid(), 'P274', 'Do not discharge into lakes, streams or waterways'),
    (gen_random_uuid(), 'P280', 'Wear protective gloves/protective clothing/eye protection/face protection'),
    (gen_random_uuid(), 'P281', 'Use personal protective equipment as required'),
    (gen_random_uuid(), 'P282', 'Wear cold insulating gloves and either face shield or eye protection'),
    (gen_random_uuid(), 'P283', 'Wear fire-resistant/flame-retardant clothing'),
    (gen_random_uuid(), 'P284', 'In case of inadequate ventilation wear respiratory protection'),
    (gen_random_uuid(), 'P285', 'In case of inadequate ventilation wear respiratory protection'),
    -- Response
    (gen_random_uuid(), 'P301', 'IF SWALLOWED:'),
    (gen_random_uuid(), 'P302', 'IF ON SKIN:'),
    (gen_random_uuid(), 'P303', 'IF ON SKIN (or hair):'),
    (gen_random_uuid(), 'P304', 'IF INHALED:'),
    (gen_random_uuid(), 'P305', 'IF IN EYES:'),
    (gen_random_uuid(), 'P306', 'IF ON CLOTHING:'),
    (gen_random_uuid(), 'P307', 'IF exposed:'),
    (gen_random_uuid(), 'P308', 'IF exposed or concerned:'),
    (gen_random_uuid(), 'P309', 'IF exposed or if you feel unwell:'),
    (gen_random_uuid(), 'P310', 'Immediately call a POISON CENTER/doctor/...'),
    (gen_random_uuid(), 'P311', 'Call a POISON CENTER/doctor/...'),
    (gen_random_uuid(), 'P312', 'Call a POISON CENTER/doctor/... if you feel unwell'),
    (gen_random_uuid(), 'P313', 'Get medical advice/attention'),
    (gen_random_uuid(), 'P314', 'Get medical advice/attention if you feel unwell'),
    (gen_random_uuid(), 'P315', 'Get immediate medical advice/attention'),
    (gen_random_uuid(), 'P320', 'Specific treatment is urgent (see ... on this label)'),
    (gen_random_uuid(), 'P321', 'Specific treatment (see ... on this label)'),
    (gen_random_uuid(), 'P322', 'Specific measures (see ... on this label)'),
    (gen_random_uuid(), 'P330', 'Rinse mouth'),
    (gen_random_uuid(), 'P331', 'Do NOT induce vomiting'),
    (gen_random_uuid(), 'P332', 'If skin irritation occurs:'),
    (gen_random_uuid(), 'P333', 'If skin irritation or rash occurs:'),
    (gen_random_uuid(), 'P334', 'Immerse in cool water or wrap in wet bandages'),
    (gen_random_uuid(), 'P335', 'Brush off loose particles from skin'),
    (gen_random_uuid(), 'P336', 'Thaw frosted parts with lukewarm water. Do not rub affected area'),
    (gen_random_uuid(), 'P337', 'If eye irritation persists:'),
    (gen_random_uuid(), 'P338', 'Remove contact lenses, if present and easy to do. Continue rinsing'),
    (gen_random_uuid(), 'P340', 'Remove person to fresh air and keep comfortable for breathing'),
    (gen_random_uuid(), 'P341', 'If breathing is difficult, remove person to fresh air and keep comfortable for breathing'),
    (gen_random_uuid(), 'P342', 'If experiencing respiratory symptoms:'),
    (gen_random_uuid(), 'P350', 'Gently wash with plenty of soap and water'),
    (gen_random_uuid(), 'P351', 'Rinse cautiously with water for several minutes'),
    (gen_random_uuid(), 'P352', 'Wash with plenty of water'),
    (gen_random_uuid(), 'P353', 'Rinse skin with water/shower'),
    (gen_random_uuid(), 'P360', 'Rinse immediately contaminated clothing and skin with plenty of water before removing clothes'),
    (gen_random_uuid(), 'P361', 'Take off immediately all contaminated clothing'),
    (gen_random_uuid(), 'P362', 'Take off contaminated clothing and wash before reuse'),
    (gen_random_uuid(), 'P363', 'Wash contaminated clothing before reuse'),
    (gen_random_uuid(), 'P364', 'And wash it before reuse'),
    (gen_random_uuid(), 'P370', 'In case of fire:'),
    (gen_random_uuid(), 'P371', 'In case of major fire and large quantities:'),
    (gen_random_uuid(), 'P372', 'Explosion risk'),
    (gen_random_uuid(), 'P373', 'DO NOT fight fire when fire reaches explosives'),
    (gen_random_uuid(), 'P374', 'Fight fire with normal precautions from a reasonable distance'),
    (gen_random_uuid(), 'P375', 'Fight fire remotely due to the risk of explosion'),
    (gen_random_uuid(), 'P376', 'Stop leak if safe to do so'),
    (gen_random_uuid(), 'P377', 'Leaking gas fire: Do not extinguish unless leak can be stopped safely'),
    (gen_random_uuid(), 'P378', 'Use ... for extinction'),
    (gen_random_uuid(), 'P380', 'Evacuate area'),
    (gen_random_uuid(), 'P381', 'In case of leakage, eliminate all ignition sources'),
    (gen_random_uuid(), 'P390', 'Absorb spillage to prevent material damage'),
    (gen_random_uuid(), 'P391', 'Collect spillage'),
    -- Storage
    (gen_random_uuid(), 'P401', 'Store in accordance with ...'),
    (gen_random_uuid(), 'P402', 'Store in a dry place'),
    (gen_random_uuid(), 'P403', 'Store in a well-ventilated place'),
    (gen_random_uuid(), 'P404', 'Store in a closed container'),
    (gen_random_uuid(), 'P405', 'Store locked up'),
    (gen_random_uuid(), 'P406', 'Store in a corrosive resistant container with a resistant inner liner'),
    (gen_random_uuid(), 'P407', 'Maintain air gap between stacks/pallets'),
    (gen_random_uuid(), 'P410', 'Protect from sunlight'),
    (gen_random_uuid(), 'P411', 'Store at temperatures not exceeding ... °C/...°F'),
    (gen_random_uuid(), 'P412', 'Do not expose to temperatures exceeding 50 °C/122°F'),
    (gen_random_uuid(), 'P413', 'Store bulk masses greater than ... kg/...lbs at temperatures not exceeding ... °C/...°F'),
    (gen_random_uuid(), 'P420', 'Store away from other materials'),
    -- Disposal
    (gen_random_uuid(), 'P501', 'Dispose of contents/container in accordance with local regulations'),
    (gen_random_uuid(), 'P502', 'Refer to manufacturer or supplier for information on recovery or recycling'),
    (gen_random_uuid(), 'P503', 'Refer to manufacturer/supplier/... for information on disposal/recovery/recycling');

-- ----------------------------------------------------------------------------
-- 6. ghs_h_code — ~90 hazard statements (H2xx–H4xx + HMIS1–4)
-- ----------------------------------------------------------------------------

CREATE TABLE ghs_h_code (
    id                UUID        PRIMARY KEY,
    code              VARCHAR(20) NOT NULL,
    hazard_statement  TEXT        NOT NULL,
    active            BOOLEAN     NOT NULL DEFAULT TRUE,

    created_date  TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    modified_date TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    created_by    VARCHAR(255) NOT NULL DEFAULT 'system',
    modified_by   VARCHAR(255) NOT NULL DEFAULT 'system',

    CONSTRAINT uq_ghs_h_code_code UNIQUE (code)
);

CREATE INDEX idx_ghs_h_code_code ON ghs_h_code (code);

INSERT INTO ghs_h_code (id, code, hazard_statement) VALUES
    -- H2xx Physical hazards
    (gen_random_uuid(), 'H200', 'Unstable explosive'),
    (gen_random_uuid(), 'H201', 'Explosive; mass explosion hazard'),
    (gen_random_uuid(), 'H202', 'Explosive; severe projection hazard'),
    (gen_random_uuid(), 'H203', 'Explosive; fire, blast or projection hazard'),
    (gen_random_uuid(), 'H204', 'Fire or projection hazard'),
    (gen_random_uuid(), 'H205', 'May mass explode in fire'),
    (gen_random_uuid(), 'H206', 'Fire, blast or projection hazard; increased risk of explosion if desensitizing agent is reduced'),
    (gen_random_uuid(), 'H207', 'Fire or projection hazard; increased risk of explosion if desensitizing agent is reduced'),
    (gen_random_uuid(), 'H208', 'Fire hazard; increased risk of explosion if desensitizing agent is reduced'),
    (gen_random_uuid(), 'H220', 'Extremely flammable gas'),
    (gen_random_uuid(), 'H221', 'Flammable gas'),
    (gen_random_uuid(), 'H222', 'Extremely flammable aerosol'),
    (gen_random_uuid(), 'H223', 'Flammable aerosol'),
    (gen_random_uuid(), 'H224', 'Extremely flammable liquid and vapour'),
    (gen_random_uuid(), 'H225', 'Highly flammable liquid and vapour'),
    (gen_random_uuid(), 'H226', 'Flammable liquid and vapour'),
    (gen_random_uuid(), 'H227', 'Combustible liquid'),
    (gen_random_uuid(), 'H228', 'Flammable solid'),
    (gen_random_uuid(), 'H229', 'Pressurised container: may burst if heated'),
    (gen_random_uuid(), 'H230', 'May react explosively even in the absence of air'),
    (gen_random_uuid(), 'H231', 'May react explosively even in the absence of air at elevated pressure and/or temperature'),
    (gen_random_uuid(), 'H232', 'May ignite spontaneously if exposed to air'),
    (gen_random_uuid(), 'H240', 'Heating may cause an explosion'),
    (gen_random_uuid(), 'H241', 'Heating may cause a fire or explosion'),
    (gen_random_uuid(), 'H242', 'Heating may cause a fire'),
    (gen_random_uuid(), 'H250', 'Catches fire spontaneously if exposed to air'),
    (gen_random_uuid(), 'H251', 'Self-heating in large quantities; may catch fire'),
    (gen_random_uuid(), 'H252', 'Self-heating in large quantities; may catch fire'),
    (gen_random_uuid(), 'H260', 'In contact with water releases flammable gases which may ignite spontaneously'),
    (gen_random_uuid(), 'H261', 'In contact with water releases flammable gas'),
    (gen_random_uuid(), 'H270', 'May cause or intensify fire; oxidizer'),
    (gen_random_uuid(), 'H271', 'May cause fire or explosion; strong oxidizer'),
    (gen_random_uuid(), 'H272', 'May intensify fire; oxidizer'),
    (gen_random_uuid(), 'H280', 'Contains gas under pressure; may explode if heated'),
    (gen_random_uuid(), 'H281', 'Contains refrigerated gas; may cause cryogenic burns or injury'),
    (gen_random_uuid(), 'H282', 'Extremely flammable chemical under pressure: may explode if heated'),
    (gen_random_uuid(), 'H283', 'Flammable chemical under pressure: may explode if heated'),
    (gen_random_uuid(), 'H284', 'Chemical under pressure: may explode if heated'),
    (gen_random_uuid(), 'H290', 'May be corrosive to metals'),
    -- H3xx Health hazards
    (gen_random_uuid(), 'H300', 'Fatal if swallowed'),
    (gen_random_uuid(), 'H301', 'Toxic if swallowed'),
    (gen_random_uuid(), 'H302', 'Harmful if swallowed'),
    (gen_random_uuid(), 'H303', 'May be harmful if swallowed'),
    (gen_random_uuid(), 'H304', 'May be fatal if swallowed and enters airways'),
    (gen_random_uuid(), 'H305', 'May be harmful if swallowed and enters airways'),
    (gen_random_uuid(), 'H310', 'Fatal in contact with skin'),
    (gen_random_uuid(), 'H311', 'Toxic in contact with skin'),
    (gen_random_uuid(), 'H312', 'Harmful in contact with skin'),
    (gen_random_uuid(), 'H313', 'May be harmful in contact with skin'),
    (gen_random_uuid(), 'H314', 'Causes severe skin burns and eye damage'),
    (gen_random_uuid(), 'H315', 'Causes skin irritation'),
    (gen_random_uuid(), 'H316', 'Causes mild skin irritation'),
    (gen_random_uuid(), 'H317', 'May cause an allergic skin reaction'),
    (gen_random_uuid(), 'H318', 'Causes serious eye damage'),
    (gen_random_uuid(), 'H319', 'Causes serious eye irritation'),
    (gen_random_uuid(), 'H320', 'Causes eye irritation'),
    (gen_random_uuid(), 'H330', 'Fatal if inhaled'),
    (gen_random_uuid(), 'H331', 'Toxic if inhaled'),
    (gen_random_uuid(), 'H332', 'Harmful if inhaled'),
    (gen_random_uuid(), 'H333', 'May be harmful if inhaled'),
    (gen_random_uuid(), 'H334', 'May cause allergy or asthma symptoms or breathing difficulties if inhaled'),
    (gen_random_uuid(), 'H335', 'May cause respiratory irritation'),
    (gen_random_uuid(), 'H336', 'May cause drowsiness or dizziness'),
    (gen_random_uuid(), 'H340', 'May cause genetic defects'),
    (gen_random_uuid(), 'H341', 'Suspected of causing genetic defects'),
    (gen_random_uuid(), 'H350', 'May cause cancer'),
    (gen_random_uuid(), 'H351', 'Suspected of causing cancer'),
    (gen_random_uuid(), 'H360', 'May damage fertility or the unborn child'),
    (gen_random_uuid(), 'H361', 'Suspected of damaging fertility or the unborn child'),
    (gen_random_uuid(), 'H362', 'May cause harm to breast-fed children'),
    (gen_random_uuid(), 'H370', 'Causes damage to organs'),
    (gen_random_uuid(), 'H371', 'May cause damage to organs'),
    (gen_random_uuid(), 'H372', 'Causes damage to organs through prolonged or repeated exposure'),
    (gen_random_uuid(), 'H373', 'May cause damage to organs through prolonged or repeated exposure'),
    -- H4xx Environmental hazards
    (gen_random_uuid(), 'H400', 'Very toxic to aquatic life'),
    (gen_random_uuid(), 'H401', 'Toxic to aquatic life'),
    (gen_random_uuid(), 'H402', 'Harmful to aquatic life'),
    (gen_random_uuid(), 'H410', 'Very toxic to aquatic life with long lasting effects'),
    (gen_random_uuid(), 'H411', 'Toxic to aquatic life with long lasting effects'),
    (gen_random_uuid(), 'H412', 'Harmful to aquatic life with long lasting effects'),
    (gen_random_uuid(), 'H413', 'May cause long lasting harmful effects to aquatic life'),
    (gen_random_uuid(), 'H420', 'Harms public health and the environment by destroying ozone in the upper atmosphere'),
    -- HMIS hazard ratings
    (gen_random_uuid(), 'HMIS1', 'HMIS Health Hazard Rating 1 – Slight hazard'),
    (gen_random_uuid(), 'HMIS2', 'HMIS Health Hazard Rating 2 – Moderate hazard'),
    (gen_random_uuid(), 'HMIS3', 'HMIS Health Hazard Rating 3 – Serious hazard'),
    (gen_random_uuid(), 'HMIS4', 'HMIS Health Hazard Rating 4 – Severe hazard');

-- ----------------------------------------------------------------------------
-- 7. ghs_ppe — ~32 personal protective equipment items
-- ----------------------------------------------------------------------------

CREATE TABLE ghs_ppe (
    id                     UUID         PRIMARY KEY,
    description            VARCHAR(255) NOT NULL,
    pictogram_document_id  UUID,
    active                 BOOLEAN      NOT NULL DEFAULT TRUE,

    created_date  TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    modified_date TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    created_by    VARCHAR(255) NOT NULL DEFAULT 'system',
    modified_by   VARCHAR(255) NOT NULL DEFAULT 'system',

    CONSTRAINT uq_ghs_ppe_description UNIQUE (description)
);

CREATE INDEX idx_ghs_ppe_description ON ghs_ppe (description);

INSERT INTO ghs_ppe (id, description) VALUES
    (gen_random_uuid(), 'Wear safety glasses'),
    (gen_random_uuid(), 'Wear chemical splash goggles'),
    (gen_random_uuid(), 'Wear face shield'),
    (gen_random_uuid(), 'Wear dust mask'),
    (gen_random_uuid(), 'Wear half-face respirator'),
    (gen_random_uuid(), 'Wear full-face respirator'),
    (gen_random_uuid(), 'Wear supplied-air respirator'),
    (gen_random_uuid(), 'Wear self-contained breathing apparatus'),
    (gen_random_uuid(), 'Wear respiratory protection'),
    (gen_random_uuid(), 'Wear latex gloves'),
    (gen_random_uuid(), 'Wear nitrile gloves'),
    (gen_random_uuid(), 'Wear neoprene gloves'),
    (gen_random_uuid(), 'Wear butyl rubber gloves'),
    (gen_random_uuid(), 'Wear insulated gloves'),
    (gen_random_uuid(), 'Wear protective gloves'),
    (gen_random_uuid(), 'Wear lab coat'),
    (gen_random_uuid(), 'Wear chemical resistant apron'),
    (gen_random_uuid(), 'Wear protective clothing'),
    (gen_random_uuid(), 'Wear flame-retardant clothing'),
    (gen_random_uuid(), 'Wear safety shoes'),
    (gen_random_uuid(), 'Wear chemical-resistant boots'),
    (gen_random_uuid(), 'Wear anti-static footwear'),
    (gen_random_uuid(), 'Use in a fume hood'),
    (gen_random_uuid(), 'Use local exhaust ventilation'),
    (gen_random_uuid(), 'Ensure adequate general ventilation'),
    (gen_random_uuid(), 'Ground and bond container'),
    (gen_random_uuid(), 'Use non-sparking tools'),
    (gen_random_uuid(), 'Keep away from ignition sources'),
    (gen_random_uuid(), 'No eating, drinking or smoking'),
    (gen_random_uuid(), 'Wash hands thoroughly after handling'),
    (gen_random_uuid(), 'Emergency eyewash station required'),
    (gen_random_uuid(), 'Emergency shower required');

-- ----------------------------------------------------------------------------
-- 8. rawmaterial_ghs_risk — 1:1 with rawmaterial
-- ----------------------------------------------------------------------------

CREATE TABLE rawmaterial_ghs_risk (
    rawmaterial_id  UUID PRIMARY KEY,
    signal_word_id  UUID,
    comment         TEXT,

    created_date  TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    modified_date TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    created_by    VARCHAR(255) NOT NULL DEFAULT 'system',
    modified_by   VARCHAR(255) NOT NULL DEFAULT 'system',

    CONSTRAINT fk_ghs_risk_rawmaterial  FOREIGN KEY (rawmaterial_id)  REFERENCES rawmaterial (id) ON DELETE CASCADE,
    CONSTRAINT fk_ghs_risk_signal_word  FOREIGN KEY (signal_word_id)   REFERENCES ghs_signal_word (id)
);

CREATE INDEX idx_ghs_risk_signal_word ON rawmaterial_ghs_risk (signal_word_id);

-- ----------------------------------------------------------------------------
-- 9. rawmaterial_ghs_risk junction tables
-- ----------------------------------------------------------------------------

CREATE TABLE rawmaterial_ghs_risk_classification (
    rawmaterial_id    UUID NOT NULL,
    classification_id UUID NOT NULL,

    CONSTRAINT pk_ghs_risk_classification PRIMARY KEY (rawmaterial_id, classification_id),
    CONSTRAINT fk_ghs_risk_cls_risk       FOREIGN KEY (rawmaterial_id)    REFERENCES rawmaterial_ghs_risk (rawmaterial_id) ON DELETE CASCADE,
    CONSTRAINT fk_ghs_risk_cls_cls        FOREIGN KEY (classification_id) REFERENCES ghs_classification (id)
);

CREATE TABLE rawmaterial_ghs_risk_code (
    rawmaterial_id UUID NOT NULL,
    risk_code_id   UUID NOT NULL,

    CONSTRAINT pk_ghs_risk_code     PRIMARY KEY (rawmaterial_id, risk_code_id),
    CONSTRAINT fk_ghs_risk_code_risk FOREIGN KEY (rawmaterial_id) REFERENCES rawmaterial_ghs_risk (rawmaterial_id) ON DELETE CASCADE,
    CONSTRAINT fk_ghs_risk_code_rc   FOREIGN KEY (risk_code_id)   REFERENCES ghs_risk_code (id)
);

CREATE TABLE rawmaterial_ghs_risk_euh_code (
    rawmaterial_id UUID NOT NULL,
    euh_code_id    UUID NOT NULL,

    CONSTRAINT pk_ghs_risk_euh      PRIMARY KEY (rawmaterial_id, euh_code_id),
    CONSTRAINT fk_ghs_risk_euh_risk FOREIGN KEY (rawmaterial_id) REFERENCES rawmaterial_ghs_risk (rawmaterial_id) ON DELETE CASCADE,
    CONSTRAINT fk_ghs_risk_euh_euh  FOREIGN KEY (euh_code_id)    REFERENCES ghs_euh_code (id)
);

CREATE TABLE rawmaterial_ghs_risk_p_code (
    rawmaterial_id UUID NOT NULL,
    p_code_id      UUID NOT NULL,

    CONSTRAINT pk_ghs_risk_p      PRIMARY KEY (rawmaterial_id, p_code_id),
    CONSTRAINT fk_ghs_risk_p_risk FOREIGN KEY (rawmaterial_id) REFERENCES rawmaterial_ghs_risk (rawmaterial_id) ON DELETE CASCADE,
    CONSTRAINT fk_ghs_risk_p_p    FOREIGN KEY (p_code_id)      REFERENCES ghs_p_code (id)
);

-- ----------------------------------------------------------------------------
-- 10. rawmaterial_ghs_labeling — 1:1 with rawmaterial
-- ----------------------------------------------------------------------------

CREATE TABLE rawmaterial_ghs_labeling (
    rawmaterial_id UUID PRIMARY KEY,

    created_date  TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    modified_date TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    created_by    VARCHAR(255) NOT NULL DEFAULT 'system',
    modified_by   VARCHAR(255) NOT NULL DEFAULT 'system',

    CONSTRAINT fk_ghs_labeling_rawmaterial FOREIGN KEY (rawmaterial_id) REFERENCES rawmaterial (id) ON DELETE CASCADE
);

-- ----------------------------------------------------------------------------
-- 11. rawmaterial_ghs_labeling junction tables
-- ----------------------------------------------------------------------------

CREATE TABLE rawmaterial_ghs_labeling_h_code (
    rawmaterial_id UUID NOT NULL,
    h_code_id      UUID NOT NULL,

    CONSTRAINT pk_ghs_labeling_h      PRIMARY KEY (rawmaterial_id, h_code_id),
    CONSTRAINT fk_ghs_labeling_h_lab  FOREIGN KEY (rawmaterial_id) REFERENCES rawmaterial_ghs_labeling (rawmaterial_id) ON DELETE CASCADE,
    CONSTRAINT fk_ghs_labeling_h_h    FOREIGN KEY (h_code_id)      REFERENCES ghs_h_code (id)
);

CREATE TABLE rawmaterial_ghs_labeling_ppe (
    rawmaterial_id UUID NOT NULL,
    ppe_id         UUID NOT NULL,

    CONSTRAINT pk_ghs_labeling_ppe      PRIMARY KEY (rawmaterial_id, ppe_id),
    CONSTRAINT fk_ghs_labeling_ppe_lab  FOREIGN KEY (rawmaterial_id) REFERENCES rawmaterial_ghs_labeling (rawmaterial_id) ON DELETE CASCADE,
    CONSTRAINT fk_ghs_labeling_ppe_ppe  FOREIGN KEY (ppe_id)         REFERENCES ghs_ppe (id)
);
