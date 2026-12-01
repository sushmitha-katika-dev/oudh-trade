import { useState } from 'react';
import { LogOut, Menu } from 'lucide-react';

export default function Header({ onOpenMobileNav }: { onOpenMobileNav: () => void }) {
  const [menuOpen, setMenuOpen] = useState(false);

  return (
    <header className="ot-header relative justify-between px-[16px] md:justify-end md:px-[28px]">
      <button
        type="button"
        onClick={onOpenMobileNav}
        aria-label="Open navigation"
        className="flex h-[30px] w-[30px] items-center justify-center rounded-[5px] text-[var(--ot-text-secondary)] hover:bg-[var(--ot-bg-page)] md:hidden"
      >
        <Menu size={16} />
      </button>

      <button
        type="button"
        onClick={() => setMenuOpen((v) => !v)}
        className="flex items-center text-left focus:outline-none"
      >
        <div className="mr-[10px] text-right leading-[15px]">
          <div className="text-[13px] font-semibold text-[var(--ot-text-primary)]">Sam Okafor</div>
          <div className="text-[11px] text-[var(--ot-text-soft)]">Admin</div>
        </div>
        <div className="flex h-[32px] w-[32px] items-center justify-center rounded-full bg-[var(--ot-bg-avatar)] text-[11px] font-medium text-[var(--ot-text-secondary)]">
          SO
        </div>
      </button>

      {menuOpen && (
        <div
          className="absolute right-[28px] top-[50px] z-30 w-[190px] rounded-[6px] border border-[var(--ot-border-control)] bg-white py-[4px] shadow-md"
          onMouseLeave={() => setMenuOpen(false)}
        >
          <div className="border-b border-[var(--ot-border-subtle)] px-[12px] py-[8px]">
            <div className="text-[12px] font-semibold text-[var(--ot-text-primary)]">Sam Okafor</div>
            <div className="text-[11px] text-[var(--ot-text-soft)]">sam.okafor@oudhtrade.com</div>
          </div>
          <button
            type="button"
            onClick={() => setMenuOpen(false)}
            className="flex w-full items-center gap-[8px] px-[12px] py-[8px] text-left text-[12px] text-[var(--ot-text-secondary)] hover:bg-[var(--ot-bg-page)]"
          >
            <LogOut size={13} className="text-[var(--ot-text-muted)]" />
            Sign out
          </button>
        </div>
      )}
    </header>
  );
}
