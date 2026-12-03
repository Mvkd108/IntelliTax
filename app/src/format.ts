export type Currency = 'USD' | 'INR';

const LOCALE_FOR: Record<Currency, string> = { USD: 'en-US', INR: 'en-IN' };

let activeCurrency: Currency = 'USD';

export function setCurrency(currency: Currency) {
  activeCurrency = currency;
}

export function currencySymbol(currency: Currency = activeCurrency): string {
  return currency === 'INR' ? '₹' : '$';
}

export function deviceCurrency(): Currency {
  const locale = Intl.DateTimeFormat().resolvedOptions().locale ?? '';
  return /-IN\b/i.test(locale) ? 'INR' : 'USD';
}

export function money(cents: number, opts: { sign?: boolean } = {}): string {
  const abs = Math.abs(cents) / 100;
  const wholeRupees = activeCurrency === 'INR' && cents % 100 === 0;
  const s = abs.toLocaleString(LOCALE_FOR[activeCurrency], {
    style: 'currency',
    currency: activeCurrency,
    minimumFractionDigits: wholeRupees ? 0 : 2,
    maximumFractionDigits: 2,
  });
  if (cents < 0) return `-${s}`;
  return opts.sign && cents > 0 ? `+${s}` : s;
}

export function parseMoney(input: string): number | null {
  const cleaned = input.replace(/[^0-9.]/g, '');
  if (!cleaned) return null;
  const n = Number(cleaned);
  if (!Number.isFinite(n) || n <= 0) return null;
  return Math.round(n * 100);
}

const DAY = 86_400_000;

export function dayLabel(iso: string, now = new Date()): string {
  const d = new Date(iso);
  const start = (x: Date) => new Date(x.getFullYear(), x.getMonth(), x.getDate()).getTime();
  const diff = Math.round((start(now) - start(d)) / DAY);
  if (diff === 0) return 'today';
  if (diff === 1) return 'yesterday';
  return d.toLocaleDateString('en-US', { month: 'short', day: 'numeric' }).toLowerCase();
}

export function uid(): string {
  return Math.random().toString(36).slice(2, 10) + Date.now().toString(36);
}
