import { AlertTriangle, Check, Clock } from 'lucide-react';
import type { StatusKind } from '../data/checklists';

const BADGE_CLASS: Record<StatusKind, string> = {
  published: 'ot-badge ot-badge--published',
  waiting: 'ot-badge ot-badge--waiting',
  draft: 'ot-badge ot-badge--draft',
  fallback: 'ot-badge ot-badge--fallback',
};

export default function StatusBadge({ kind, label }: { kind: StatusKind; label: string }) {
  const icon =
    kind === 'published' ? (
      <Check size={12} strokeWidth={2.2} />
    ) : kind === 'waiting' ? (
      <AlertTriangle size={12} strokeWidth={2} />
    ) : (
      <Clock size={12} strokeWidth={2} />
    );

  return (
    <span className={BADGE_CLASS[kind]}>
      {icon}
      {label}
    </span>
  );
}
