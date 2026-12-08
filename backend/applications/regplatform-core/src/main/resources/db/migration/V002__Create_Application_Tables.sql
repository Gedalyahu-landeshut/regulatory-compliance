-- V002__Create_Application_Tables.sql
-- Application Domain Tables
-- Complete schema for Regplatform application entities

--
-- Name: alert_label; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE alert_label (
    id uuid NOT NULL,
    created_by character varying(100),
    created_date timestamp(6) with time zone,
    modified_by character varying(100),
    modified_date timestamp(6) with time zone,
    description character varying(1000),
    name character varying(255) NOT NULL
);


--
-- Name: allergen_composition; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE allergen_composition (
    id uuid NOT NULL,
    created_by character varying(100),
    created_date timestamp(6) with time zone,
    modified_by character varying(100),
    modified_date timestamp(6) with time zone,
    percentage_max numeric(10,6),
    percentage_min numeric(10,6),
    percentage_used numeric(10,6) NOT NULL,
    reach_registration_number character varying(200),
    composition_id uuid NOT NULL,
    origins uuid,
    selected_cas_number character varying(50),
    substance_id uuid NOT NULL
);


--
-- Name: alternative_supplier; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE alternative_supplier (
    id uuid NOT NULL,
    created_by character varying(100),
    created_date timestamp(6) with time zone,
    modified_by character varying(100),
    modified_date timestamp(6) with time zone,
    average_price_eur numeric(10,4),
    china_manufacturer boolean,
    china_rm_name text,
    csar_code character varying(50),
    distributor_id uuid,
    dossier_updated date,
    lead_time_days integer,
    manufacturer_id uuid,
    moq numeric(10,4),
    pack_size numeric(10,4),
    price_update_date date,
    rawmaterial_id uuid NOT NULL,
    reach_status_id uuid,
    site_id uuid NOT NULL,
    status character varying(255) NOT NULL,
    supplier_code character varying(50),
    supplier_id uuid NOT NULL,
    trade_name character varying(100) NOT NULL,
    unit_id uuid,
    CONSTRAINT alternative_supplier_status_check CHECK (((status)::text = ANY ((ARRAY['ACTIVE'::character varying, 'INACTIVE'::character varying])::text[])))
);


--
-- Name: carbon_footprint_unit; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE carbon_footprint_unit (
    id uuid NOT NULL,
    created_by character varying(100),
    created_date timestamp(6) with time zone,
    modified_by character varying(100),
    modified_date timestamp(6) with time zone,
    name character varying(200) NOT NULL
);


--
-- Name: cas_number; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE cas_number (
    value character varying(50) NOT NULL,
    created_date timestamp(6) with time zone NOT NULL
);


--
-- Name: chemical_category; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE chemical_category (
    id uuid NOT NULL,
    created_by character varying(100),
    created_date timestamp(6) with time zone,
    modified_by character varying(100),
    modified_date timestamp(6) with time zone,
    name character varying(200) NOT NULL
);


--
-- Name: code_generation_setting; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE code_generation_setting (
    id uuid NOT NULL,
    created_by character varying(100),
    created_date timestamp(6) with time zone,
    modified_by character varying(100),
    modified_date timestamp(6) with time zone,
    code_type character varying(50) NOT NULL,
    description character varying(500),
    prefix character varying(50) NOT NULL
);


--
-- Name: country; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE country (
    code character varying(100) NOT NULL,
    created_by character varying(100),
    created_date timestamp(6) with time zone,
    modified_by character varying(100),
    modified_date timestamp(6) with time zone,
    name character varying(255) NOT NULL,
    region character varying(255)
);


--
-- Name: document_core; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE document_core (
    id uuid NOT NULL,
    created_by character varying(100),
    created_date timestamp(6) with time zone,
    modified_by character varying(100),
    modified_date timestamp(6) with time zone,
    checksum character varying(64),
    comment text,
    file_content bytea,
    file_extension character varying(10),
    file_name character varying(255) NOT NULL,
    file_size bigint NOT NULL,
    is_latest boolean NOT NULL,
    mime_type character varying(100) NOT NULL,
    name character varying(255) NOT NULL,
    storage_key character varying(500) NOT NULL,
    storage_type character varying(20) NOT NULL,
    version integer NOT NULL,
    parent_document_id uuid,
    CONSTRAINT document_core_storage_type_check CHECK (((storage_type)::text = ANY ((ARRAY['BLOB'::character varying, 'LOCAL_FS'::character varying, 'S3'::character varying])::text[])))
);


--
-- Name: document_type; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE document_type (
    id uuid NOT NULL,
    created_by character varying(100),
    created_date timestamp(6) with time zone,
    modified_by character varying(100),
    modified_date timestamp(6) with time zone,
    active boolean NOT NULL,
    code character varying(50) NOT NULL,
    description character varying(500),
    display_order integer NOT NULL,
    name character varying(100) NOT NULL
);


--
-- Name: einecs_number; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE einecs_number (
    value character varying(50) NOT NULL,
    created_date timestamp(6) with time zone NOT NULL
);


--
-- Name: impurity; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE impurity (
    id uuid NOT NULL,
    created_by character varying(100),
    created_date timestamp(6) with time zone,
    modified_by character varying(100),
    modified_date timestamp(6) with time zone,
    comment text,
    name character varying(200) NOT NULL
);


--
-- Name: impurity_cas_number; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE impurity_cas_number (
    id uuid NOT NULL,
    created_by character varying(100),
    created_date timestamp(6) with time zone,
    modified_by character varying(100),
    modified_date timestamp(6) with time zone,
    cas_number_value character varying(50) NOT NULL,
    impurity_id uuid NOT NULL
);


--
-- Name: impurity_composition; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE impurity_composition (
    id uuid NOT NULL,
    created_by character varying(100),
    created_date timestamp(6) with time zone,
    modified_by character varying(100),
    modified_date timestamp(6) with time zone,
    comment text,
    concentration_unit character varying(20) NOT NULL,
    max_concentration numeric(16,6),
    min_concentration numeric(16,6),
    composition_id uuid NOT NULL,
    impurity_id uuid NOT NULL,
    CONSTRAINT impurity_composition_concentration_unit_check CHECK (((concentration_unit)::text = ANY ((ARRAY['PPM'::character varying, 'PPB'::character varying, 'PERCENT'::character varying])::text[])))
);


--
-- Name: impurity_restriction; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE impurity_restriction (
    id uuid NOT NULL,
    created_by character varying(100),
    created_date timestamp(6) with time zone,
    modified_by character varying(100),
    modified_date timestamp(6) with time zone,
    comment text,
    max_concentration_unit character varying(20),
    max_concentration_value numeric(16,6),
    impurity_id uuid NOT NULL,
    restriction_list_id uuid NOT NULL,
    CONSTRAINT impurity_restriction_max_concentration_unit_check CHECK (((max_concentration_unit)::text = ANY ((ARRAY['PPM'::character varying, 'PPB'::character varying, 'PERCENT'::character varying])::text[])))
);


--
-- Name: impurity_restriction_applications; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE impurity_restriction_applications (
    restriction_id uuid NOT NULL,
    application_id uuid NOT NULL
);


--
-- Name: inci; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE inci (
    id uuid NOT NULL,
    created_by character varying(100),
    created_date timestamp(6) with time zone,
    modified_by character varying(100),
    modified_date timestamp(6) with time zone,
    annex_reference character varying(200),
    comment character varying(2000),
    eu_inventory_source character varying(200),
    name text NOT NULL,
    us_inventory_source character varying(200),
    us_monograph character varying(200)
);


--
-- Name: ingredient_composition; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE ingredient_composition (
    id uuid NOT NULL,
    created_by character varying(100),
    created_date timestamp(6) with time zone,
    modified_by character varying(100),
    modified_date timestamp(6) with time zone,
    percentage_max numeric(10,6),
    percentage_min numeric(10,6),
    percentage_used numeric(10,6) NOT NULL,
    reach_registration_number character varying(200),
    composition_id uuid NOT NULL,
    origins uuid,
    selected_cas_number character varying(50),
    substance_id uuid NOT NULL
);


--
-- Name: internal_status; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE internal_status (
    id uuid NOT NULL,
    created_by character varying(100),
    created_date timestamp(6) with time zone,
    modified_by character varying(100),
    modified_date timestamp(6) with time zone,
    code character varying(100) NOT NULL,
    color character varying(255) NOT NULL
);


--
-- Name: language; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE language (
    code character varying(2) NOT NULL,
    created_by character varying(100),
    created_date timestamp(6) with time zone,
    modified_by character varying(100),
    modified_date timestamp(6) with time zone,
    name character varying(100) NOT NULL,
    native_name character varying(100) NOT NULL
);


--
-- Name: main_origin; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE main_origin (
    id uuid NOT NULL,
    created_by character varying(100),
    created_date timestamp(6) with time zone,
    modified_by character varying(100),
    modified_date timestamp(6) with time zone,
    name character varying(255) NOT NULL
);


--
-- Name: origin_type; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE origin_type (
    id uuid NOT NULL,
    created_by character varying(100),
    created_date timestamp(6) with time zone,
    modified_by character varying(100),
    modified_date timestamp(6) with time zone,
    name character varying(200) NOT NULL
);


--
-- Name: product_type; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE product_type (
    id uuid NOT NULL,
    created_by character varying(100),
    created_date timestamp(6) with time zone,
    modified_by character varying(100),
    modified_date timestamp(6) with time zone,
    name character varying(200) NOT NULL
);


--
-- Name: qrtz_blob_triggers; Type: TABLE; Schema: public; Owner: -
--

--
-- Name: raw_material_country_origin; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE raw_material_country_origin (
    id uuid NOT NULL,
    created_by character varying(100),
    created_date timestamp(6) with time zone,
    modified_by character varying(100),
    modified_date timestamp(6) with time zone,
    display_order integer NOT NULL,
    percentage numeric(7,4),
    country_code character varying(100) NOT NULL,
    raw_material_id uuid NOT NULL
);


--
-- Name: raw_material_document; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE raw_material_document (
    id uuid NOT NULL,
    created_by character varying(100),
    created_on timestamp(6) with time zone,
    updated_by character varying(100),
    updated_on timestamp(6) with time zone,
    comment text,
    document_date date,
    document_expiration_date date,
    document_request_date date,
    raw_material_id uuid NOT NULL,
    status character varying(20) NOT NULL,
    document_core_id uuid NOT NULL,
    document_type_id uuid NOT NULL,
    language_code character varying(2) NOT NULL,
    CONSTRAINT raw_material_document_status_check CHECK (((status)::text = ANY ((ARRAY['ACTIVE'::character varying, 'EXPIRED'::character varying, 'EXPIRING_SOON'::character varying, 'MISSING'::character varying])::text[])))
);


--
-- Name: raw_material_fto; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE raw_material_fto (
    id uuid NOT NULL,
    created_by character varying(100),
    created_date timestamp(6) with time zone,
    modified_by character varying(100),
    modified_date timestamp(6) with time zone,
    fto_text text NOT NULL,
    raw_material_id uuid NOT NULL
);


--
-- Name: raw_material_natural_index; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE raw_material_natural_index (
    id uuid NOT NULL,
    created_by character varying(100),
    created_date timestamp(6) with time zone,
    modified_by character varying(100),
    modified_date timestamp(6) with time zone,
    cosmos_cpai numeric(9,6),
    cosmos_organic_cpai numeric(9,6),
    cosmos_organic_ppai numeric(9,6),
    cosmos_ppai numeric(9,6),
    cosmos_synthetic numeric(9,6),
    cosmos_synthetic_graft numeric(9,6),
    iso_natural_content numeric(7,4),
    iso_natural_origin_content numeric(7,4),
    iso_organic_content numeric(7,4),
    iso_organic_origin_content numeric(7,4),
    raw_material_id uuid NOT NULL
);


--
-- Name: raw_material_note; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE raw_material_note (
    id uuid NOT NULL,
    created_by character varying(100),
    created_date timestamp(6) with time zone,
    modified_by character varying(100),
    modified_date timestamp(6) with time zone,
    note_text text NOT NULL,
    raw_material_id uuid NOT NULL
);


--
-- Name: raw_material_origin; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE raw_material_origin (
    id uuid NOT NULL,
    created_by character varying(100),
    created_date timestamp(6) with time zone,
    modified_by character varying(100),
    modified_date timestamp(6) with time zone,
    display_order integer NOT NULL,
    percentage numeric(7,4),
    main_origin_id uuid NOT NULL,
    raw_material_id uuid NOT NULL
);


--
-- Name: raw_material_origin_type; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE raw_material_origin_type (
    id uuid NOT NULL,
    created_by character varying(100),
    created_date timestamp(6) with time zone,
    modified_by character varying(100),
    modified_date timestamp(6) with time zone,
    display_order integer NOT NULL,
    percentage numeric(7,4),
    origin_type_id uuid NOT NULL,
    raw_material_id uuid NOT NULL
);


--
-- Name: raw_material_spm_status; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE raw_material_spm_status (
    id uuid NOT NULL,
    created_by character varying(100),
    created_date timestamp(6) with time zone,
    modified_by character varying(100),
    modified_date timestamp(6) with time zone,
    assessment_method character varying(500),
    results text,
    status_justification character varying(1000),
    raw_material_id uuid NOT NULL,
    spm_status_id uuid NOT NULL
);


--
-- Name: raw_material_sustainability_component; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE raw_material_sustainability_component (
    id uuid NOT NULL,
    created_by character varying(100),
    created_date timestamp(6) with time zone,
    modified_by character varying(100),
    modified_date timestamp(6) with time zone,
    certification character varying(500),
    certification_number character varying(200),
    component character varying(500) NOT NULL,
    display_order integer NOT NULL,
    geographic_origin_code character varying(100),
    raw_material_id uuid NOT NULL
);


--
-- Name: raw_material_testing_status; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE raw_material_testing_status (
    id uuid NOT NULL,
    created_by character varying(100),
    created_date timestamp(6) with time zone,
    modified_by character varying(100),
    modified_date timestamp(6) with time zone,
    comment character varying(2000),
    no_animal_testing_after_march_2009 boolean NOT NULL,
    raw_material_id uuid NOT NULL
);


--
-- Name: raw_material_warning; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE raw_material_warning (
    id uuid NOT NULL,
    created_by character varying(100),
    created_date timestamp(6) with time zone,
    modified_by character varying(100),
    modified_date timestamp(6) with time zone,
    notes character varying(2000),
    pictogram character varying(50) NOT NULL,
    alert_label_id uuid NOT NULL,
    raw_material_id uuid NOT NULL,
    CONSTRAINT raw_material_warning_pictogram_check CHECK (((pictogram)::text = ANY ((ARRAY['GREEN'::character varying, 'RED'::character varying, 'QUESTION'::character varying, 'NA'::character varying])::text[])))
);


--
-- Name: rawmaterial; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE rawmaterial (
    id uuid NOT NULL,
    created_by character varying(100),
    created_date timestamp(6) with time zone,
    modified_by character varying(100),
    modified_date timestamp(6) with time zone,
    chemical_category_composition text,
    commercial_name character varying(200) NOT NULL,
    details_of_origins text,
    manufacturing_process text,
    starting_compound text,
    chemical_category_id uuid
);


--
-- Name: rawmaterial_code_history; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE rawmaterial_code_history (
    id uuid NOT NULL,
    created_by character varying(100),
    created_date timestamp(6) with time zone,
    modified_by character varying(100),
    modified_date timestamp(6) with time zone,
    previous_code character varying(100) NOT NULL,
    rawmaterial_id uuid NOT NULL,
    site_id uuid NOT NULL
);


--
-- Name: rawmaterial_composition; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE rawmaterial_composition (
    id uuid NOT NULL,
    created_by character varying(100),
    created_date timestamp(6) with time zone,
    modified_by character varying(100),
    modified_date timestamp(6) with time zone,
    effective_date date NOT NULL,
    rawmaterial_id uuid,
    status character varying(255) NOT NULL,
    version_comment text NOT NULL,
    version_number integer NOT NULL,
    CONSTRAINT rawmaterial_composition_status_check CHECK (((status)::text = ANY ((ARRAY['DRAFT'::character varying, 'ACTIVE'::character varying, 'SUPERSEDED'::character varying])::text[])))
);


--
-- Name: rawmaterial_description; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE rawmaterial_description (
    rawmaterial_id uuid NOT NULL,
    created_by character varying(100),
    created_date timestamp(6) with time zone,
    modified_by character varying(100),
    modified_date timestamp(6) with time zone,
    description text,
    launch_date date,
    product_type_id uuid
);


--
-- Name: rawmaterial_favorite; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE rawmaterial_favorite (
    id uuid NOT NULL,
    created_by character varying(100),
    created_date timestamp(6) with time zone,
    modified_by character varying(100),
    modified_date timestamp(6) with time zone,
    user_id character varying(255) NOT NULL,
    raw_material_id uuid NOT NULL
);


--
-- Name: rawmaterial_internal_status; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE rawmaterial_internal_status (
    id uuid NOT NULL,
    created_by character varying(100),
    created_date timestamp(6) with time zone,
    modified_by character varying(100),
    modified_date timestamp(6) with time zone,
    internal_status_id uuid NOT NULL,
    rawmaterial_id uuid NOT NULL
);


--
-- Name: rawmaterial_multisourcing; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE rawmaterial_multisourcing (
    id uuid NOT NULL,
    created_by character varying(100),
    created_date timestamp(6) with time zone,
    modified_by character varying(100),
    modified_date timestamp(6) with time zone,
    multisourcing_code character varying(100) NOT NULL,
    multisourcing_order integer NOT NULL,
    raw_material_id uuid NOT NULL
);


--
-- Name: rawmaterial_properties; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE rawmaterial_properties (
    rawmaterial_id uuid NOT NULL,
    rawmaterial_property_definitions_id uuid NOT NULL,
    created_by character varying(100),
    created_date timestamp(6) with time zone,
    modified_by character varying(100),
    modified_date timestamp(6) with time zone
);


--
-- Name: rawmaterial_property_definitions; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE rawmaterial_property_definitions (
    id uuid NOT NULL,
    created_by character varying(100),
    created_date timestamp(6) with time zone,
    modified_by character varying(100),
    modified_date timestamp(6) with time zone,
    name character varying(200) NOT NULL
);


--
-- Name: rawmaterial_regulatory_notes; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE rawmaterial_regulatory_notes (
    id uuid NOT NULL,
    created_by character varying(100),
    created_date timestamp(6) with time zone,
    modified_by character varying(100),
    modified_date timestamp(6) with time zone,
    notes text NOT NULL,
    rawmaterial_id uuid NOT NULL
);


--
-- Name: rawmaterial_site; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE rawmaterial_site (
    id uuid NOT NULL,
    created_by character varying(100),
    created_date timestamp(6) with time zone,
    modified_by character varying(100),
    modified_date timestamp(6) with time zone,
    price_per_unit numeric(10,4),
    rawmaterial_code character varying(100),
    rawmaterial_id uuid NOT NULL,
    site_id uuid NOT NULL,
    unit_id uuid
);


--
-- Name: rawmaterial_supplier; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE rawmaterial_supplier (
    id uuid NOT NULL,
    created_by character varying(100),
    created_date timestamp(6) with time zone,
    modified_by character varying(100),
    modified_date timestamp(6) with time zone,
    rawmaterial_id uuid NOT NULL,
    supplier_id uuid NOT NULL
);


--
-- Name: rawmaterial_view_history; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE rawmaterial_view_history (
    id uuid NOT NULL,
    created_by character varying(100),
    created_date timestamp(6) with time zone,
    modified_by character varying(100),
    modified_date timestamp(6) with time zone,
    user_id character varying(255) NOT NULL,
    viewed_at timestamp(6) with time zone NOT NULL,
    raw_material_id uuid NOT NULL
);


--
-- Name: reach_status; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE reach_status (
    id uuid NOT NULL,
    created_by character varying(100),
    created_date timestamp(6) with time zone,
    modified_by character varying(100),
    modified_date timestamp(6) with time zone,
    code character varying(100) NOT NULL,
    description text NOT NULL,
    display_order integer NOT NULL
);


--
-- Name: regulatory_note; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE regulatory_note (
    id uuid NOT NULL,
    created_by character varying(100),
    created_date timestamp(6) with time zone,
    modified_by character varying(100),
    modified_date timestamp(6) with time zone,
    content text NOT NULL,
    substance_id uuid NOT NULL
);


--
-- Name: restriction_applications; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE restriction_applications (
    restriction_id uuid NOT NULL,
    application_id uuid NOT NULL
);


--
-- Name: restriction_list; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE restriction_list (
    id uuid NOT NULL,
    created_by character varying(100),
    created_date timestamp(6) with time zone,
    modified_by character varying(100),
    modified_date timestamp(6) with time zone,
    description text,
    name character varying(255) NOT NULL
);


--
-- Name: site; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE site (
    id uuid NOT NULL,
    created_by character varying(100),
    created_date timestamp(6) with time zone,
    modified_by character varying(100),
    modified_date timestamp(6) with time zone,
    code character varying(100) NOT NULL,
    name character varying(255) NOT NULL
);


--
-- Name: spm_status; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE spm_status (
    id uuid NOT NULL,
    created_by character varying(100),
    created_date timestamp(6) with time zone,
    modified_by character varying(100),
    modified_date timestamp(6) with time zone,
    assessment_method character varying(500),
    results text,
    status_justification character varying(1000),
    status_value character varying(100) NOT NULL
);


--
-- Name: substance; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE substance (
    id uuid NOT NULL,
    created_by character varying(100),
    created_date timestamp(6) with time zone,
    modified_by character varying(100),
    modified_date timestamp(6) with time zone,
    allergens_26 boolean,
    regulatory_notes text,
    eu_inci_id uuid NOT NULL,
    us_inci_id uuid NOT NULL
);


--
-- Name: substance_alias; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE substance_alias (
    id uuid NOT NULL,
    created_by character varying(100),
    created_date timestamp(6) with time zone,
    modified_by character varying(100),
    modified_date timestamp(6) with time zone,
    alias_type_id uuid NOT NULL,
    inci_id uuid NOT NULL,
    substance_id uuid NOT NULL
);


--
-- Name: substance_alias_type; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE substance_alias_type (
    id uuid NOT NULL,
    created_by character varying(100),
    created_date timestamp(6) with time zone,
    modified_by character varying(100),
    modified_date timestamp(6) with time zone,
    name character varying(255)
);


--
-- Name: substance_allergen_group; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE substance_allergen_group (
    id uuid NOT NULL,
    created_by character varying(100),
    created_date timestamp(6) with time zone,
    modified_by character varying(100),
    modified_date timestamp(6) with time zone,
    name character varying(255)
);


--
-- Name: substance_allergen_group_assignment; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE substance_allergen_group_assignment (
    substance_id uuid NOT NULL,
    created_by character varying(100),
    created_date timestamp(6) with time zone,
    modified_by character varying(100),
    modified_date timestamp(6) with time zone,
    group_id uuid NOT NULL
);


--
-- Name: substance_application_and_use; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE substance_application_and_use (
    id uuid NOT NULL,
    created_by character varying(100),
    created_date timestamp(6) with time zone,
    modified_by character varying(100),
    modified_date timestamp(6) with time zone,
    category character varying(50) NOT NULL,
    description text,
    name character varying(500) NOT NULL,
    CONSTRAINT substance_application_and_use_category_check CHECK (((category)::text = ANY ((ARRAY['PRODUCT_FORM'::character varying, 'TARGET_AREA'::character varying, 'AGE_GROUP'::character varying, 'OTHER'::character varying])::text[])))
);


--
-- Name: substance_class; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE substance_class (
    id uuid NOT NULL,
    created_by character varying(100),
    created_date timestamp(6) with time zone,
    modified_by character varying(100),
    modified_date timestamp(6) with time zone,
    name character varying(255)
);


--
-- Name: substance_class_assignment; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE substance_class_assignment (
    substance_id uuid NOT NULL,
    created_by character varying(100),
    created_date timestamp(6) with time zone,
    modified_by character varying(100),
    modified_date timestamp(6) with time zone,
    substance_class_id uuid NOT NULL
);


--
-- Name: substance_document; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE substance_document (
    id uuid NOT NULL,
    comment text,
    substance_id uuid NOT NULL,
    document_core_id uuid NOT NULL
);


--
-- Name: substance_family; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE substance_family (
    id uuid NOT NULL,
    created_by character varying(100),
    created_date timestamp(6) with time zone,
    modified_by character varying(100),
    modified_date timestamp(6) with time zone,
    name character varying(255)
);


--
-- Name: substance_family_assignment; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE substance_family_assignment (
    id uuid NOT NULL,
    created_by character varying(100),
    created_date timestamp(6) with time zone,
    modified_by character varying(100),
    modified_date timestamp(6) with time zone,
    substance_id uuid NOT NULL,
    family_id uuid NOT NULL
);


--
-- Name: substance_function; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE substance_function (
    id uuid NOT NULL,
    created_by character varying(100),
    created_date timestamp(6) with time zone,
    modified_by character varying(100),
    modified_date timestamp(6) with time zone,
    name character varying(255),
    type character varying(255)
);


--
-- Name: substance_function_assignment; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE substance_function_assignment (
    substance_id uuid NOT NULL,
    created_by character varying(100),
    created_date timestamp(6) with time zone,
    modified_by character varying(100),
    modified_date timestamp(6) with time zone,
    substance_function_id uuid NOT NULL
);


--
-- Name: substance_function_inventory; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE substance_function_inventory (
    id uuid NOT NULL,
    created_by character varying(100),
    created_date timestamp(6) with time zone,
    modified_by character varying(100),
    modified_date timestamp(6) with time zone,
    name character varying(255)
);


--
-- Name: substance_function_inventory_assignment; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE substance_function_inventory_assignment (
    id uuid NOT NULL,
    created_by character varying(100),
    created_date timestamp(6) with time zone,
    modified_by character varying(100),
    modified_date timestamp(6) with time zone,
    substance_id uuid NOT NULL,
    function_inventory_id uuid NOT NULL
);


--
-- Name: substance_identifier; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE substance_identifier (
    id uuid NOT NULL,
    created_by character varying(100),
    created_date timestamp(6) with time zone,
    modified_by character varying(100),
    modified_date timestamp(6) with time zone,
    source character varying(200),
    substance_id uuid NOT NULL
);


--
-- Name: substance_identifier_cas; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE substance_identifier_cas (
    id uuid NOT NULL,
    created_by character varying(100),
    created_date timestamp(6) with time zone,
    modified_by character varying(100),
    modified_date timestamp(6) with time zone,
    cas_number_value character varying(50) NOT NULL,
    substance_identifier_id uuid NOT NULL
);


--
-- Name: substance_identifier_einecs; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE substance_identifier_einecs (
    id uuid NOT NULL,
    created_by character varying(100),
    created_date timestamp(6) with time zone,
    modified_by character varying(100),
    modified_date timestamp(6) with time zone,
    einecs_number_value character varying(50) NOT NULL,
    substance_identifier_id uuid NOT NULL
);


--
-- Name: substance_restriction; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE substance_restriction (
    id uuid NOT NULL,
    created_by character varying(100),
    created_date timestamp(6) with time zone,
    modified_by character varying(100),
    modified_date timestamp(6) with time zone,
    allowed_until date,
    application_and_use_notes text,
    date_of_revision date,
    initial_listing_date date,
    internal_comment character varying(5000),
    labeling_requirements character varying(5000),
    maximum_percentage numeric(9,6),
    observations character varying(5000),
    regulatory_category character varying(500),
    regulatory_reference character varying(2000),
    safety_concern character varying(1000),
    source character varying(1000),
    substance_restriction_type character varying(50) NOT NULL,
    country_code character varying(100) NOT NULL,
    substance_id uuid NOT NULL,
    CONSTRAINT substance_restriction_substance_restriction_type_check CHECK (((substance_restriction_type)::text = ANY ((ARRAY['LISTED'::character varying, 'UNLISTED'::character varying, 'REGULATED'::character varying, 'FORBIDDEN'::character varying, 'AUTHORIZED'::character varying, 'IN_PROGRESS'::character varying, 'CONTACT_MANUFACTURER'::character varying, 'NON_REGISTERED'::character varying, 'UNDER_DISCUSSION'::character varying, 'RECOMMENDED'::character varying, 'WAITING'::character varying])::text[])))
);


--
-- Name: supplier; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE supplier (
    id uuid NOT NULL,
    created_by character varying(100),
    created_date timestamp(6) with time zone,
    modified_by character varying(100),
    modified_date timestamp(6) with time zone,
    code character varying(100) NOT NULL,
    name character varying(255) NOT NULL
);


--
-- Name: unit; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE unit (
    id uuid NOT NULL,
    created_by character varying(100),
    created_date timestamp(6) with time zone,
    modified_by character varying(100),
    modified_date timestamp(6) with time zone,
    code character varying(50) NOT NULL,
    is_default boolean NOT NULL,
    name character varying(200) NOT NULL,
    type character varying(255) NOT NULL,
    CONSTRAINT unit_type_check CHECK (((type)::text = ANY ((ARRAY['WEIGHT'::character varying, 'VOLUME'::character varying])::text[])))
);


--
-- Name: usage_and_storage_conditions; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE usage_and_storage_conditions (
    rawmaterial_id uuid NOT NULL,
    created_by character varying(100),
    created_date timestamp(6) with time zone,
    modified_by character varying(100),
    modified_date timestamp(6) with time zone,
    carbon_footprint numeric(12,4),
    density numeric(10,4),
    disposal_information text,
    formulation_guidance text,
    incompatibility text,
    shelf_life_months integer,
    solubility text,
    storage_conditions text,
    usage_percentage_max numeric(5,2),
    usage_percentage_min numeric(5,2),
    carbon_footprint_unit_id uuid
);


--
-- Name: alert_label alert_label_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY alert_label
    ADD CONSTRAINT alert_label_pkey PRIMARY KEY (id);


--
-- Name: allergen_composition allergen_composition_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY allergen_composition
    ADD CONSTRAINT allergen_composition_pkey PRIMARY KEY (id);


--
-- Name: alternative_supplier alternative_supplier_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY alternative_supplier
    ADD CONSTRAINT alternative_supplier_pkey PRIMARY KEY (id);


--
-- Name: carbon_footprint_unit carbon_footprint_unit_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY carbon_footprint_unit
    ADD CONSTRAINT carbon_footprint_unit_pkey PRIMARY KEY (id);


--
-- Name: cas_number cas_number_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY cas_number
    ADD CONSTRAINT cas_number_pkey PRIMARY KEY (value);


--
-- Name: chemical_category chemical_category_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY chemical_category
    ADD CONSTRAINT chemical_category_pkey PRIMARY KEY (id);


--
-- Name: code_generation_setting code_generation_setting_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY code_generation_setting
    ADD CONSTRAINT code_generation_setting_pkey PRIMARY KEY (id);


--
-- Name: country country_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY country
    ADD CONSTRAINT country_pkey PRIMARY KEY (code);


--
-- Name: document_core document_core_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY document_core
    ADD CONSTRAINT document_core_pkey PRIMARY KEY (id);


--
-- Name: document_type document_type_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY document_type
    ADD CONSTRAINT document_type_pkey PRIMARY KEY (id);


--
-- Name: einecs_number einecs_number_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY einecs_number
    ADD CONSTRAINT einecs_number_pkey PRIMARY KEY (value);


--
-- Name: alert_label idx_alert_label_name; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY alert_label
    ADD CONSTRAINT idx_alert_label_name UNIQUE (name);


--
-- Name: carbon_footprint_unit idx_carbon_footprint_unit_name; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY carbon_footprint_unit
    ADD CONSTRAINT idx_carbon_footprint_unit_name UNIQUE (name);


--
-- Name: chemical_category idx_chemical_category_name; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY chemical_category
    ADD CONSTRAINT idx_chemical_category_name UNIQUE (name);


--
-- Name: code_generation_setting idx_code_type; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY code_generation_setting
    ADD CONSTRAINT idx_code_type UNIQUE (code_type);


--
-- Name: origin_type idx_origin_type_name; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY origin_type
    ADD CONSTRAINT idx_origin_type_name UNIQUE (name);


--
-- Name: product_type idx_product_type_name; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY product_type
    ADD CONSTRAINT idx_product_type_name UNIQUE (name);


--
-- Name: rawmaterial_description idx_rawmaterial_description_rawmaterial_id; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY rawmaterial_description
    ADD CONSTRAINT idx_rawmaterial_description_rawmaterial_id PRIMARY KEY (rawmaterial_id);


--
-- Name: rawmaterial_property_definitions idx_rawmaterial_property_name; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY rawmaterial_property_definitions
    ADD CONSTRAINT idx_rawmaterial_property_name UNIQUE (name);


--
-- Name: reach_status idx_reach_status_code; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY reach_status
    ADD CONSTRAINT idx_reach_status_code UNIQUE (code);


--
-- Name: spm_status idx_spm_status_value; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY spm_status
    ADD CONSTRAINT idx_spm_status_value UNIQUE (status_value);


--
-- Name: substance_alias_type idx_substance_alias_type_name; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY substance_alias_type
    ADD CONSTRAINT idx_substance_alias_type_name UNIQUE (name);


--
-- Name: substance_allergen_group idx_substance_allergen_group_name; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY substance_allergen_group
    ADD CONSTRAINT idx_substance_allergen_group_name UNIQUE (name);


--
-- Name: substance_class idx_substance_class_name; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY substance_class
    ADD CONSTRAINT idx_substance_class_name UNIQUE (name);


--
-- Name: substance_family idx_substance_family_name; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY substance_family
    ADD CONSTRAINT idx_substance_family_name UNIQUE (name);


--
-- Name: substance_function_inventory idx_substance_function_inventory_name; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY substance_function_inventory
    ADD CONSTRAINT idx_substance_function_inventory_name UNIQUE (name);


--
-- Name: substance_function idx_substance_function_name; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY substance_function
    ADD CONSTRAINT idx_substance_function_name UNIQUE (name);


--
-- Name: unit idx_unit_code; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY unit
    ADD CONSTRAINT idx_unit_code UNIQUE (code);


--
-- Name: usage_and_storage_conditions idx_usage_storage_rawmaterial_id; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY usage_and_storage_conditions
    ADD CONSTRAINT idx_usage_storage_rawmaterial_id PRIMARY KEY (rawmaterial_id);


--
-- Name: impurity_cas_number impurity_cas_number_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY impurity_cas_number
    ADD CONSTRAINT impurity_cas_number_pkey PRIMARY KEY (id);


--
-- Name: impurity_composition impurity_composition_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY impurity_composition
    ADD CONSTRAINT impurity_composition_pkey PRIMARY KEY (id);


--
-- Name: impurity impurity_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY impurity
    ADD CONSTRAINT impurity_pkey PRIMARY KEY (id);


--
-- Name: impurity_restriction impurity_restriction_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY impurity_restriction
    ADD CONSTRAINT impurity_restriction_pkey PRIMARY KEY (id);


--
-- Name: inci inci_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY inci
    ADD CONSTRAINT inci_pkey PRIMARY KEY (id);


--
-- Name: ingredient_composition ingredient_composition_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY ingredient_composition
    ADD CONSTRAINT ingredient_composition_pkey PRIMARY KEY (id);


--
-- Name: internal_status internal_status_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY internal_status
    ADD CONSTRAINT internal_status_pkey PRIMARY KEY (id);


--
-- Name: language language_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY language
    ADD CONSTRAINT language_pkey PRIMARY KEY (code);


--
-- Name: main_origin main_origin_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY main_origin
    ADD CONSTRAINT main_origin_pkey PRIMARY KEY (id);


--
-- Name: origin_type origin_type_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY origin_type
    ADD CONSTRAINT origin_type_pkey PRIMARY KEY (id);


--
-- Name: product_type product_type_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY product_type
    ADD CONSTRAINT product_type_pkey PRIMARY KEY (id);


--
-- Name: raw_material_country_origin raw_material_country_origin_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY raw_material_country_origin
    ADD CONSTRAINT raw_material_country_origin_pkey PRIMARY KEY (id);


--
-- Name: raw_material_document raw_material_document_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY raw_material_document
    ADD CONSTRAINT raw_material_document_pkey PRIMARY KEY (id);


--
-- Name: raw_material_fto raw_material_fto_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY raw_material_fto
    ADD CONSTRAINT raw_material_fto_pkey PRIMARY KEY (id);


--
-- Name: raw_material_natural_index raw_material_natural_index_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY raw_material_natural_index
    ADD CONSTRAINT raw_material_natural_index_pkey PRIMARY KEY (id);


--
-- Name: raw_material_note raw_material_note_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY raw_material_note
    ADD CONSTRAINT raw_material_note_pkey PRIMARY KEY (id);


--
-- Name: raw_material_origin raw_material_origin_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY raw_material_origin
    ADD CONSTRAINT raw_material_origin_pkey PRIMARY KEY (id);


--
-- Name: raw_material_origin_type raw_material_origin_type_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY raw_material_origin_type
    ADD CONSTRAINT raw_material_origin_type_pkey PRIMARY KEY (id);


--
-- Name: raw_material_spm_status raw_material_spm_status_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY raw_material_spm_status
    ADD CONSTRAINT raw_material_spm_status_pkey PRIMARY KEY (id);


--
-- Name: raw_material_sustainability_component raw_material_sustainability_component_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY raw_material_sustainability_component
    ADD CONSTRAINT raw_material_sustainability_component_pkey PRIMARY KEY (id);


--
-- Name: raw_material_testing_status raw_material_testing_status_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY raw_material_testing_status
    ADD CONSTRAINT raw_material_testing_status_pkey PRIMARY KEY (id);


--
-- Name: raw_material_warning raw_material_warning_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY raw_material_warning
    ADD CONSTRAINT raw_material_warning_pkey PRIMARY KEY (id);


--
-- Name: rawmaterial_code_history rawmaterial_code_history_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY rawmaterial_code_history
    ADD CONSTRAINT rawmaterial_code_history_pkey PRIMARY KEY (id);


--
-- Name: rawmaterial_composition rawmaterial_composition_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY rawmaterial_composition
    ADD CONSTRAINT rawmaterial_composition_pkey PRIMARY KEY (id);


--
-- Name: rawmaterial_favorite rawmaterial_favorite_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY rawmaterial_favorite
    ADD CONSTRAINT rawmaterial_favorite_pkey PRIMARY KEY (id);


--
-- Name: rawmaterial_internal_status rawmaterial_internal_status_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY rawmaterial_internal_status
    ADD CONSTRAINT rawmaterial_internal_status_pkey PRIMARY KEY (id);


--
-- Name: rawmaterial_multisourcing rawmaterial_multisourcing_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY rawmaterial_multisourcing
    ADD CONSTRAINT rawmaterial_multisourcing_pkey PRIMARY KEY (id);


--
-- Name: rawmaterial rawmaterial_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY rawmaterial
    ADD CONSTRAINT rawmaterial_pkey PRIMARY KEY (id);


--
-- Name: rawmaterial_properties rawmaterial_properties_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY rawmaterial_properties
    ADD CONSTRAINT rawmaterial_properties_pkey PRIMARY KEY (rawmaterial_id, rawmaterial_property_definitions_id);


--
-- Name: rawmaterial_property_definitions rawmaterial_property_definitions_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY rawmaterial_property_definitions
    ADD CONSTRAINT rawmaterial_property_definitions_pkey PRIMARY KEY (id);


--
-- Name: rawmaterial_regulatory_notes rawmaterial_regulatory_notes_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY rawmaterial_regulatory_notes
    ADD CONSTRAINT rawmaterial_regulatory_notes_pkey PRIMARY KEY (id);


--
-- Name: rawmaterial_site rawmaterial_site_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY rawmaterial_site
    ADD CONSTRAINT rawmaterial_site_pkey PRIMARY KEY (id);


--
-- Name: rawmaterial_supplier rawmaterial_supplier_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY rawmaterial_supplier
    ADD CONSTRAINT rawmaterial_supplier_pkey PRIMARY KEY (id);


--
-- Name: rawmaterial_view_history rawmaterial_view_history_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY rawmaterial_view_history
    ADD CONSTRAINT rawmaterial_view_history_pkey PRIMARY KEY (id);


--
-- Name: reach_status reach_status_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY reach_status
    ADD CONSTRAINT reach_status_pkey PRIMARY KEY (id);


--
-- Name: regulatory_note regulatory_note_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY regulatory_note
    ADD CONSTRAINT regulatory_note_pkey PRIMARY KEY (id);


--
-- Name: restriction_list restriction_list_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY restriction_list
    ADD CONSTRAINT restriction_list_pkey PRIMARY KEY (id);


--
-- Name: site site_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY site
    ADD CONSTRAINT site_pkey PRIMARY KEY (id);


--
-- Name: spm_status spm_status_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY spm_status
    ADD CONSTRAINT spm_status_pkey PRIMARY KEY (id);


--
-- Name: substance_alias substance_alias_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY substance_alias
    ADD CONSTRAINT substance_alias_pkey PRIMARY KEY (id);


--
-- Name: substance_alias_type substance_alias_type_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY substance_alias_type
    ADD CONSTRAINT substance_alias_type_pkey PRIMARY KEY (id);


--
-- Name: substance_allergen_group_assignment substance_allergen_group_assignment_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY substance_allergen_group_assignment
    ADD CONSTRAINT substance_allergen_group_assignment_pkey PRIMARY KEY (substance_id);


--
-- Name: substance_allergen_group substance_allergen_group_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY substance_allergen_group
    ADD CONSTRAINT substance_allergen_group_pkey PRIMARY KEY (id);


--
-- Name: substance_application_and_use substance_application_and_use_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY substance_application_and_use
    ADD CONSTRAINT substance_application_and_use_pkey PRIMARY KEY (id);


--
-- Name: substance_class_assignment substance_class_assignment_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY substance_class_assignment
    ADD CONSTRAINT substance_class_assignment_pkey PRIMARY KEY (substance_id);


--
-- Name: substance_class substance_class_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY substance_class
    ADD CONSTRAINT substance_class_pkey PRIMARY KEY (id);


--
-- Name: substance_document substance_document_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY substance_document
    ADD CONSTRAINT substance_document_pkey PRIMARY KEY (id);


--
-- Name: substance_family_assignment substance_family_assignment_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY substance_family_assignment
    ADD CONSTRAINT substance_family_assignment_pkey PRIMARY KEY (id);


--
-- Name: substance_family substance_family_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY substance_family
    ADD CONSTRAINT substance_family_pkey PRIMARY KEY (id);


--
-- Name: substance_function_assignment substance_function_assignment_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY substance_function_assignment
    ADD CONSTRAINT substance_function_assignment_pkey PRIMARY KEY (substance_id);


--
-- Name: substance_function_inventory_assignment substance_function_inventory_assignment_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY substance_function_inventory_assignment
    ADD CONSTRAINT substance_function_inventory_assignment_pkey PRIMARY KEY (id);


--
-- Name: substance_function_inventory substance_function_inventory_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY substance_function_inventory
    ADD CONSTRAINT substance_function_inventory_pkey PRIMARY KEY (id);


--
-- Name: substance_function substance_function_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY substance_function
    ADD CONSTRAINT substance_function_pkey PRIMARY KEY (id);


--
-- Name: substance_identifier_cas substance_identifier_cas_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY substance_identifier_cas
    ADD CONSTRAINT substance_identifier_cas_pkey PRIMARY KEY (id);


--
-- Name: substance_identifier_einecs substance_identifier_einecs_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY substance_identifier_einecs
    ADD CONSTRAINT substance_identifier_einecs_pkey PRIMARY KEY (id);


--
-- Name: substance_identifier substance_identifier_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY substance_identifier
    ADD CONSTRAINT substance_identifier_pkey PRIMARY KEY (id);


--
-- Name: substance substance_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY substance
    ADD CONSTRAINT substance_pkey PRIMARY KEY (id);


--
-- Name: substance_restriction substance_restriction_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY substance_restriction
    ADD CONSTRAINT substance_restriction_pkey PRIMARY KEY (id);


--
-- Name: supplier supplier_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY supplier
    ADD CONSTRAINT supplier_pkey PRIMARY KEY (id);


--
-- Name: alternative_supplier uk_alternative_supplier_composite; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY alternative_supplier
    ADD CONSTRAINT uk_alternative_supplier_composite UNIQUE (rawmaterial_id, site_id, trade_name);


--
-- Name: code_generation_setting uk_code_type; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY code_generation_setting
    ADD CONSTRAINT uk_code_type UNIQUE (code_type);


--
-- Name: rawmaterial_favorite uk_favorite_user_raw_material; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY rawmaterial_favorite
    ADD CONSTRAINT uk_favorite_user_raw_material UNIQUE (user_id, raw_material_id);


--
-- Name: raw_material_fto uk_fto_raw_material; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY raw_material_fto
    ADD CONSTRAINT uk_fto_raw_material UNIQUE (raw_material_id);


--
-- Name: rawmaterial_multisourcing uk_multisourcing_raw_material_order; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY rawmaterial_multisourcing
    ADD CONSTRAINT uk_multisourcing_raw_material_order UNIQUE (raw_material_id, multisourcing_order);


--
-- Name: raw_material_note uk_note_raw_material; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY raw_material_note
    ADD CONSTRAINT uk_note_raw_material UNIQUE (raw_material_id);


--
-- Name: rawmaterial_internal_status uk_rawmaterial_internal_status_unique; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY rawmaterial_internal_status
    ADD CONSTRAINT uk_rawmaterial_internal_status_unique UNIQUE (rawmaterial_id);


--
-- Name: rawmaterial_site uk_rawmaterial_site_composite; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY rawmaterial_site
    ADD CONSTRAINT uk_rawmaterial_site_composite UNIQUE (rawmaterial_id, site_id);


--
-- Name: rawmaterial_supplier uk_rawmaterial_supplier_rawmaterial; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY rawmaterial_supplier
    ADD CONSTRAINT uk_rawmaterial_supplier_rawmaterial UNIQUE (rawmaterial_id);


--
-- Name: raw_material_spm_status uk_rm_spm_status_raw_material_id; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY raw_material_spm_status
    ADD CONSTRAINT uk_rm_spm_status_raw_material_id UNIQUE (raw_material_id);


--
-- Name: substance_document uk_substance_document_core; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY substance_document
    ADD CONSTRAINT uk_substance_document_core UNIQUE (substance_id, document_core_id);


--
-- Name: raw_material_warning uk_warning_raw_material_alert; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY raw_material_warning
    ADD CONSTRAINT uk_warning_raw_material_alert UNIQUE (raw_material_id, alert_label_id);


--
-- Name: document_type ukh2sgue44om58dw11wqwja5lec; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY document_type
    ADD CONSTRAINT ukh2sgue44om58dw11wqwja5lec UNIQUE (name);


--
-- Name: substance_application_and_use ukhxwgi8lfk85nrhbcyeeuxlvgd; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY substance_application_and_use
    ADD CONSTRAINT ukhxwgi8lfk85nrhbcyeeuxlvgd UNIQUE (name);


--
-- Name: rawmaterial_regulatory_notes ukijt8ne1wjy4eq451bs859b6iy; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY rawmaterial_regulatory_notes
    ADD CONSTRAINT ukijt8ne1wjy4eq451bs859b6iy UNIQUE (rawmaterial_id);


--
-- Name: raw_material_natural_index ukjx3bamwryg3p1c95ki3hutv4q; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY raw_material_natural_index
    ADD CONSTRAINT ukjx3bamwryg3p1c95ki3hutv4q UNIQUE (raw_material_id);


--
-- Name: site ukngr72utqwkb6bkfb0l6v03g3e; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY site
    ADD CONSTRAINT ukngr72utqwkb6bkfb0l6v03g3e UNIQUE (code);


--
-- Name: rawmaterial ukntdm8ctv28ldpqfsgtjua37ek; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY rawmaterial
    ADD CONSTRAINT ukntdm8ctv28ldpqfsgtjua37ek UNIQUE (commercial_name);


--
-- Name: internal_status ukqy0jvr7ub310mwqpnw06gmcmb; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY internal_status
    ADD CONSTRAINT ukqy0jvr7ub310mwqpnw06gmcmb UNIQUE (code);


--
-- Name: document_type uktfjs69urbpt4tj0qcpuy3j8cb; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY document_type
    ADD CONSTRAINT uktfjs69urbpt4tj0qcpuy3j8cb UNIQUE (code);


--
-- Name: supplier uku0lh6hby20ok7au7646wrewl; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY supplier
    ADD CONSTRAINT uku0lh6hby20ok7au7646wrewl UNIQUE (code);


--
-- Name: allergen_composition unique_allergen_entry; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY allergen_composition
    ADD CONSTRAINT unique_allergen_entry UNIQUE (composition_id, substance_id);


--
-- Name: substance_identifier_cas unique_cas_per_identifier; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY substance_identifier_cas
    ADD CONSTRAINT unique_cas_per_identifier UNIQUE (substance_identifier_id, cas_number_value);


--
-- Name: rawmaterial_composition unique_composition_version; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY rawmaterial_composition
    ADD CONSTRAINT unique_composition_version UNIQUE (rawmaterial_id, version_number);


--
-- Name: substance_identifier_einecs unique_einecs_per_identifier; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY substance_identifier_einecs
    ADD CONSTRAINT unique_einecs_per_identifier UNIQUE (substance_identifier_id, einecs_number_value);


--
-- Name: substance unique_eu_us_inci_id; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY substance
    ADD CONSTRAINT unique_eu_us_inci_id UNIQUE (eu_inci_id, us_inci_id);


--
-- Name: impurity_composition unique_impurity_entry; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY impurity_composition
    ADD CONSTRAINT unique_impurity_entry UNIQUE (composition_id, impurity_id);


--
-- Name: inci unique_inci_name; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY inci
    ADD CONSTRAINT unique_inci_name UNIQUE (name);


--
-- Name: ingredient_composition unique_ingredient_entry; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY ingredient_composition
    ADD CONSTRAINT unique_ingredient_entry UNIQUE (composition_id, substance_id);


--
-- Name: substance_alias unique_substance_alias_type; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY substance_alias
    ADD CONSTRAINT unique_substance_alias_type UNIQUE (substance_id, alias_type_id);


--
-- Name: substance_family_assignment unique_substance_family_assignment; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY substance_family_assignment
    ADD CONSTRAINT unique_substance_family_assignment UNIQUE (substance_id, family_id);


--
-- Name: substance_function_inventory_assignment unique_substance_function_inventory_assignment; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY substance_function_inventory_assignment
    ADD CONSTRAINT unique_substance_function_inventory_assignment UNIQUE (substance_id, function_inventory_id);


--
-- Name: unit unit_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY unit
    ADD CONSTRAINT unit_pkey PRIMARY KEY (id);


--
-- Name: impurity_cas_number uq_impurity_cas_number; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY impurity_cas_number
    ADD CONSTRAINT uq_impurity_cas_number UNIQUE (impurity_id, cas_number_value);


--
-- Name: impurity_restriction uq_impurity_restriction; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY impurity_restriction
    ADD CONSTRAINT uq_impurity_restriction UNIQUE (impurity_id, restriction_list_id);


--
-- Name: restriction_list uq_restriction_list_name; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY restriction_list
    ADD CONSTRAINT uq_restriction_list_name UNIQUE (name);


--
-- Name: idx_allergen_composition_id; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_allergen_composition_id ON allergen_composition USING btree (composition_id);


--
-- Name: idx_allergen_created_date; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_allergen_created_date ON allergen_composition USING btree (created_date);


--
-- Name: idx_allergen_substance_id; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_allergen_substance_id ON allergen_composition USING btree (substance_id);


--
-- Name: idx_alternative_supplier_composite; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_alternative_supplier_composite ON alternative_supplier USING btree (rawmaterial_id, site_id, trade_name);


--
-- Name: idx_alternative_supplier_rawmaterial; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_alternative_supplier_rawmaterial ON alternative_supplier USING btree (rawmaterial_id);


--
-- Name: idx_alternative_supplier_site; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_alternative_supplier_site ON alternative_supplier USING btree (site_id);


--
-- Name: idx_alternative_supplier_status; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_alternative_supplier_status ON alternative_supplier USING btree (status);


--
-- Name: idx_alternative_supplier_supplier; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_alternative_supplier_supplier ON alternative_supplier USING btree (supplier_id);


--
-- Name: idx_code_history_raw_material_site; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_code_history_raw_material_site ON rawmaterial_code_history USING btree (rawmaterial_id, site_id, created_date);


--
-- Name: idx_commercial_name; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_commercial_name ON rawmaterial USING btree (commercial_name);


--
-- Name: idx_composition_rawmaterial_id; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_composition_rawmaterial_id ON rawmaterial_composition USING btree (rawmaterial_id);


--
-- Name: idx_composition_status; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_composition_status ON rawmaterial_composition USING btree (status);


--
-- Name: idx_composition_version_date; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_composition_version_date ON rawmaterial_composition USING btree (rawmaterial_id, effective_date);


--
-- Name: idx_favorite_raw_material_id; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_favorite_raw_material_id ON rawmaterial_favorite USING btree (raw_material_id);


--
-- Name: idx_favorite_user_id; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_favorite_user_id ON rawmaterial_favorite USING btree (user_id);


--
-- Name: idx_history_raw_material_id; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_history_raw_material_id ON rawmaterial_view_history USING btree (raw_material_id);


--
-- Name: idx_history_user_viewed; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_history_user_viewed ON rawmaterial_view_history USING btree (user_id, viewed_at);


--
-- Name: idx_impurity_cas_number_cas; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_impurity_cas_number_cas ON impurity_cas_number USING btree (cas_number_value);


--
-- Name: idx_impurity_cas_number_impurity_id; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_impurity_cas_number_impurity_id ON impurity_cas_number USING btree (impurity_id);


--
-- Name: idx_impurity_composition_created_date; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_impurity_composition_created_date ON impurity_composition USING btree (created_date);


--
-- Name: idx_impurity_composition_id; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_impurity_composition_id ON impurity_composition USING btree (composition_id);


--
-- Name: idx_impurity_composition_impurity_id; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_impurity_composition_impurity_id ON impurity_composition USING btree (impurity_id);


--
-- Name: idx_impurity_name; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_impurity_name ON impurity USING btree (name);


--
-- Name: idx_impurity_restriction_impurity; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_impurity_restriction_impurity ON impurity_restriction USING btree (impurity_id);


--
-- Name: idx_impurity_restriction_list_id; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_impurity_restriction_list_id ON impurity_restriction USING btree (restriction_list_id);


--
-- Name: idx_inci_annex_reference; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_inci_annex_reference ON inci USING btree (annex_reference);


--
-- Name: idx_inci_comment; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_inci_comment ON inci USING btree (comment);


--
-- Name: idx_inci_eu_inventory_source; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_inci_eu_inventory_source ON inci USING btree (eu_inventory_source);


--
-- Name: idx_inci_us_inventory_source; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_inci_us_inventory_source ON inci USING btree (us_inventory_source);


--
-- Name: idx_inci_us_monograph; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_inci_us_monograph ON inci USING btree (us_monograph);


--
-- Name: idx_ingredient_composition_id; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_ingredient_composition_id ON ingredient_composition USING btree (composition_id);


--
-- Name: idx_ingredient_created_date; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_ingredient_created_date ON ingredient_composition USING btree (created_date);


--
-- Name: idx_ingredient_substance_id; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_ingredient_substance_id ON ingredient_composition USING btree (substance_id);


--
-- Name: idx_multisourcing_code; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_multisourcing_code ON rawmaterial_multisourcing USING btree (multisourcing_code);


--
-- Name: idx_multisourcing_raw_material_id; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_multisourcing_raw_material_id ON rawmaterial_multisourcing USING btree (raw_material_id);


--
--



--
--



--
--



--
--



--
--



--
--



--
--



--
--



--
--



--
--



--
--



--
-- Name: idx_rawmaterial_description_product_type_id; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_rawmaterial_description_product_type_id ON rawmaterial_description USING btree (product_type_id);


--
-- Name: idx_reach_status_display_order; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_reach_status_display_order ON reach_status USING btree (display_order);


--
-- Name: idx_regulatory_note_created_date; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_regulatory_note_created_date ON regulatory_note USING btree (created_date);


--
-- Name: idx_regulatory_note_substance_id; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_regulatory_note_substance_id ON regulatory_note USING btree (substance_id);


--
-- Name: idx_regulatory_notes_raw_material; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_regulatory_notes_raw_material ON rawmaterial_regulatory_notes USING btree (rawmaterial_id);


--
-- Name: idx_restriction_list_name; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_restriction_list_name ON restriction_list USING btree (name);


--
-- Name: idx_rm_country_origin_raw_material; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_rm_country_origin_raw_material ON raw_material_country_origin USING btree (raw_material_id);


--
-- Name: idx_rm_origin_raw_material; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_rm_origin_raw_material ON raw_material_origin USING btree (raw_material_id);


--
-- Name: idx_rm_origin_type_raw_material; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_rm_origin_type_raw_material ON raw_material_origin_type USING btree (raw_material_id);


--
-- Name: idx_rm_spm_status_raw_material; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_rm_spm_status_raw_material ON raw_material_spm_status USING btree (raw_material_id);


--
-- Name: idx_rm_sust_comp_raw_material; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_rm_sust_comp_raw_material ON raw_material_sustainability_component USING btree (raw_material_id);


--
-- Name: idx_rm_testing_status_raw_material; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_rm_testing_status_raw_material ON raw_material_testing_status USING btree (raw_material_id);


--
-- Name: idx_substance_alias_alias_type_id; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_substance_alias_alias_type_id ON substance_alias USING btree (alias_type_id);


--
-- Name: idx_substance_alias_inci_id; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_substance_alias_inci_id ON substance_alias USING btree (inci_id);


--
-- Name: idx_substance_alias_substance_id; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_substance_alias_substance_id ON substance_alias USING btree (substance_id);


--
-- Name: idx_substance_allergen_group_assignment_group_id; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_substance_allergen_group_assignment_group_id ON substance_allergen_group_assignment USING btree (group_id);


--
-- Name: idx_substance_class_assignment_class_id; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_substance_class_assignment_class_id ON substance_class_assignment USING btree (substance_class_id);


--
-- Name: idx_substance_family_assignment_family_id; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_substance_family_assignment_family_id ON substance_family_assignment USING btree (family_id);


--
-- Name: idx_substance_family_assignment_substance_id; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_substance_family_assignment_substance_id ON substance_family_assignment USING btree (substance_id);


--
-- Name: idx_substance_function_assignment_function_id; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_substance_function_assignment_function_id ON substance_function_assignment USING btree (substance_function_id);


--
-- Name: idx_substance_function_inventory_assignment_inventory_id; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_substance_function_inventory_assignment_inventory_id ON substance_function_inventory_assignment USING btree (function_inventory_id);


--
-- Name: idx_substance_function_inventory_assignment_substance_id; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_substance_function_inventory_assignment_substance_id ON substance_function_inventory_assignment USING btree (substance_id);


--
-- Name: idx_substance_identifier_cas_identifier_id; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_substance_identifier_cas_identifier_id ON substance_identifier_cas USING btree (substance_identifier_id);


--
-- Name: idx_substance_identifier_cas_number_value; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_substance_identifier_cas_number_value ON substance_identifier_cas USING btree (cas_number_value);


--
-- Name: idx_substance_identifier_einecs_identifier_id; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_substance_identifier_einecs_identifier_id ON substance_identifier_einecs USING btree (substance_identifier_id);


--
-- Name: idx_substance_identifier_einecs_number_value; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_substance_identifier_einecs_number_value ON substance_identifier_einecs USING btree (einecs_number_value);


--
-- Name: idx_substance_identifier_substance_id; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_substance_identifier_substance_id ON substance_identifier USING btree (substance_id);


--
-- Name: idx_unit_type; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_unit_type ON unit USING btree (type);


--
-- Name: idx_usage_storage_carbon_unit_id; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_usage_storage_carbon_unit_id ON usage_and_storage_conditions USING btree (carbon_footprint_unit_id);


--
-- Name: idx_warning_alert_label; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_warning_alert_label ON raw_material_warning USING btree (alert_label_id);


--
-- Name: idx_warning_raw_material; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_warning_raw_material ON raw_material_warning USING btree (raw_material_id);


--
-- Name: substance_document fk1cqy9e3sw80k6cj1n7end4i8j; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY substance_document
    ADD CONSTRAINT fk1cqy9e3sw80k6cj1n7end4i8j FOREIGN KEY (document_core_id) REFERENCES document_core(id);


--
-- Name: rawmaterial_properties fk1wolkd26ob8y7l9ii4jee5sbn; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY rawmaterial_properties
    ADD CONSTRAINT fk1wolkd26ob8y7l9ii4jee5sbn FOREIGN KEY (rawmaterial_property_definitions_id) REFERENCES rawmaterial_property_definitions(id);


--
-- Name: raw_material_document fk21vrutusvhdhh8f2q0duxhgch; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY raw_material_document
    ADD CONSTRAINT fk21vrutusvhdhh8f2q0duxhgch FOREIGN KEY (document_core_id) REFERENCES document_core(id);


--
-- Name: impurity_composition fk344cxca12rk5097j30e3egjf5; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY impurity_composition
    ADD CONSTRAINT fk344cxca12rk5097j30e3egjf5 FOREIGN KEY (impurity_id) REFERENCES impurity(id);


--
-- Name: ingredient_composition fk36fp1e00tjsoay75pvjy6bfq6; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY ingredient_composition
    ADD CONSTRAINT fk36fp1e00tjsoay75pvjy6bfq6 FOREIGN KEY (selected_cas_number) REFERENCES cas_number(value);


--
-- Name: substance_allergen_group_assignment fk3ndkxdro4lbi5dg2i8cnewe5m; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY substance_allergen_group_assignment
    ADD CONSTRAINT fk3ndkxdro4lbi5dg2i8cnewe5m FOREIGN KEY (group_id) REFERENCES substance_allergen_group(id);


--
-- Name: substance_alias fk3qnyjcwyahdxs124dep1iw1e5; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY substance_alias
    ADD CONSTRAINT fk3qnyjcwyahdxs124dep1iw1e5 FOREIGN KEY (inci_id) REFERENCES inci(id);


--
-- Name: substance_function_assignment fk53o1b41yt56raxi0y8cqeigbd; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY substance_function_assignment
    ADD CONSTRAINT fk53o1b41yt56raxi0y8cqeigbd FOREIGN KEY (substance_id) REFERENCES substance(id);


--
-- Name: raw_material_origin fk64t3n1wjvkxhctt2c1mcebgwx; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY raw_material_origin
    ADD CONSTRAINT fk64t3n1wjvkxhctt2c1mcebgwx FOREIGN KEY (main_origin_id) REFERENCES main_origin(id);


--
-- Name: raw_material_country_origin fk768did6f6mgylkaorlfdt8smv; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY raw_material_country_origin
    ADD CONSTRAINT fk768did6f6mgylkaorlfdt8smv FOREIGN KEY (raw_material_id) REFERENCES rawmaterial(id);


--
-- Name: regulatory_note fk7cc0cxp9gk841twjg3ddp5hwx; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY regulatory_note
    ADD CONSTRAINT fk7cc0cxp9gk841twjg3ddp5hwx FOREIGN KEY (substance_id) REFERENCES substance(id);


--
-- Name: rawmaterial_properties fk820x3f62dbeohgm2bdx9rukgu; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY rawmaterial_properties
    ADD CONSTRAINT fk820x3f62dbeohgm2bdx9rukgu FOREIGN KEY (rawmaterial_id) REFERENCES rawmaterial(id);


--
-- Name: raw_material_spm_status fk8is7u9lhahorg8bwjqvirdd1s; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY raw_material_spm_status
    ADD CONSTRAINT fk8is7u9lhahorg8bwjqvirdd1s FOREIGN KEY (spm_status_id) REFERENCES spm_status(id);


--
-- Name: rawmaterial_view_history fk8n6y92lvk62a9voysobj2rpk9; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY rawmaterial_view_history
    ADD CONSTRAINT fk8n6y92lvk62a9voysobj2rpk9 FOREIGN KEY (raw_material_id) REFERENCES rawmaterial(id);


--
-- Name: substance_function_assignment fk93ghb49v5r09nfpyfscdxd62l; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY substance_function_assignment
    ADD CONSTRAINT fk93ghb49v5r09nfpyfscdxd62l FOREIGN KEY (substance_function_id) REFERENCES substance_function(id);


--
-- Name: document_core fk947sb4brd3hhun7wedi6tre8i; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY document_core
    ADD CONSTRAINT fk947sb4brd3hhun7wedi6tre8i FOREIGN KEY (parent_document_id) REFERENCES document_core(id);


--
-- Name: usage_and_storage_conditions fk96ihr4po4cg6ksaq733f4ql2s; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY usage_and_storage_conditions
    ADD CONSTRAINT fk96ihr4po4cg6ksaq733f4ql2s FOREIGN KEY (carbon_footprint_unit_id) REFERENCES carbon_footprint_unit(id);


--
-- Name: alternative_supplier fk_alternative_supplier_distributor; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY alternative_supplier
    ADD CONSTRAINT fk_alternative_supplier_distributor FOREIGN KEY (distributor_id) REFERENCES supplier(id);


--
-- Name: alternative_supplier fk_alternative_supplier_manufacturer; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY alternative_supplier
    ADD CONSTRAINT fk_alternative_supplier_manufacturer FOREIGN KEY (manufacturer_id) REFERENCES supplier(id);


--
-- Name: alternative_supplier fk_alternative_supplier_rawmaterial; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY alternative_supplier
    ADD CONSTRAINT fk_alternative_supplier_rawmaterial FOREIGN KEY (rawmaterial_id) REFERENCES rawmaterial(id);


--
-- Name: alternative_supplier fk_alternative_supplier_reach_status; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY alternative_supplier
    ADD CONSTRAINT fk_alternative_supplier_reach_status FOREIGN KEY (reach_status_id) REFERENCES reach_status(id);


--
-- Name: alternative_supplier fk_alternative_supplier_site; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY alternative_supplier
    ADD CONSTRAINT fk_alternative_supplier_site FOREIGN KEY (site_id) REFERENCES site(id);


--
-- Name: alternative_supplier fk_alternative_supplier_supplier; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY alternative_supplier
    ADD CONSTRAINT fk_alternative_supplier_supplier FOREIGN KEY (supplier_id) REFERENCES supplier(id);


--
-- Name: alternative_supplier fk_alternative_supplier_unit; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY alternative_supplier
    ADD CONSTRAINT fk_alternative_supplier_unit FOREIGN KEY (unit_id) REFERENCES unit(id);


--
-- Name: impurity_cas_number fk_impurity_cas_number_cas; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY impurity_cas_number
    ADD CONSTRAINT fk_impurity_cas_number_cas FOREIGN KEY (cas_number_value) REFERENCES cas_number(value);


--
-- Name: impurity_cas_number fk_impurity_cas_number_impurity; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY impurity_cas_number
    ADD CONSTRAINT fk_impurity_cas_number_impurity FOREIGN KEY (impurity_id) REFERENCES impurity(id);


--
-- Name: rawmaterial_internal_status fk_rawmaterial_internal_status_internal_status; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY rawmaterial_internal_status
    ADD CONSTRAINT fk_rawmaterial_internal_status_internal_status FOREIGN KEY (internal_status_id) REFERENCES internal_status(id);


--
-- Name: rawmaterial_internal_status fk_rawmaterial_internal_status_rawmaterial; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY rawmaterial_internal_status
    ADD CONSTRAINT fk_rawmaterial_internal_status_rawmaterial FOREIGN KEY (rawmaterial_id) REFERENCES rawmaterial(id);


--
-- Name: rawmaterial_site fk_rawmaterial_site_rawmaterial; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY rawmaterial_site
    ADD CONSTRAINT fk_rawmaterial_site_rawmaterial FOREIGN KEY (rawmaterial_id) REFERENCES rawmaterial(id);


--
-- Name: rawmaterial_site fk_rawmaterial_site_site; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY rawmaterial_site
    ADD CONSTRAINT fk_rawmaterial_site_site FOREIGN KEY (site_id) REFERENCES site(id);


--
-- Name: rawmaterial_site fk_rawmaterial_site_unit; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY rawmaterial_site
    ADD CONSTRAINT fk_rawmaterial_site_unit FOREIGN KEY (unit_id) REFERENCES unit(id);


--
-- Name: rawmaterial_supplier fk_rawmaterial_supplier_rawmaterial; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY rawmaterial_supplier
    ADD CONSTRAINT fk_rawmaterial_supplier_rawmaterial FOREIGN KEY (rawmaterial_id) REFERENCES rawmaterial(id);


--
-- Name: rawmaterial_supplier fk_rawmaterial_supplier_supplier; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY rawmaterial_supplier
    ADD CONSTRAINT fk_rawmaterial_supplier_supplier FOREIGN KEY (supplier_id) REFERENCES supplier(id);


--
-- Name: rawmaterial_regulatory_notes fkalgup1q2ktoeit3ytlvtuo20t; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY rawmaterial_regulatory_notes
    ADD CONSTRAINT fkalgup1q2ktoeit3ytlvtuo20t FOREIGN KEY (rawmaterial_id) REFERENCES rawmaterial(id);


--
-- Name: allergen_composition fkb6ind8wvhi5rn81dnqks865b6; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY allergen_composition
    ADD CONSTRAINT fkb6ind8wvhi5rn81dnqks865b6 FOREIGN KEY (selected_cas_number) REFERENCES cas_number(value);


--
-- Name: substance_family_assignment fkbj32w8sotcamulngh68aswpqg; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY substance_family_assignment
    ADD CONSTRAINT fkbj32w8sotcamulngh68aswpqg FOREIGN KEY (substance_id) REFERENCES substance(id);


--
-- Name: raw_material_document fkbkxoqtwekuwdteqi8jvtfug9u; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY raw_material_document
    ADD CONSTRAINT fkbkxoqtwekuwdteqi8jvtfug9u FOREIGN KEY (document_type_id) REFERENCES document_type(id);


--
-- Name: raw_material_warning fkc0ptk6d8ni1snj9hjhy4jt5ty; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY raw_material_warning
    ADD CONSTRAINT fkc0ptk6d8ni1snj9hjhy4jt5ty FOREIGN KEY (raw_material_id) REFERENCES rawmaterial(id);


--
-- Name: restriction_applications fkc2nl6tg0wdukorh1bau55skkq; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY restriction_applications
    ADD CONSTRAINT fkc2nl6tg0wdukorh1bau55skkq FOREIGN KEY (restriction_id) REFERENCES substance_restriction(id);


--
-- Name: raw_material_sustainability_component fkcdqgfpbvsqyklfyokqogpdg6i; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY raw_material_sustainability_component
    ADD CONSTRAINT fkcdqgfpbvsqyklfyokqogpdg6i FOREIGN KEY (raw_material_id) REFERENCES rawmaterial(id);


--
-- Name: substance_class_assignment fkckpkup3fr15dvtrj13ky639nt; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY substance_class_assignment
    ADD CONSTRAINT fkckpkup3fr15dvtrj13ky639nt FOREIGN KEY (substance_class_id) REFERENCES substance_class(id);


--
-- Name: impurity_restriction fkdg4pb6wcc4uixre38pdsan30; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY impurity_restriction
    ADD CONSTRAINT fkdg4pb6wcc4uixre38pdsan30 FOREIGN KEY (restriction_list_id) REFERENCES restriction_list(id);


--
-- Name: ingredient_composition fkdhn4fc36gax9xp2gk2iahn2c3; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY ingredient_composition
    ADD CONSTRAINT fkdhn4fc36gax9xp2gk2iahn2c3 FOREIGN KEY (composition_id) REFERENCES rawmaterial_composition(id);


--
-- Name: raw_material_natural_index fkdnybrgdh6kkgsah5vvau7luwe; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY raw_material_natural_index
    ADD CONSTRAINT fkdnybrgdh6kkgsah5vvau7luwe FOREIGN KEY (raw_material_id) REFERENCES rawmaterial(id);


--
-- Name: impurity_composition fkemeguro55mrvvn9i3u1lveryc; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY impurity_composition
    ADD CONSTRAINT fkemeguro55mrvvn9i3u1lveryc FOREIGN KEY (composition_id) REFERENCES rawmaterial_composition(id);


--
-- Name: impurity_restriction_applications fkew4iogm6houpjdotj4wrs3ekk; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY impurity_restriction_applications
    ADD CONSTRAINT fkew4iogm6houpjdotj4wrs3ekk FOREIGN KEY (application_id) REFERENCES substance_application_and_use(id);


--
-- Name: rawmaterial fkexnxus9wsqf6w3n1qw08d77qy; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY rawmaterial
    ADD CONSTRAINT fkexnxus9wsqf6w3n1qw08d77qy FOREIGN KEY (chemical_category_id) REFERENCES chemical_category(id);


--
-- Name: substance_family_assignment fkf4eqkgu48dh18y0jgagkjgb5l; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY substance_family_assignment
    ADD CONSTRAINT fkf4eqkgu48dh18y0jgagkjgb5l FOREIGN KEY (family_id) REFERENCES substance_family(id);


--
-- Name: rawmaterial_description fkf9vijm45t2di82x2tgq8esrw1; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY rawmaterial_description
    ADD CONSTRAINT fkf9vijm45t2di82x2tgq8esrw1 FOREIGN KEY (product_type_id) REFERENCES product_type(id);


--
-- Name: ingredient_composition fkfdx6nyi5qq9fke22k8u482u2l; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY ingredient_composition
    ADD CONSTRAINT fkfdx6nyi5qq9fke22k8u482u2l FOREIGN KEY (origins) REFERENCES main_origin(id);


--
-- Name: raw_material_spm_status fkftq8e5dudb7l9etdn7jp9f5mf; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY raw_material_spm_status
    ADD CONSTRAINT fkftq8e5dudb7l9etdn7jp9f5mf FOREIGN KEY (raw_material_id) REFERENCES rawmaterial(id);


--
-- Name: raw_material_testing_status fkgh3wnjkttulkhi0qtghlo6lmt; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY raw_material_testing_status
    ADD CONSTRAINT fkgh3wnjkttulkhi0qtghlo6lmt FOREIGN KEY (raw_material_id) REFERENCES rawmaterial(id);


--
-- Name: raw_material_country_origin fkgmdntwjxjy8yr5fqo53gks09y; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY raw_material_country_origin
    ADD CONSTRAINT fkgmdntwjxjy8yr5fqo53gks09y FOREIGN KEY (country_code) REFERENCES country(code);


--
-- Name: impurity_restriction_applications fkgp1u9dto9rvxgkjrnxsyo4x3k; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY impurity_restriction_applications
    ADD CONSTRAINT fkgp1u9dto9rvxgkjrnxsyo4x3k FOREIGN KEY (restriction_id) REFERENCES impurity_restriction(id);


--
-- Name: raw_material_sustainability_component fkhcdb9a1chxyj03jtj4tkyprhb; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY raw_material_sustainability_component
    ADD CONSTRAINT fkhcdb9a1chxyj03jtj4tkyprhb FOREIGN KEY (geographic_origin_code) REFERENCES country(code);


--
-- Name: raw_material_document fkhjebdl82e89af50eynr1xbyar; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY raw_material_document
    ADD CONSTRAINT fkhjebdl82e89af50eynr1xbyar FOREIGN KEY (language_code) REFERENCES language(code);


--
-- Name: raw_material_origin fkhnx1qa1d5wg07da9fl70rfova; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY raw_material_origin
    ADD CONSTRAINT fkhnx1qa1d5wg07da9fl70rfova FOREIGN KEY (raw_material_id) REFERENCES rawmaterial(id);


--
-- Name: substance_identifier_einecs fki38mf3qs7u2g4ta1tv4rk0ul7; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY substance_identifier_einecs
    ADD CONSTRAINT fki38mf3qs7u2g4ta1tv4rk0ul7 FOREIGN KEY (substance_identifier_id) REFERENCES substance_identifier(id);


--
-- Name: raw_material_note fkiji2uhds1eyt0wp9cfjlf4ayr; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY raw_material_note
    ADD CONSTRAINT fkiji2uhds1eyt0wp9cfjlf4ayr FOREIGN KEY (raw_material_id) REFERENCES rawmaterial(id);


--
-- Name: raw_material_origin_type fkj0f2dysao7scjdbsm2p5pgs6p; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY raw_material_origin_type
    ADD CONSTRAINT fkj0f2dysao7scjdbsm2p5pgs6p FOREIGN KEY (raw_material_id) REFERENCES rawmaterial(id);


--
-- Name: allergen_composition fkj0rb5tpryi5snieuv39ibnm1s; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY allergen_composition
    ADD CONSTRAINT fkj0rb5tpryi5snieuv39ibnm1s FOREIGN KEY (substance_id) REFERENCES substance(id);


--
-- Name: substance_alias fkj1gcsd93el7oj0n6k4e6wxcy; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY substance_alias
    ADD CONSTRAINT fkj1gcsd93el7oj0n6k4e6wxcy FOREIGN KEY (alias_type_id) REFERENCES substance_alias_type(id);


--
-- Name: substance_identifier_cas fkjbedq7si1plqc5pwtdvm5cde9; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY substance_identifier_cas
    ADD CONSTRAINT fkjbedq7si1plqc5pwtdvm5cde9 FOREIGN KEY (cas_number_value) REFERENCES cas_number(value);


--
-- Name: restriction_applications fkjh2mkqm96fuwpin7ry0741hcu; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY restriction_applications
    ADD CONSTRAINT fkjh2mkqm96fuwpin7ry0741hcu FOREIGN KEY (application_id) REFERENCES substance_application_and_use(id);


--
-- Name: substance_function_inventory_assignment fkk5xcv6mlre6yym9fomad9ars7; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY substance_function_inventory_assignment
    ADD CONSTRAINT fkk5xcv6mlre6yym9fomad9ars7 FOREIGN KEY (function_inventory_id) REFERENCES substance_function_inventory(id);


--
-- Name: substance_identifier_cas fkkf9sb54aw9ju1texx5wvx5sr7; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY substance_identifier_cas
    ADD CONSTRAINT fkkf9sb54aw9ju1texx5wvx5sr7 FOREIGN KEY (substance_identifier_id) REFERENCES substance_identifier(id);


--
-- Name: substance_restriction fkkr1od3a70n1t0pajljmsq54xk; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY substance_restriction
    ADD CONSTRAINT fkkr1od3a70n1t0pajljmsq54xk FOREIGN KEY (country_code) REFERENCES country(code);


--
-- Name: substance_identifier_einecs fkl9anubmwpag3m9n7cqgkkqll2; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY substance_identifier_einecs
    ADD CONSTRAINT fkl9anubmwpag3m9n7cqgkkqll2 FOREIGN KEY (einecs_number_value) REFERENCES einecs_number(value);


--
-- Name: substance_identifier fklwfrgay1aquqrtn6hkje45b16; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY substance_identifier
    ADD CONSTRAINT fklwfrgay1aquqrtn6hkje45b16 FOREIGN KEY (substance_id) REFERENCES substance(id);


--
-- Name: raw_material_warning fkmc7u5nooov802sw87sk9spkev; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY raw_material_warning
    ADD CONSTRAINT fkmc7u5nooov802sw87sk9spkev FOREIGN KEY (alert_label_id) REFERENCES alert_label(id);


--
-- Name: rawmaterial_multisourcing fkmg0lkf1uvlpmdvy4xma2ha0jt; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY rawmaterial_multisourcing
    ADD CONSTRAINT fkmg0lkf1uvlpmdvy4xma2ha0jt FOREIGN KEY (raw_material_id) REFERENCES rawmaterial(id);


--
-- Name: substance_alias fkmooae6v09xyvosr1pk16owkk; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY substance_alias
    ADD CONSTRAINT fkmooae6v09xyvosr1pk16owkk FOREIGN KEY (substance_id) REFERENCES substance(id);


--
-- Name: raw_material_origin_type fkmqtvfqo1ksd2a50b75nwljvnt; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY raw_material_origin_type
    ADD CONSTRAINT fkmqtvfqo1ksd2a50b75nwljvnt FOREIGN KEY (origin_type_id) REFERENCES origin_type(id);


--
-- Name: substance_allergen_group_assignment fkmsqhfuy0lljjr5st7nk5rfgf8; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY substance_allergen_group_assignment
    ADD CONSTRAINT fkmsqhfuy0lljjr5st7nk5rfgf8 FOREIGN KEY (substance_id) REFERENCES substance(id);


--
-- Name: allergen_composition fkn53pp3wejslum2xmlrwdo2xd5; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY allergen_composition
    ADD CONSTRAINT fkn53pp3wejslum2xmlrwdo2xd5 FOREIGN KEY (composition_id) REFERENCES rawmaterial_composition(id);


--
-- Name: ingredient_composition fko2co3g8h5n9epwsonnfv3sd6t; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY ingredient_composition
    ADD CONSTRAINT fko2co3g8h5n9epwsonnfv3sd6t FOREIGN KEY (substance_id) REFERENCES substance(id);


--
-- Name: substance_restriction fko5qq7hl7kb2e65crda4sbblu4; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY substance_restriction
    ADD CONSTRAINT fko5qq7hl7kb2e65crda4sbblu4 FOREIGN KEY (substance_id) REFERENCES substance(id);


--
-- Name: substance fkpvjducntw7d0t4smrl2p85nwa; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY substance
    ADD CONSTRAINT fkpvjducntw7d0t4smrl2p85nwa FOREIGN KEY (us_inci_id) REFERENCES inci(id);


--
-- Name: allergen_composition fkq3tcqae7yt1u61v51j8yjjrjl; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY allergen_composition
    ADD CONSTRAINT fkq3tcqae7yt1u61v51j8yjjrjl FOREIGN KEY (origins) REFERENCES main_origin(id);


--
-- Name: substance_class_assignment fkq6yfq7w5rlnp9sdb5d22es5fu; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY substance_class_assignment
    ADD CONSTRAINT fkq6yfq7w5rlnp9sdb5d22es5fu FOREIGN KEY (substance_id) REFERENCES substance(id);


--
-- Name: rawmaterial_favorite fkqynje1xnqf7ft83ue071hkav3; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY rawmaterial_favorite
    ADD CONSTRAINT fkqynje1xnqf7ft83ue071hkav3 FOREIGN KEY (raw_material_id) REFERENCES rawmaterial(id);


--
-- Name: impurity_restriction fkrdbno29pd33rm63u7qqk4mytg; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY impurity_restriction
    ADD CONSTRAINT fkrdbno29pd33rm63u7qqk4mytg FOREIGN KEY (impurity_id) REFERENCES impurity(id);


--
-- Name: substance fkrkkm9ska48o2olkg8b3hu0pd7; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY substance
    ADD CONSTRAINT fkrkkm9ska48o2olkg8b3hu0pd7 FOREIGN KEY (eu_inci_id) REFERENCES inci(id);


--
-- Name: raw_material_fto fkrsvnuybctag0446qt7ptro6d9; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY raw_material_fto
    ADD CONSTRAINT fkrsvnuybctag0446qt7ptro6d9 FOREIGN KEY (raw_material_id) REFERENCES rawmaterial(id);


--
-- Name: substance_function_inventory_assignment fktqlg8ljawjq9vjc9oqlnexiaw; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY substance_function_inventory_assignment
    ADD CONSTRAINT fktqlg8ljawjq9vjc9oqlnexiaw FOREIGN KEY (substance_id) REFERENCES substance(id);


--
-- Name: rawmaterial_composition fktrcmbib4tfqolgoyoui6q9kmu; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY rawmaterial_composition
    ADD CONSTRAINT fktrcmbib4tfqolgoyoui6q9kmu FOREIGN KEY (rawmaterial_id) REFERENCES rawmaterial(id);


--
--


