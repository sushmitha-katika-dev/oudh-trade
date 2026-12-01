import { useState } from 'react';
import { ChevronDown, Droplet, Home, ListChecks, SlidersHorizontal, X } from 'lucide-react';

type Icon = 'sliders' | 'list';
interface Group {
  label: string;
  count?: number;
  parentSection?: 'Platform' | 'Catalogue & compliance';
  children?: { label: string; icon: Icon }[];
}

const GROUPS: Group[] = [
  { label: 'Platform', count: 10 },
  { label: 'Sign-in & security', count: 1, parentSection: 'Platform' },
  {
    label: 'Profiles & verification',
    count: 7,
    parentSection: 'Platform',
    children: [
      { label: 'Badge types', icon: 'sliders' },
      { label: 'Business ID rules', icon: 'sliders' },
      { label: 'Document checklists', icon: 'sliders' },
      { label: 'Extra questions', icon: 'sliders' },
      { label: 'Rejection reasons', icon: 'sliders' },
      { label: 'Role types', icon: 'sliders' },
      { label: 'Site checklists', icon: 'list' },
    ],
  },
  { label: 'Catalogue & compliance', count: 10 },
  { label: 'Papers & traceability', count: 1, parentSection: 'Catalogue & compliance' },
  { label: 'Search & discovery', count: 2, parentSection: 'Catalogue & compliance' },
  { label: 'Requirements & buy leads', count: 1, parentSection: 'Catalogue & compliance' },
  { label: 'Messaging', count: 1, parentSection: 'Catalogue & compliance' },
  { label: 'Trust & reviews', count: 1, parentSection: 'Catalogue & compliance' },
  { label: 'Plans, billing & ads', count: 3 },
  { label: 'Moderation', count: 1 },
  { label: 'Notifications', count: 4 },
  { label: 'Insights', count: 1 },
  { label: 'Console & queues', count: 1 },
  { label: 'Change control', count: 2 },
  { label: 'Content & legal', count: 7 },
  { label: 'Analytics & monitoring', count: 4 },
  { label: 'Audit' },
];

function Leaf({
  label,
  icon,
  active,
  onClick,
}: {
  label: string;
  icon: Icon;
  active: boolean;
  onClick: () => void;
}) {
  const I = icon === 'list' ? ListChecks : SlidersHorizontal;
  return (
    <button
      type="button"
      onClick={onClick}
      className={`ot-nav-item gap-[8px] ${active ? 'ot-nav-item--active' : ''}`}
    >
      <I size={13} strokeWidth={1.6} className="shrink-0 text-[var(--ot-text-muted)]" />
      <span>{label}</span>
    </button>
  );
}

export default function Sidebar({
  active,
  onSelect,
  mobileOpen,
  onCloseMobile,
}: {
  active: string;
  onSelect: (item: string) => void;
  mobileOpen: boolean;
  onCloseMobile: () => void;
}) {
  const [open, setOpen] = useState<Record<string, boolean>>({
    Platform: true,
    'Profiles & verification': true,
    'Catalogue & compliance': true,
  });
  const toggle = (l: string) => setOpen((o) => ({ ...o, [l]: !o[l] }));

  const handleSelect = (item: string) => {
    onSelect(item);
    onCloseMobile();
  };

  const navContent = (
    <>
      <div className="flex h-[54px] items-center justify-between px-[18px]">
        <div className="flex items-center gap-[10px]">
          <div className="flex h-[26px] w-[26px] items-center justify-center rounded-[7px] bg-[var(--ot-bg-brand)]">
            <Droplet size={13} className="text-[var(--ot-text-brand-accent)]" />
          </div>
          <div className="leading-[15px]">
            <div className="text-[13px] font-semibold text-[var(--ot-text-primary)]">OudhTrade</div>
            <div className="text-[11px] text-[var(--ot-text-soft)]">Admin console</div>
          </div>
        </div>
        <button
          type="button"
          onClick={onCloseMobile}
          aria-label="Close navigation"
          className="text-[var(--ot-text-muted)] md:hidden"
        >
          <X size={16} />
        </button>
      </div>

      <nav className="px-[14px] pb-6 pt-[4px]">
        <button
          type="button"
          onClick={() => handleSelect('Home')}
          className={`ot-nav-item gap-[8px] ${active === 'Home' ? 'ot-nav-item--active' : ''}`}
        >
          <Home size={13} strokeWidth={1.6} className="shrink-0 text-[var(--ot-text-muted)]" />
          <span>Home</span>
        </button>

        <div className="mt-[4px]">
          {['Queues', 'People', 'Finance', 'Reports', 'Settings'].map((section) => (
            <button
              key={section}
              type="button"
              onClick={() => handleSelect(section)}
              className={`ot-nav-section ${
                active === section ? 'bg-[var(--ot-bg-active)] text-[var(--ot-text-primary)]' : ''
              }`}
            >
              {section}
            </button>
          ))}
        </div>

        <div className="mt-[2px]">
          {['Changes', 'Settings home'].map((l) => (
            <Leaf key={l} label={l} icon="sliders" active={active === l} onClick={() => handleSelect(l)} />
          ))}
        </div>

        <div className="mt-[6px] space-y-[2px]">
          {GROUPS.map((g) => {
            if (g.parentSection && !open[g.parentSection]) {
              return null;
            }
            const isOpen = !!open[g.label];
            return (
              <div key={g.label}>
                <button
                  type="button"
                  onClick={() => (g.count !== undefined ? toggle(g.label) : handleSelect(g.label))}
                  className={`ot-nav-group ${
                    active === g.label ? 'bg-[var(--ot-bg-active)] text-[var(--ot-text-primary)]' : ''
                  }`}
                >
                  <span className="max-w-[135px]">{g.label}</span>
                  {g.count !== undefined && (
                    <span className="flex items-center gap-[6px] text-[11px] font-normal text-[var(--ot-text-count)]">
                      {g.count}
                      <ChevronDown size={12} className={isOpen ? 'rotate-180' : ''} />
                    </span>
                  )}
                </button>
                {isOpen && g.children && (
                  <div className="mt-[2px] space-y-[1px] pl-[4px]">
                    {g.children.map((c) => (
                      <Leaf
                        key={c.label}
                        label={c.label}
                        icon={c.icon}
                        active={active === c.label}
                        onClick={() => handleSelect(c.label)}
                      />
                    ))}
                  </div>
                )}
              </div>
            );
          })}
        </div>
      </nav>
    </>
  );

  return (
    <>
      <aside className="ot-sidebar sidebar-scroll hidden h-screen md:block">
        {navContent}
      </aside>
      {mobileOpen && (
        <div className="fixed inset-0 z-40 flex md:hidden" onClick={onCloseMobile}>
          <div className="fixed inset-0 bg-black/25" />
          <aside
            className="ot-sidebar sidebar-scroll relative z-50 h-full w-[240px]"
            onClick={(e) => e.stopPropagation()}
          >
            {navContent}
          </aside>
        </div>
      )}
    </>
  );
}
