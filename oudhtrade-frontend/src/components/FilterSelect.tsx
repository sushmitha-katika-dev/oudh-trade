import { ChevronDown } from 'lucide-react';

interface Props {
  label: string;
  value: string;
  options: string[];
  widthClass?: string;
  onChange: (v: string) => void;
}

export default function FilterSelect({ label, value, options, widthClass = 'w-full', onChange }: Props) {
  return (
    <label className={`block ${widthClass}`}>
      <span className="ot-filter-label">{label}</span>
      <span className="relative block">
        <select
          value={value}
          onChange={(e) => onChange(e.target.value)}
          className="ot-select"
        >
          {options.map((o) => (
            <option key={o}>{o}</option>
          ))}
        </select>
        <ChevronDown
          size={13}
          className="pointer-events-none absolute right-[10px] top-1/2 -translate-y-1/2 text-[var(--ot-text-soft)]"
        />
      </span>
    </label>
  );
}
