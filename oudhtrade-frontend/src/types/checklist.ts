export type StatusKind = 'published' | 'waiting' | 'draft' | 'fallback';

export interface Checklist {
  id: string;
  country: string;
  role: string;
  roleCategory: string;
  condition: string;
  region: string;
  status: StatusKind;
  statusLabel: string;
  lastPublished: string;
  openCases: string;
  documents: string[];
}
