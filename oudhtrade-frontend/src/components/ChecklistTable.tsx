import type { Checklist } from '../types/checklist';
import StatusBadge from './StatusBadge';

const COLS = ['Country', 'Role', 'Status', 'Last published', 'Open cases'];
export const GRID = 'grid grid-cols-[230px_185px_205px_185px_1fr]';

export default function ChecklistTable({
  rows,
  edited,
  onOpen,
}: {
  rows: Checklist[];
  edited: Set<string>;
  onOpen: (c: Checklist) => void;
}) {
  return (
    <div className="ot-table overflow-x-auto">
      <div className="min-w-[820px]">
        <div className={`ot-table-head ${GRID}`}>
          {COLS.map((c) => (
            <div key={c}>{c}</div>
          ))}
        </div>
        {rows.length === 0 && (
          <div className="px-[14px] py-[18px] text-[12.5px] text-[var(--ot-text-muted)]">
            No checklists match these filters.
          </div>
        )}
        {rows.map((r, i) => (
          <button
            key={r.id}
            type="button"
            onClick={() => onOpen(r)}
            className={`ot-table-row ${GRID} ${
              i > 0 ? 'border-t border-[var(--ot-border-subtle)]' : ''
            } ${r.id === 'fallback' ? 'min-h-[54px] py-[10px]' : 'min-h-[42px] py-[8px]'}`}
          >
            <div className="pr-[24px] font-semibold leading-[17px] text-[var(--ot-text-primary)]">
              {r.country}
              {edited.has(r.id) && <span className="ml-1.5 text-[var(--ot-badge-waiting-text)]">•</span>}
            </div>
            <div className="text-[var(--ot-text-muted)]">{r.role}</div>
            <div>
              <StatusBadge kind={r.status} label={r.statusLabel} />
            </div>
            <div className="text-[var(--ot-text-muted)]">{r.lastPublished}</div>
            <div className="text-[var(--ot-text-muted)]">{r.openCases}</div>
          </button>
        ))}
      </div>
    </div>
  );
}
