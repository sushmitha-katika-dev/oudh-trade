import { X } from 'lucide-react';
import type { ReactNode } from 'react';

export default function Dialog({
  title,
  onClose,
  children,
  footer,
}: {
  title: string;
  onClose: () => void;
  children: ReactNode;
  footer?: ReactNode;
}) {
  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/30" onClick={onClose}>
      <div
        className="w-[440px] max-w-[92vw] rounded-[8px] border border-[var(--ot-border-control)] bg-white p-[20px] shadow-xl"
        onClick={(e) => e.stopPropagation()}
        role="dialog"
        aria-label={title}
      >
        <div className="mb-[12px] flex items-center justify-between">
          <h2 className="text-[14px] font-semibold text-[var(--ot-text-primary)]">{title}</h2>
          <button type="button" onClick={onClose} aria-label="Close" className="text-[var(--ot-text-soft)]">
            <X size={16} />
          </button>
        </div>
        <div className="text-[12.5px] text-[var(--ot-text-secondary)]">{children}</div>
        {footer && <div className="mt-[16px] flex justify-end gap-[8px]">{footer}</div>}
      </div>
    </div>
  );
}
