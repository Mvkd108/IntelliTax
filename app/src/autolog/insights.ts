import { money } from '../format';

export type InsightTxn = { amount: number; kind: string; note: string; date: string; envelopeId: string };
export type InsightEnvelope = { id: string; name: string; budget: number; kind: string };

const MIN_SPENDS = 5;
const WEEKEND_SHARE_ALERT = 0.45;
const DAYS_PER_WEEK = 7;

const isWeekend = (iso: string) => [0, 6].includes(new Date(iso).getDay());

function weekendInsight(spends: InsightTxn[], total: number): string | null {
  const weekend = spends.filter((t) => isWeekend(t.date)).reduce((s, t) => s - t.amount, 0);
  const share = weekend / total;
  if (share < WEEKEND_SHARE_ALERT) return null;
  return `${Math.round(share * 100)}% of your spending happens on weekends. treat-yo-self energy 🎉`;
}

function topMerchantInsight(spends: InsightTxn[]): string | null {
  const byMerchant = new Map<string, number>();
  for (const t of spends) {
    const key = t.note.trim().toLowerCase();
    if (key) byMerchant.set(key, (byMerchant.get(key) ?? 0) - t.amount);
  }
  const [top] = [...byMerchant.entries()].sort((a, b) => b[1] - a[1]);
  return top ? `${top[0]} is your #1 spot lately (${money(top[1])})` : null;
}

function burnRateInsight(spends: InsightTxn[], envelopes: InsightEnvelope[], now: Date): string | null {
  const weekAgo = now.getTime() - DAYS_PER_WEEK * 86_400_000;
  const ranked = envelopes
    .filter((e) => e.kind === 'variable' && e.budget > 0)
    .map((e) => {
      const spentThisWeek = spends
        .filter((t) => t.envelopeId === e.id && new Date(t.date).getTime() >= weekAgo)
        .reduce((s, t) => s - t.amount, 0);
      return { e, share: spentThisWeek / e.budget };
    })
    .sort((a, b) => b.share - a.share);
  const fastest = ranked[0];
  if (!fastest || fastest.share < 0.5) return null;
  return `${fastest.e.name} burned ${Math.round(fastest.share * 100)}% of its budget this week. slow & steady 🐢`;
}

export function spendingInsights(txns: InsightTxn[], envelopes: InsightEnvelope[], now = new Date()): string[] {
  const spends = txns.filter((t) => t.kind === 'spend');
  if (spends.length < MIN_SPENDS) return [];
  const total = spends.reduce((s, t) => s - t.amount, 0);
  if (total <= 0) return [];
  return [burnRateInsight(spends, envelopes, now), weekendInsight(spends, total), topMerchantInsight(spends)].filter(
    (s): s is string => s !== null,
  );
}
