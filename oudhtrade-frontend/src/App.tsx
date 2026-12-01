import { useMemo, useState } from 'react';
import { Pencil } from 'lucide-react';
import Sidebar from './components/Sidebar';
import Header from './components/Header';
import FilterSelect from './components/FilterSelect';
import ChecklistTable from './components/ChecklistTable';
import Dialog from './components/Dialog';
import { CHECKLISTS, CONDITIONS } from './data/checklists';
import type { Checklist } from './types/checklist';

const TABS = ['Checklists', 'Other documents', 'History'] as const;
type Tab = (typeof TABS)[number];

const OTHER_DOCS = [
  { name: 'Certificate of Incorporation', formats: 'PDF, JPG, PNG', maxMb: 10, category: 'Legal & Registration' },
  { name: 'CITES Export Permit', formats: 'PDF', maxMb: 15, category: 'Trade & CITES' },
  { name: 'Tax / GST Registration Certificate', formats: 'PDF, JPG, PNG', maxMb: 10, category: 'Tax & Finance' },
  { name: 'Authorized Signatory Government ID', formats: 'PDF, JPG, PNG', maxMb: 5, category: 'Identity & KYC' },
];

export default function App() {
  const [activeNav, setActiveNav] = useState('Document checklists');
  const [mobileNavOpen, setMobileNavOpen] = useState(false);

  const [tab, setTab] = useState<Tab>('Checklists');
  const [country, setCountry] = useState('All countries');
  const [roleCat, setRoleCat] = useState('All roles');
  const [condition, setCondition] = useState(CONDITIONS[0]);
  const [region, setRegion] = useState('All');

  const [docs, setDocs] = useState<Record<string, string[]>>(
    () => Object.fromEntries(CHECKLISTS.map((c) => [c.id, c.documents])),
  );
  const [edited, setEdited] = useState<Set<string>>(new Set());
  const [editing, setEditing] = useState<Checklist | null>(null);
  const [draftDocs, setDraftDocs] = useState<string[]>([]);
  const [newDoc, setNewDoc] = useState('');
  const [previewing, setPreviewing] = useState(false);
  const [sending, setSending] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [history, setHistory] = useState<string[]>([
    '9 Oct 2026, 16:50 IST — Published India · Seller v4 (Amina Al-Mansoor)',
    '9 Oct 2026, 16:50 IST — Published India · Company v4 (Amina Al-Mansoor)',
    '2 Oct 2026, 15:30 IST — Published Fallback — countries without a checklist v3',
    '1 Oct 2026, 14:35 IST — Published United Arab Emirates · Seller v2',
  ]);

  const countries = ['All countries', ...Array.from(new Set(CHECKLISTS.map((c) => c.country)))];
  const roleCats = ['All roles', ...Array.from(new Set(CHECKLISTS.map((c) => c.roleCategory).filter((r) => r !== 'All roles')))];
  const regions = ['All'];

  const rows = useMemo(
    () =>
      CHECKLISTS.filter(
        (c) =>
          (country === 'All countries' || c.country === country) &&
          (roleCat === 'All roles' || c.roleCategory === roleCat) &&
          c.condition === condition &&
          (region === 'All' || c.region === region),
      ),
    [country, roleCat, condition, region],
  );

  const openRow = (c: Checklist) => {
    setEditing(c);
    setDraftDocs(docs[c.id] ?? []);
    setNewDoc('');
  };

  const saveDraft = () => {
    if (!editing) return;
    setDocs((d) => ({ ...d, [editing.id]: draftDocs }));
    setEdited((s) => {
      const n = new Set(s);
      const changed = JSON.stringify(draftDocs) !== JSON.stringify(editing.documents);
      changed ? n.add(editing.id) : n.delete(editing.id);
      return n;
    });
    setEditing(null);
  };

  const send = async () => {
    setSending(true);
    setError(null);
    try {
      await new Promise((res) => setTimeout(res, 600));
      const stamp = new Date().toLocaleString('en-GB', { dateStyle: 'medium', timeStyle: 'short' });
      setHistory((h) => [
        `${stamp} — Sent ${edited.size} change${edited.size === 1 ? '' : 's'} for approval`,
        ...h,
      ]);
      setEdited(new Set());
      setPreviewing(false);
    } catch {
      setError('Could not send the changes. Please try again.');
    } finally {
      setSending(false);
    }
  };

  const changeCount = edited.size;

  return (
    <div className="flex h-screen w-full overflow-hidden bg-white">
      <Sidebar
        active={activeNav}
        onSelect={setActiveNav}
        mobileOpen={mobileNavOpen}
        onCloseMobile={() => setMobileNavOpen(false)}
      />
      <div className="flex min-w-0 flex-1 flex-col">
        <Header onOpenMobileNav={() => setMobileNavOpen(true)} />
        <main className="ot-main">
          <div className="max-w-[1040px]">
            {activeNav !== 'Document checklists' ? (
              <div className="rounded-[8px] border border-[var(--ot-border-control)] bg-white p-[22px]">
                <nav className="ot-breadcrumb">
                  <span>OudhTrade Admin</span>
                  <span className="mx-[8px] text-[var(--ot-border-table)]">/</span>
                  <span className="text-[var(--ot-text-primary)]">{activeNav}</span>
                </nav>
                <h1 className="ot-page-title">{activeNav}</h1>
                <p className="ot-page-desc">
                  This section is ready for configuration. Return to Document checklists to manage per-country
                  verification requirements.
                </p>
                <button
                  type="button"
                  onClick={() => setActiveNav('Document checklists')}
                  className="ot-action-btn mt-[14px] bg-[var(--ot-btn-active-bg)] hover:bg-[var(--ot-btn-active-hover)]"
                >
                  Go to Document checklists
                </button>
              </div>
            ) : (
              <>
                <nav className="ot-breadcrumb">
                  <span>Settings</span>
                  <span className="mx-[8px] text-[var(--ot-border-table)]">/</span>
                  <span>Profiles &amp; verification</span>
                  <span className="mx-[8px] text-[var(--ot-border-table)]">/</span>
                  <span className="text-[var(--ot-text-primary)]">Document checklists</span>
                </nav>
                <h1 className="ot-page-title">Document checklists</h1>
                <p className="ot-page-desc">
                  The documents each role must or may add, per country. They fill the Document type list and the
                  &ldquo;You need&rdquo; list on the Documents step.
                </p>

                <div className="ot-tabs">
                  {TABS.map((t) => (
                    <button
                      key={t}
                      type="button"
                      onClick={() => setTab(t)}
                      className={`ot-tab ${tab === t ? 'ot-tab--active' : ''}`}
                    >
                      {t}
                    </button>
                  ))}
                </div>

                {tab === 'Checklists' && (
                  <>
                    <div className="mt-[18px] grid grid-cols-1 gap-[12px] sm:grid-cols-2 lg:grid-cols-[1fr_1fr_1.35fr_1fr]">
                      <FilterSelect label="Country" value={country} options={countries} onChange={setCountry} />
                      <FilterSelect label="Role category" value={roleCat} options={roleCats} onChange={setRoleCat} />
                      <FilterSelect label="Condition" value={condition} options={CONDITIONS} onChange={setCondition} />
                      <FilterSelect label="State or region" value={region} options={regions} onChange={setRegion} />
                    </div>

                    <div className="mt-[20px]">
                      <ChecklistTable rows={rows} edited={edited} onOpen={openRow} />
                    </div>

                    <div className="ot-action-bar">
                      <div className="flex items-center gap-[10px] text-[12.5px] font-medium text-[var(--ot-text-primary)]">
                        <Pencil size={13} strokeWidth={1.8} />
                        {changeCount === 0
                          ? 'Draft · no changes yet'
                          : `Draft · ${changeCount} change${changeCount === 1 ? '' : 's'}`}
                      </div>
                      <button
                        type="button"
                        disabled={changeCount === 0}
                        onClick={() => setPreviewing(true)}
                        className={`ot-action-btn ${
                          changeCount === 0
                            ? 'cursor-default bg-[var(--ot-btn-muted-bg)]'
                            : 'bg-[var(--ot-btn-active-bg)] hover:bg-[var(--ot-btn-active-hover)]'
                        }`}
                      >
                        Preview impact and send →
                      </button>
                    </div>
                  </>
                )}

                {tab === 'Other documents' && (
                  <div className="ot-table mt-[20px]">
                    <div className="ot-table-head grid grid-cols-[1fr_170px_140px_100px]">
                      <div>Document type</div>
                      <div>Category</div>
                      <div>Formats</div>
                      <div>Max size</div>
                    </div>
                    {OTHER_DOCS.map((doc, idx) => (
                      <div
                        key={doc.name}
                        className={`ot-table-row grid h-[40px] grid-cols-[1fr_170px_140px_100px] ${
                          idx > 0 ? 'border-t border-[var(--ot-border-subtle)]' : ''
                        }`}
                      >
                        <div className="font-medium text-[var(--ot-text-primary)]">{doc.name}</div>
                        <div className="text-[var(--ot-text-muted)]">{doc.category}</div>
                        <div className="text-[var(--ot-text-muted)]">{doc.formats}</div>
                        <div className="text-[var(--ot-text-muted)]">{doc.maxMb} MB</div>
                      </div>
                    ))}
                  </div>
                )}

                {tab === 'History' && (
                  <div className="ot-table mt-[20px]">
                    {history.length === 0 ? (
                      <p className="px-[14px] py-[16px] text-[12.5px] text-[var(--ot-text-muted)]">No history yet.</p>
                    ) : (
                      <ul className="divide-y divide-[var(--ot-border-subtle)]">
                        {history.map((h) => (
                          <li key={h} className="px-[14px] py-[11px] text-[12.5px] text-[var(--ot-text-secondary)]">
                            {h}
                          </li>
                        ))}
                      </ul>
                    )}
                  </div>
                )}
              </>
            )}
          </div>
        </main>
      </div>

      {editing && (
        <Dialog
          title={`${editing.country} · ${editing.role}`}
          onClose={() => setEditing(null)}
          footer={
            <>
              <button
                type="button"
                onClick={() => setEditing(null)}
                className="ot-action-btn border border-[var(--ot-border-control)] bg-white !text-[var(--ot-text-primary)]"
              >
                Cancel
              </button>
              <button
                type="button"
                onClick={saveDraft}
                className="ot-action-btn bg-[var(--ot-btn-active-bg)] hover:bg-[var(--ot-btn-active-hover)]"
              >
                Save draft
              </button>
            </>
          }
        >
          <ul className="space-y-[6px]">
            {draftDocs.length === 0 && (
              <li className="text-[var(--ot-text-muted)]">Uses fallback checklist — no own documents.</li>
            )}
            {draftDocs.map((d) => (
              <li
                key={d}
                className="flex items-center justify-between rounded-[5px] bg-[var(--ot-bg-page)] px-[10px] py-[6px] text-[12px]"
              >
                {d}
                <button
                  type="button"
                  onClick={() => setDraftDocs((x) => x.filter((y) => y !== d))}
                  className="text-[11px] font-medium text-[var(--ot-badge-waiting-text)]"
                >
                  Remove
                </button>
              </li>
            ))}
          </ul>
          <form
            className="mt-[12px] flex gap-[8px]"
            onSubmit={(e) => {
              e.preventDefault();
              const v = newDoc.trim();
              if (v && !draftDocs.includes(v)) setDraftDocs([...draftDocs, v]);
              setNewDoc('');
            }}
          >
            <input
              value={newDoc}
              onChange={(e) => setNewDoc(e.target.value)}
              placeholder="Add a document"
              className="h-[32px] flex-1 rounded-[5px] border border-[var(--ot-border-control)] px-[10px] text-[12px] outline-none"
            />
            <button
              type="submit"
              className="ot-action-btn border border-[var(--ot-border-control)] bg-white !text-[var(--ot-text-primary)]"
            >
              Add
            </button>
          </form>
        </Dialog>
      )}

      {previewing && (
        <Dialog
          title="Preview impact"
          onClose={() => !sending && setPreviewing(false)}
          footer={
            <>
              <button
                type="button"
                disabled={sending}
                onClick={() => setPreviewing(false)}
                className="ot-action-btn border border-[var(--ot-border-control)] bg-white !text-[var(--ot-text-primary)]"
              >
                Back
              </button>
              <button
                type="button"
                disabled={sending}
                onClick={send}
                className="ot-action-btn bg-[var(--ot-btn-active-bg)] hover:bg-[var(--ot-btn-active-hover)]"
              >
                {sending ? 'Sending…' : 'Send for approval'}
              </button>
            </>
          }
        >
          <p className="mb-[8px] text-[12px]">These checklists will be sent for approval:</p>
          <ul className="list-disc space-y-[4px] pl-[18px] text-[12px]">
            {CHECKLISTS.filter((c) => edited.has(c.id)).map((c) => (
              <li key={c.id}>
                {c.country} · {c.role} ({docs[c.id].length} documents)
              </li>
            ))}
          </ul>
          {error && <p className="mt-[10px] text-[12px] text-[#b3261e]">{error}</p>}
        </Dialog>
      )}
    </div>
  );
}
