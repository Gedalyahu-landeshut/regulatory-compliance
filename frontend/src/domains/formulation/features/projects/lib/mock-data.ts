// src/domains/formulation/features/projects/lib/mock-data.ts
//
// The only mock left in the Projects feature: the list of black lists offered by
// the Black lists card. The choice is kept in the card's own state and is not
// saved (MP-729 AC5); every other project field is read from and saved to the
// real backend.

// TODO(MP-15): replace with the Blacklist Module lists
export const MOCK_BLACKLISTS_REF = [
  { id: "bl-mit", name: "EU Restricted — MIT/MCI" },
  { id: "bl-paraben", name: "Parabens — long-chain" },
  { id: "bl-allergens", name: "26 declarable allergens" },
  { id: "bl-microplastic", name: "Microplastics (EU 2023/2055)" },
] as const
