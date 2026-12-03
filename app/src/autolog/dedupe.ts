import type { ParsedPayment } from './parse';

export const DUPLICATE_WINDOW_MS = 3 * 60 * 1000;

const isSamePayment = (a: ParsedPayment, b: ParsedPayment) =>
  a.amount === b.amount && a.direction === b.direction && Math.abs(a.postedAt - b.postedAt) <= DUPLICATE_WINDOW_MS;

const richer = (a: ParsedPayment, b: ParsedPayment) => (a.merchantKey === 'unknown' && b.merchantKey !== 'unknown' ? b : a);

export function dedupePayments(incoming: ParsedPayment[], alreadyKnown: ParsedPayment[] = []): ParsedPayment[] {
  const kept: ParsedPayment[] = [];
  for (const payment of [...incoming].sort((a, b) => a.postedAt - b.postedAt)) {
    if (alreadyKnown.some((known) => known.id === payment.id || isSamePayment(known, payment))) continue;
    const twin = kept.findIndex((k) => isSamePayment(k, payment));
    if (twin === -1) kept.push(payment);
    else kept[twin] = richer(kept[twin], payment);
  }
  return kept;
}
