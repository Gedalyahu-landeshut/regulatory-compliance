import { EntityConfig, EntityGroup } from "../types"

export const ENTITY_CONFIGS: EntityConfig[] = [
  // ============================================================
  // SUBSTANCE GROUP (7 entities)
  // ============================================================

  {
    slug: "substance-family",
    apiPath: "/v1/reference-data/substance/family",
    label: "Substance Family",
    pluralLabel: "Substance Families",
    group: "substance",
    description: "Cosmetic ingredient families (Humectants, Preservatives, etc.)",
    idField: "id",
    nameField: "name",
    fields: [
      {
        key: "name",
        label: "Family Name",
        type: "text",
        required: true,
        placeholder: "e.g., Humectants",
      },
      {
        key: "active",
        label: "Active",
        type: "boolean",
      },
    ],
    extraColumns: [{ key: "active", label: "Active", width: 80 }],
  },

  {
    slug: "substance-class",
    apiPath: "/v1/reference-data/substance/class",
    label: "Substance Class",
    pluralLabel: "Substance Classes",
    group: "substance",
    description: "Chemical classification (Polymer, Preservative, etc.)",
    idField: "id",
    nameField: "name",
    fields: [
      {
        key: "name",
        label: "Class Name",
        type: "text",
        required: true,
        placeholder: "e.g., Polymer",
      },
      {
        key: "active",
        label: "Active",
        type: "boolean",
      },
    ],
    extraColumns: [{ key: "active", label: "Active", width: 80 }],
  },

  {
    slug: "substance-function",
    apiPath: "/v1/reference-data/substance/function",
    label: "Substance Function",
    pluralLabel: "Substance Functions",
    group: "substance",
    description: "Primary functions in cosmetic products",
    idField: "id",
    nameField: "name",
    fields: [
      {
        key: "name",
        label: "Function Name",
        type: "text",
        required: true,
        placeholder: "e.g., Moisturizer",
      },
      {
        key: "type",
        label: "Type",
        type: "text",
      },
      {
        key: "active",
        label: "Active",
        type: "boolean",
      },
    ],
    extraColumns: [
      { key: "type", label: "Type", width: 120 },
      { key: "active", label: "Active", width: 80 },
    ],
  },

  {
    slug: "substance-function-inventory",
    apiPath: "/v1/reference-data/substance/function-inventory",
    label: "Function Inventory",
    pluralLabel: "Function Inventories",
    group: "substance",
    description: "Function inventory classification system",
    idField: "id",
    nameField: "name",
    fields: [
      {
        key: "name",
        label: "Inventory Name",
        type: "text",
        required: true,
      },
      {
        key: "active",
        label: "Active",
        type: "boolean",
      },
    ],
    extraColumns: [{ key: "active", label: "Active", width: 80 }],
  },

  {
    slug: "substance-allergen-group",
    apiPath: "/v1/reference-data/substance/allergen-group",
    label: "Allergen Group",
    pluralLabel: "Allergen Groups",
    group: "substance",
    description: "Allergen classification groups",
    idField: "id",
    nameField: "name",
    fields: [
      {
        key: "name",
        label: "Group Name",
        type: "text",
        required: true,
      },
      {
        key: "active",
        label: "Active",
        type: "boolean",
      },
    ],
    extraColumns: [{ key: "active", label: "Active", width: 80 }],
  },

  {
    slug: "substance-alias-type",
    apiPath: "/v1/reference-data/substance/alias-type",
    label: "Alias Type",
    pluralLabel: "Alias Types",
    group: "substance",
    description: "Types of substance name aliases",
    idField: "id",
    nameField: "name",
    fields: [
      {
        key: "name",
        label: "Type Name",
        type: "text",
        required: true,
      },
      {
        key: "description",
        label: "Description",
        type: "textarea",
      },
      {
        key: "active",
        label: "Active",
        type: "boolean",
      },
    ],
    extraColumns: [{ key: "active", label: "Active", width: 80 }],
  },

  {
    slug: "substance-applications-uses",
    apiPath: "/v1/reference-data/substances/applications-and-uses",
    label: "Application Use",
    pluralLabel: "Application Uses",
    group: "substance",
    description: "Cosmetic application categories",
    idField: "id",
    nameField: "name",
    fields: [
      {
        key: "name",
        label: "Use Name",
        type: "text",
        required: true,
      },
      {
        key: "category",
        label: "Category",
        type: "select",
        required: true,
        options: [
          { value: "PRODUCT_FORM", label: "Product Form" },
          { value: "TARGET_AREA", label: "Target Area" },
          { value: "AGE_GROUP", label: "Age Group" },
          { value: "OTHER", label: "Other" },
        ],
      },
      {
        key: "description",
        label: "Description",
        type: "textarea",
      },
      {
        key: "active",
        label: "Active",
        type: "boolean",
      },
    ],
    extraColumns: [
      { key: "category", label: "Category", width: 130 },
      { key: "active", label: "Active", width: 80 },
    ],
  },

  // ============================================================
  // RAW-MATERIAL GROUP (13 entities)
  // ============================================================

  {
    slug: "sites",
    apiPath: "/v1/reference-data/shared/sites",
    label: "Site",
    pluralLabel: "Sites",
    group: "shared",
    description: "Production sites for raw materials",
    idField: "id",
    nameField: "name",
    fields: [
      {
        key: "code",
        label: "Site Code",
        type: "text",
        required: true,
      },
      {
        key: "name",
        label: "Site Name",
        type: "text",
        required: true,
      },
      {
        key: "active",
        label: "Active",
        type: "boolean",
      },
    ],
    extraColumns: [
      { key: "code", label: "Code", width: 100 },
      { key: "active", label: "Active", width: 80 },
    ],
  },

  {
    slug: "rm-internal-statuses",
    apiPath: "/v1/reference-data/raw-materials/internal-statuses",
    label: "Internal Status",
    pluralLabel: "Internal Statuses",
    group: "raw-material",
    description: "Raw material approval status with color coding",
    idField: "id",
    nameField: "code",
    fields: [
      {
        key: "code",
        label: "Status Code",
        type: "text",
        required: true,
      },
      {
        key: "color",
        label: "Color",
        type: "color",
      },
      {
        key: "active",
        label: "Active",
        type: "boolean",
      },
      // MP-706. Edit-only: the create endpoint ignores both, so a new status
      // always starts with both off. Saving "Default for new raw materials"
      // clears it on the status that had it; the server refuses it on an
      // inactive status, and refuses to deactivate the current default.
      {
        key: "usableInFormula",
        label: "Usable in formulas",
        type: "boolean",
        editOnly: true,
      },
      {
        key: "defaultForNewRawMaterial",
        label: "Default for new raw materials",
        type: "boolean",
        editOnly: true,
      },
    ],
    extraColumns: [
      { key: "color", label: "Color", width: 100 },
      { key: "active", label: "Active", width: 80 },
      { key: "usableInFormula", label: "Usable in formulas", width: 140 },
      { key: "defaultForNewRawMaterial", label: "Default for new raw materials", width: 200 },
    ],
  },

  {
    slug: "rm-product-types",
    apiPath: "/v1/reference-data/raw-materials/product-types",
    label: "Product Type",
    pluralLabel: "Product Types",
    group: "raw-material",
    description: "Types of raw material products",
    idField: "id",
    nameField: "name",
    fields: [
      {
        key: "name",
        label: "Type Name",
        type: "text",
        required: true,
      },
      {
        key: "active",
        label: "Active",
        type: "boolean",
      },
    ],
    extraColumns: [{ key: "active", label: "Active", width: 80 }],
  },

  {
    slug: "rm-document-types",
    apiPath: "/v1/reference-data/raw-materials/document-types",
    label: "Document Type",
    pluralLabel: "Document Types",
    group: "raw-material",
    description: "Types of documents (CoA, MSDS, etc.)",
    idField: "id",
    nameField: "name",
    fields: [
      {
        key: "name",
        label: "Type Name",
        type: "text",
        required: true,
      },
      {
        key: "code",
        label: "Code",
        type: "text",
        required: true,
      },
      {
        key: "description",
        label: "Description",
        type: "textarea",
      },
      {
        key: "active",
        label: "Active",
        type: "boolean",
      },
      {
        key: "displayOrder",
        label: "Display Order",
        type: "display-order",
      },
    ],
    extraColumns: [
      { key: "code", label: "Code", width: 100 },
      { key: "active", label: "Active", width: 80 },
      { key: "displayOrder", label: "Order", width: 80 },
    ],
  },

  {
    slug: "rm-chemical-categories",
    apiPath: "/v1/reference-data/raw-materials/chemical-categories",
    label: "Chemical Category",
    pluralLabel: "Chemical Categories",
    group: "raw-material",
    description: "Chemical substance categories",
    idField: "id",
    nameField: "name",
    fields: [
      {
        key: "name",
        label: "Category Name",
        type: "text",
        required: true,
      },
      {
        key: "active",
        label: "Active",
        type: "boolean",
      },
    ],
    extraColumns: [{ key: "active", label: "Active", width: 80 }],
  },

  {
    slug: "rm-origin-types",
    apiPath: "/v1/reference-data/raw-materials/origin-types",
    label: "Origin Type",
    pluralLabel: "Origin Types",
    group: "raw-material",
    description: "Material origin classification (Natural, Synthetic, etc.)",
    // No screen reads this list: raw-material origins use the "Origin" list (main-origins).
    // Kept out of the admin menu; the page stays reachable at /admin/rm-origin-types.
    hiddenFromNav: true,
    idField: "id",
    nameField: "name",
    fields: [
      {
        key: "name",
        label: "Type Name",
        type: "text",
        required: true,
      },
      {
        key: "active",
        label: "Active",
        type: "boolean",
      },
    ],
    extraColumns: [{ key: "active", label: "Active", width: 80 }],
  },

  {
    slug: "rm-spm-statuses",
    apiPath: "/v1/reference-data/raw-materials/spm-statuses",
    label: "SPM Status",
    pluralLabel: "SPM Statuses",
    group: "raw-material",
    description: "Synthetic Polymer Microparticles status",
    idField: "id",
    nameField: "statusValue",
    fields: [
      {
        key: "statusValue",
        label: "Status Value",
        type: "text",
        required: true,
        placeholder: 'e.g., Banned, Derogation 4A',
      },
      {
        key: "statusJustification",
        label: "Justification",
        type: "textarea",
      },
      {
        key: "assessmentMethod",
        label: "Assessment Method",
        type: "textarea",
      },
      {
        key: "results",
        label: "Results",
        type: "textarea",
      },
      {
        key: "active",
        label: "Active",
        type: "boolean",
      },
    ],
    extraColumns: [{ key: "active", label: "Active", width: 80 }],
  },

  {
    slug: "rm-carbon-footprint-units",
    apiPath: "/v1/reference-data/raw-materials/carbon-footprint-units",
    label: "Carbon Footprint Unit",
    pluralLabel: "Carbon Footprint Units",
    group: "raw-material",
    description: "Units for carbon footprint measurements",
    idField: "id",
    nameField: "name",
    fields: [
      {
        key: "name",
        label: "Unit Name",
        type: "text",
        required: true,
      },
      {
        key: "active",
        label: "Active",
        type: "boolean",
      },
    ],
    extraColumns: [{ key: "active", label: "Active", width: 80 }],
  },

  {
    slug: "rm-property-definitions",
    apiPath: "/v1/reference-data/raw-materials/property-definitions",
    label: "Property Definition",
    pluralLabel: "Property Definitions",
    group: "raw-material",
    description: "Raw material property attributes",
    idField: "id",
    nameField: "name",
    fields: [
      {
        key: "name",
        label: "Property Name",
        type: "text",
        required: true,
      },
      {
        key: "active",
        label: "Active",
        type: "boolean",
      },
    ],
    extraColumns: [{ key: "active", label: "Active", width: 80 }],
  },

  {
    slug: "packaging-types",
    apiPath: "/v1/reference-data/packaging-types",
    label: "Packaging Type",
    pluralLabel: "Packaging Types",
    group: "raw-material",
    description: "Packaging formats for price brackets (Bag, Drum, IBC, etc.)",
    idField: "id",
    nameField: "label",
    fields: [
      {
        key: "code",
        label: "Code",
        type: "text",
        required: true,
        placeholder: "e.g., BAG, DRUM, IBC",
      },
      {
        key: "label",
        label: "Label",
        type: "text",
        required: true,
        placeholder: "e.g., Bag, Drum, IBC",
      },
      {
        key: "active",
        label: "Active",
        type: "boolean",
      },
    ],
    extraColumns: [
      { key: "code", label: "Code", width: 120 },
      { key: "active", label: "Active", width: 80 },
    ],
  },

  {
    slug: "batch-statuses",
    apiPath: "/v1/reference-data/raw-materials/batch-statuses",
    label: "Batch Status",
    pluralLabel: "Batch Statuses",
    group: "raw-material",
    description:
      "Custom batch statuses for the Batches & Stock tab (MP-647). The four standard statuses are system-managed; EXPIRED is system-only.",
    idField: "id",
    nameField: "label",
    lockedRowField: "standard",
    lockedBadgeLabel: "System",
    managedBadge: {
      systemField: "system",
      standardField: "standard",
      systemLabel: "System-only",
      standardLabel: "System",
      customLabel: "Custom",
    },
    fields: [
      {
        key: "code",
        label: "Status Code",
        type: "text",
        required: true,
        placeholder: "e.g., on-hold",
      },
      {
        key: "label",
        label: "Display Label",
        type: "text",
        required: true,
        placeholder: "e.g., On Hold",
      },
      {
        key: "color",
        label: "Colour",
        type: "color",
      },
      {
        key: "active",
        label: "Active",
        type: "boolean",
        defaultValue: true,
      },
    ],
    extraColumns: [
      { key: "code", label: "Code", width: 140 },
      { key: "color", label: "Colour", width: 120 },
      { key: "managed", label: "Managed", width: 110 },
      { key: "active", label: "Active", width: 80 },
    ],
  },

  {
    slug: "batch-analysis-types",
    apiPath: "/v1/reference-data/raw-materials/batch-analysis-types",
    label: "Batch Analysis Type",
    pluralLabel: "Batch Analysis Types",
    group: "raw-material",
    description:
      "Kinds of analysis event recorded on a raw-material batch (MP-689). INCOMING_CONTROL and RETEST are seeded; the code RETEST is load-bearing — it is what offers a new retest date after a conforming analysis.",
    idField: "id",
    nameField: "label",
    fields: [
      {
        key: "code",
        label: "Type Code",
        type: "text",
        required: true,
        placeholder: "e.g., STABILITY",
      },
      {
        key: "label",
        label: "Display Label",
        type: "text",
        required: true,
        placeholder: "e.g., Stability",
      },
      {
        key: "active",
        label: "Active",
        type: "boolean",
        defaultValue: true,
      },
    ],
    extraColumns: [
      { key: "code", label: "Code", width: 140 },
      { key: "active", label: "Active", width: 80 },
    ],
  },

  {
    slug: "main-origins",
    apiPath: "/v1/reference-data/main-origins",
    label: "Origin",
    pluralLabel: "Origins",
    group: "raw-material",
    description:
      "Nature of the origin of a raw material or of an ingredient: natural, synthetic, mineral, vegetable, etc.",
    idField: "id",
    nameField: "name",
    fields: [
      {
        key: "name",
        label: "Origin Name",
        type: "text",
        required: true,
      },
      {
        key: "active",
        label: "Active",
        type: "boolean",
      },
    ],
    extraColumns: [{ key: "active", label: "Active", width: 80 }],
  },

  {
    slug: "alert-labels",
    apiPath: "/v1/reference-data/alert-labels",
    label: "Alert",
    pluralLabel: "Alerts",
    group: "raw-material",
    description: "Checks recorded on each raw material, each with a status: OK, Warning, Uncertain or N/A.",
    idField: "id",
    nameField: "name",
    fields: [
      {
        key: "name",
        label: "Alert Name",
        type: "text",
        required: true,
      },
      {
        key: "active",
        label: "Active",
        type: "boolean",
      },
    ],
    extraColumns: [{ key: "active", label: "Active", width: 80 }],
  },

  // ============================================================
  // SHARED GROUP (5 entities)
  // ============================================================

  {
    slug: "countries",
    apiPath: "/v1/reference-data/shared/countries",
    label: "Country",
    pluralLabel: "Countries",
    group: "shared",
    description: "Geographic countries and territories",
    idField: "code",
    nameField: "name",
    fields: [
      {
        key: "code",
        label: "Country Code",
        type: "text",
        required: true,
        placeholder: "e.g., FR, USA, ASEAN",
      },
      {
        key: "name",
        label: "Country Name",
        type: "text",
        required: true,
      },
      {
        key: "region",
        label: "Region",
        type: "text",
      },
      {
        key: "active",
        label: "Active",
        type: "boolean",
      },
    ],
    extraColumns: [
      { key: "code", label: "Code", width: 80 },
      { key: "region", label: "Region", width: 120 },
      { key: "active", label: "Active", width: 80 },
    ],
  },

  {
    slug: "reach-statuses",
    apiPath: "/v1/reference-data/reach-statuses",
    label: "REACH Status",
    pluralLabel: "REACH Statuses",
    group: "shared",
    description: "REACH registration status (Registered, Pre-registered, Exempted)",
    idField: "id",
    nameField: "description",
    fields: [
      {
        key: "code",
        label: "Status Code",
        type: "text",
        required: true,
      },
      {
        key: "description",
        label: "Description",
        type: "text",
        required: true,
      },
      {
        key: "displayOrder",
        label: "Display Order",
        type: "display-order",
      },
      {
        key: "active",
        label: "Active",
        type: "boolean",
      },
    ],
    extraColumns: [
      { key: "code", label: "Code", width: 100 },
      { key: "displayOrder", label: "Order", width: 80 },
      { key: "active", label: "Active", width: 80 },
    ],
  },

  {
    slug: "impurity-restriction-lists",
    apiPath: "/v1/reference-data/impurity/restriction-lists",
    label: "Impurity Restriction List",
    pluralLabel: "Impurity Restriction Lists",
    group: "shared",
    description: "",
    idField: "id",
    nameField: "name",
    fields: [
      {
        key: "name",
        label: "List Name",
        type: "text",
        required: true,
      },
      {
        key: "description",
        label: "Description",
        type: "textarea",
      },
      {
        key: "active",
        label: "Active",
        type: "boolean",
      },
    ],
    extraColumns: [{ key: "active", label: "Active", width: 80 }],
  },

  {
    slug: "units",
    apiPath: "/v1/reference-data/units",
    label: "Unit",
    pluralLabel: "Units",
    group: "shared",
    description: "Measurement units (g, ml, %, etc.)",
    idField: "id",
    nameField: "name",
    fields: [
      {
        key: "code",
        label: "Code",
        type: "text",
        required: true,
        placeholder: "e.g., g, ml, %",
      },
      {
        key: "name",
        label: "Unit Name",
        type: "text",
        required: true,
      },
      {
        key: "unitTypeId",
        label: "Type",
        type: "relation",
        required: true,
        placeholder: "Select a unit type…",
        optionsFrom: {
          apiPath: "/v1/reference-data/unit-types",
          valueField: "id",
          labelField: "name",
        },
      },
      {
        key: "isDefault",
        label: "Is Default",
        type: "boolean",
      },
      {
        key: "active",
        label: "Active",
        type: "boolean",
      },
    ],
    extraColumns: [
      { key: "code", label: "Code", width: 80 },
      { key: "unitTypeId", label: "Type", width: 100, resolvedLabelKey: "unitTypeName" },
      { key: "active", label: "Active", width: 80 },
    ],
  },

  {
    slug: "unit-types",
    apiPath: "/v1/reference-data/unit-types",
    label: "Unit Type",
    pluralLabel: "Unit Types",
    group: "shared",
    description: "Unit categories (Weight, Volume, ...) used to group and filter units",
    idField: "id",
    nameField: "name",
    fields: [
      {
        key: "code",
        label: "Code",
        type: "text",
        required: true,
        placeholder: "e.g., WEIGHT, VOLUME",
      },
      {
        key: "name",
        label: "Unit Type Name",
        type: "text",
        required: true,
      },
      {
        key: "active",
        label: "Active",
        type: "boolean",
      },
    ],
    extraColumns: [
      { key: "code", label: "Code", width: 120 },
      { key: "active", label: "Active", width: 80 },
    ],
  },

  // ============================================================
  // BRAND GROUP (2 entities)
  // ============================================================

  {
    slug: "formula-statuses",
    apiPath: "/v1/reference-data/formulation/formula-statuses",
    label: "Formula Status",
    pluralLabel: "Formula Statuses",
    group: "formulation",
    description:
      "Workflow statuses of a formula (MP-612). The seven standard statuses cannot be deleted and their composition-lock behaviour cannot be changed; their label, colour and display order stay editable.",
    idField: "id",
    nameField: "label",
    lockedRowField: "standard",
    lockedBadgeLabel: "Standard",
    fields: [
      {
        key: "code",
        label: "Status Code",
        type: "text",
        required: true,
        placeholder: "e.g., PILOT_REVIEW",
      },
      {
        key: "label",
        label: "Display Label",
        type: "text",
        required: true,
        placeholder: "e.g., Pilot review",
      },
      {
        key: "color",
        label: "Colour",
        type: "color",
      },
      {
        key: "locksComposition",
        label: "Locks Composition",
        type: "boolean",
      },
      {
        key: "displayOrder",
        label: "Display Order",
        type: "number",
      },
      {
        key: "active",
        label: "Active",
        type: "boolean",
        defaultValue: true,
      },
    ],
    extraColumns: [
      { key: "code", label: "Code", width: 180 },
      { key: "locksComposition", label: "Locks Composition", width: 150 },
      { key: "displayOrder", label: "Order", width: 90 },
      { key: "active", label: "Active", width: 80 },
    ],
  },

  {
    slug: "formula-audit-event-types",
    apiPath: "/v1/reference-data/formulation/formula-audit-event-types",
    label: "Formula Audit Event Type",
    pluralLabel: "Formula Audit Event Types",
    group: "formulation",
    description:
      "The event vocabulary of a formula's History trail (MP-612). The label is what the History tab renders for each recorded event.",
    idField: "id",
    nameField: "label",
    fields: [
      {
        key: "code",
        label: "Event Code",
        type: "text",
        required: true,
        placeholder: "e.g., STATUS_CHANGED",
      },
      {
        key: "label",
        label: "Display Label",
        type: "text",
        required: true,
        placeholder: "e.g., Status changed",
      },
      {
        key: "active",
        label: "Active",
        type: "boolean",
      },
    ],
    extraColumns: [
      { key: "code", label: "Code", width: 220 },
      { key: "active", label: "Active", width: 80 },
    ],
  },

  {
    slug: "brand-types",
    apiPath: "/v1/reference-data/brands/brand-types",
    label: "Brand Type",
    pluralLabel: "Brand Types",
    group: "formulation",
    description: "Classification of brands (External Client, Internal, Event, etc.)",
    idField: "id",
    nameField: "name",
    fields: [
      {
        key: "name",
        label: "Type Name",
        type: "text",
        required: true,
        placeholder: "e.g., External Client",
      },
      {
        key: "active",
        label: "Active",
        type: "boolean",
      },
    ],
    extraColumns: [{ key: "active", label: "Active", width: 80 }],
  },

  {
    slug: "brand-statuses",
    apiPath: "/v1/reference-data/brands/brand-statuses",
    label: "Brand Status",
    pluralLabel: "Brand Statuses",
    group: "formulation",
    description: "Lifecycle status of a brand (Active, Archived, etc.)",
    idField: "id",
    nameField: "name",
    fields: [
      {
        key: "name",
        label: "Status Name",
        type: "text",
        required: true,
        placeholder: "e.g., Active",
      },
      {
        key: "active",
        label: "Active",
        type: "boolean",
      },
    ],
    extraColumns: [{ key: "active", label: "Active", width: 80 }],
  },

  {
    slug: "project-statuses",
    apiPath: "/v1/project-statuses",
    label: "Project Status",
    pluralLabel: "Project Statuses",
    group: "formulation",
    description: "Lifecycle status of a formulation project (In Progress, On Hold, etc.)",
    idField: "id",
    nameField: "name",
    fields: [
      {
        key: "name",
        label: "Status Name",
        type: "text",
        required: true,
        placeholder: "e.g., In Progress",
      },
      {
        key: "color",
        label: "Color",
        type: "color",
        required: true,
      },
      {
        key: "active",
        label: "Active",
        type: "boolean",
      },
    ],
    extraColumns: [
      { key: "color", label: "Color", width: 100 },
      { key: "active", label: "Active", width: 80 },
    ],
  },

  {
    slug: "rinse-statuses",
    apiPath: "/v1/rinse-statuses",
    label: "Rinse Status",
    pluralLabel: "Rinse Statuses",
    group: "formulation",
    description: "Rinse-off vs. leave-on classification for a formulation project",
    idField: "id",
    nameField: "name",
    fields: [
      {
        key: "name",
        label: "Status Name",
        type: "text",
        required: true,
        placeholder: "e.g., Leave-on",
      },
      {
        key: "active",
        label: "Active",
        type: "boolean",
      },
    ],
    extraColumns: [{ key: "active", label: "Active", width: 80 }],
  },

  {
    slug: "milestone-statuses",
    apiPath: "/v1/milestone-statuses",
    label: "Milestone Status",
    pluralLabel: "Milestone Statuses",
    group: "formulation",
    description: "Lifecycle status of a project milestone (Pending, In Progress, Done)",
    idField: "id",
    nameField: "name",
    fields: [
      {
        key: "name",
        label: "Status Name",
        type: "text",
        required: true,
        placeholder: "e.g., Pending",
      },
      {
        key: "active",
        label: "Active",
        type: "boolean",
      },
    ],
    extraColumns: [{ key: "active", label: "Active", width: 80 }],
  },

  {
    slug: "labs",
    apiPath: "/v1/labs",
    label: "Lab",
    pluralLabel: "Labs",
    group: "formulation",
    description: "Internal formulation labs assignable to a project",
    idField: "id",
    nameField: "name",
    fields: [
      {
        key: "name",
        label: "Lab Name",
        type: "text",
        required: true,
        placeholder: "e.g., Labo Marseille",
      },
      {
        key: "active",
        label: "Active",
        type: "boolean",
      },
    ],
    extraColumns: [{ key: "active", label: "Active", width: 80 }],
  },

  {
    slug: "team-members",
    apiPath: "/v1/team-members",
    label: "User",
    pluralLabel: "Users",
    group: "formulation",
    description: "People assignable to a formulation project's team, matched to their login by email",
    createWarning:
      "This only adds the person to the list of users assignable to a project — it does not grant them a login. " +
      "Login access is licensed per user; submit an access request to your IT/admin team to have their account " +
      "created before assigning them here.",
    idField: "id",
    nameField: "displayName",
    fields: [
      {
        key: "username",
        label: "Username",
        type: "text",
        required: true,
        placeholder: "e.g., j.martin",
        maxLength: 100,
      },
      {
        key: "displayName",
        label: "Display Name",
        type: "text",
        required: true,
        placeholder: "e.g., Julie Martin",
        maxLength: 255,
      },
      {
        key: "initials",
        label: "Initials",
        type: "text",
        required: true,
        placeholder: "e.g., JM",
        maxLength: 10,
      },
      {
        key: "email",
        label: "Email",
        type: "text",
        placeholder: "e.g., julie.martin@example.com",
        maxLength: 255,
      },
      {
        key: "active",
        label: "Active",
        type: "boolean",
      },
    ],
    extraColumns: [
      { key: "username", label: "Username", width: 140 },
      { key: "email", label: "Email", width: 200 },
      { key: "active", label: "Active", width: 80 },
    ],
  },

  {
    slug: "formulation-product-types",
    apiPath: "/v1/formulation-product-types",
    label: "Formulation Product Type",
    pluralLabel: "Formulation Product Types",
    group: "formulation",
    description: "Cosmetic product categories (Mascara, Lip liner, etc.), one per project",
    idField: "id",
    nameField: "name",
    fields: [
      {
        key: "name",
        label: "Type Name",
        type: "text",
        required: true,
        placeholder: "e.g., Mascara",
      },
      {
        key: "galenicCode",
        label: "Galenic Code",
        type: "text",
        placeholder: "e.g., MA",
        maxLength: 10,
      },
      {
        key: "active",
        label: "Active",
        type: "boolean",
      },
    ],
    extraColumns: [
      { key: "galenicCode", label: "Galenic Code", width: 120 },
      { key: "active", label: "Active", width: 80 },
    ],
  },

  {
    slug: "equipment-types",
    apiPath: "/v1/reference-data/equipment-types",
    label: "Procedure Equipment Type",
    pluralLabel: "Procedure Equipment Types",
    group: "formulation",
    description: "Categories of production equipment (Mixer, Filler, etc.)",
    idField: "id",
    nameField: "name",
    fields: [
      {
        key: "name",
        label: "Type Name",
        type: "text",
        required: true,
        placeholder: "e.g., Mixer",
      },
      {
        key: "active",
        label: "Active",
        type: "boolean",
        defaultValue: true,
      },
    ],
    extraColumns: [{ key: "active", label: "Active", width: 80 }],
  },

  {
    slug: "actions",
    apiPath: "/v1/reference-data/actions",
    label: "Procedure Action",
    pluralLabel: "Procedure Actions",
    group: "formulation",
    description: "Operating actions performed during production (Heat, Mix, Cool, etc.)",
    idField: "id",
    nameField: "name",
    fields: [
      {
        key: "name",
        label: "Action Name",
        type: "text",
        required: true,
        placeholder: "e.g., Heat",
      },
      {
        key: "active",
        label: "Active",
        type: "boolean",
        defaultValue: true,
      },
    ],
    extraColumns: [{ key: "active", label: "Active", width: 80 }],
  },

  {
    slug: "equipment",
    apiPath: "/v1/reference-data/equipment",
    label: "Procedure Equipment",
    pluralLabel: "Procedure Equipment",
    group: "formulation",
    description: "Production equipment, by type and by site",
    idField: "id",
    nameField: "name",
    fields: [
      {
        key: "name",
        label: "Equipment Name",
        type: "text",
        required: true,
        placeholder: "e.g., Homogeniser 500L",
      },
      {
        key: "description",
        label: "Description",
        type: "textarea",
      },
      {
        key: "equipmentTypeId",
        label: "Type",
        type: "relation",
        required: true,
        placeholder: "Select an equipment type…",
        optionsFrom: {
          apiPath: "/v1/reference-data/equipment-types",
          valueField: "id",
          labelField: "name",
        },
      },
      {
        key: "siteId",
        label: "Site",
        type: "relation",
        required: true,
        placeholder: "Select a site…",
        optionsFrom: {
          apiPath: "/v1/reference-data/shared/sites",
          valueField: "id",
          labelField: "name",
        },
      },
      {
        key: "active",
        label: "Active",
        type: "boolean",
        defaultValue: true,
      },
    ],
    extraColumns: [
      { key: "equipmentTypeId", label: "Type", width: 140, resolvedLabelKey: "equipmentTypeName" },
      { key: "siteId", label: "Site", width: 140, resolvedLabelKey: "siteName" },
      { key: "active", label: "Active", width: 80 },
    ],
  },

  {
    slug: "currencies",
    apiPath: "/v1/reference-data/currencies",
    label: "Currency",
    pluralLabel: "Currencies",
    group: "shared",
    description: "ISO 4217 currency codes (EUR, USD, GBP, etc.)",
    idField: "code",
    nameField: "name",
    fields: [
      {
        key: "code",
        label: "Currency Code",
        type: "text",
        required: true,
        placeholder: "e.g., EUR, USD, GBP",
      },
      {
        key: "name",
        label: "Currency Name",
        type: "text",
        required: true,
        placeholder: "e.g., Euro, US Dollar",
      },
      {
        key: "active",
        label: "Active",
        type: "boolean",
      },
    ],
    extraColumns: [
      { key: "code", label: "Code", width: 80 },
      { key: "active", label: "Active", width: 80 },
    ],
  },

  {
    slug: "company-types",
    apiPath: "/v1/reference-data/companies/company-types",
    label: "Company Type",
    pluralLabel: "Company Types",
    group: "shared",
    description: "Company classification types (Manufacturer, Supplier, etc.)",
    idField: "id",
    nameField: "name",
    fields: [
      {
        key: "name",
        label: "Type Name",
        type: "text",
        required: true,
        placeholder: "e.g., Manufacturer, Supplier",
      },
      {
        key: "active",
        label: "Active",
        type: "boolean",
      },
    ],
    extraColumns: [{ key: "active", label: "Active", width: 80 }],
  },

  {
    slug: "analysis-definitions",
    apiPath: "/v1/reference-data/shared/analysis-definitions",
    label: "Analysis Definition",
    pluralLabel: "Analysis Definitions",
    group: "shared",
    description: "Analysis parameters for technical specifications (shared across modules)",
    idField: "id",
    nameField: "name",
    fields: [
      {
        key: "name",
        label: "Name",
        type: "text",
        required: true,
        placeholder: "e.g., pH, Viscosity, Color",
      },
      {
        key: "resultType",
        label: "Result Type",
        type: "select",
        required: true,
        options: [
          { value: "NUMERIC", label: "Numeric" },
          { value: "TEXT_FREE", label: "Free Text" },
          { value: "TEXT_CONTROLLED", label: "Controlled Text" },
        ],
      },
      {
        key: "hasUnit",
        label: "Has Unit",
        type: "boolean",
        showWhen: { field: "resultType", value: "NUMERIC" },
      },
      {
        key: "active",
        label: "Active",
        type: "boolean",
      },
    ],
    extraColumns: [
      { key: "resultType", label: "Type", width: 140 },
      { key: "active", label: "Active", width: 80 },
    ],
  },

]

// Export a Map for fast lookups by slug
export const ENTITY_CONFIG_MAP = new Map(
  ENTITY_CONFIGS.map((config) => [config.slug, config])
)

// Export grouped entities for navigation (entries flagged `hiddenFromNav` are left out)
const NAV_CONFIGS = ENTITY_CONFIGS.filter((c) => !c.hiddenFromNav)

export const ENTITY_GROUPS = {
  substance: NAV_CONFIGS.filter((c) => c.group === "substance"),
  "raw-material": NAV_CONFIGS.filter((c) => c.group === "raw-material"),
  shared: NAV_CONFIGS.filter((c) => c.group === "shared"),
  formulation: NAV_CONFIGS.filter((c) => c.group === "formulation"),
}
