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

export const CHECKLISTS: Checklist[] = [
  {
    id: 'fallback',
    country: 'Fallback — countries without a checklist',
    role: 'All roles',
    roleCategory: 'All roles',
    condition: 'Co-operative or producer company',
    region: 'All',
    status: 'published',
    statusLabel: 'Published v3',
    lastPublished: '2 Oct 2026, 15:30 IST',
    openCases: '0 open cases on older versions',
    documents: ['Business registration', 'Proof of address'],
  },
  {
    id: 'in-seller',
    country: 'India',
    role: 'Seller',
    roleCategory: 'Sellers',
    condition: 'Co-operative or producer company',
    region: 'All',
    status: 'published',
    statusLabel: 'Published v4',
    lastPublished: '9 Oct 2026, 16:50 IST',
    openCases: '3 open cases on older versions',
    documents: ['GST certificate', 'PAN card', 'Trade licence'],
  },
  {
    id: 'in-company',
    country: 'India',
    role: 'Company',
    roleCategory: 'Companies',
    condition: 'Co-operative or producer company',
    region: 'All',
    status: 'published',
    statusLabel: 'Published v4',
    lastPublished: '9 Oct 2026, 16:50 IST',
    openCases: '2 open cases on older versions',
    documents: ['Certificate of incorporation', 'GST certificate', 'PAN card'],
  },
  {
    id: 'ae-seller',
    country: 'United Arab Emirates',
    role: 'Seller',
    roleCategory: 'Sellers',
    condition: 'Co-operative or producer company',
    region: 'All',
    status: 'published',
    statusLabel: 'Published v2',
    lastPublished: '1 Oct 2026, 14:35 IST',
    openCases: '0 open cases on older versions',
    documents: ['Trade licence', 'Emirates ID'],
  },
  {
    id: 'sa-buyer',
    country: 'Saudi Arabia',
    role: 'Buyer business',
    roleCategory: 'Buyers',
    condition: 'Co-operative or producer company',
    region: 'All',
    status: 'waiting',
    statusLabel: 'Waiting for approval',
    lastPublished: '—',
    openCases: 'Draft v2 by Sam Okafor',
    documents: ['Commercial registration', 'VAT certificate'],
  },
  {
    id: 'vn-seller',
    country: 'Viet Nam',
    role: 'Seller',
    roleCategory: 'Sellers',
    condition: 'Co-operative or producer company',
    region: 'All',
    status: 'draft',
    statusLabel: 'Draft',
    lastPublished: '—',
    openCases: 'Uses fallback',
    documents: ['Business licence'],
  },
  {
    id: 'fr-buyer',
    country: 'France',
    role: 'Buyer business',
    roleCategory: 'Buyers',
    condition: 'Co-operative or producer company',
    region: 'All',
    status: 'fallback',
    statusLabel: 'Uses fallback',
    lastPublished: '—',
    openCases: 'Uses fallback',
    documents: [],
  },
];

export const CONDITIONS = ['Co-operative or producer company', 'Sole proprietor', 'Private limited company'];
