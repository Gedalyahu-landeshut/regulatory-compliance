export type Phase = 'A' | 'B' | 'C' | 'D' | 'E';

export interface RawMaterial {
  id: string;
  code: string;
  name: string;
  inciName: string;
  tradeName?: string;
  costPerKg: number;
  restrictions?: string; // e.g., "Max 15% in eye products"
  cmrSubstance?: boolean;
  allergen?: boolean;
}

export interface FormulaItem {
  id: string;
  phase: Phase;
  rawMaterial: RawMaterial;
  percentage: number;
  specificGravity?: number; // Sp
  alert?: 'warning' | 'error'; // A column
}

export interface Formula {
  id: string;
  name: string;
  status: 'In Development' | 'Approved' | 'Rejected';
  items: FormulaItem[];
  totalPercentage: number;
  batchSize: number; // in grams
  costPerKg: number;
  trialCost: number;
}
