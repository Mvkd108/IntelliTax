import { dedupePayments, DUPLICATE_WINDOW_MS } from '../dedupe';
import type { ParsedPayment } from '../parse';

const payment = (over: Partial<ParsedPayment>): ParsedPayment => ({
  id: 'a',
  packageName: 'com.phonepe.app',
  amount: 25000,
  direction: 'debit',
  merchant: 'swiggy',
  merchantKey: 'swiggy',
  postedAt: 0,
  ...over,
});

describe('dedupePayments', () => {
  it('merges the UPI app and bank alert for one payment, keeping the named merchant', () => {
    const bank = payment({ id: 'bank', packageName: 'com.snapwork.hdfc', merchant: 'unknown payment', merchantKey: 'unknown', postedAt: 5_000 });
    const upi = payment({ id: 'upi', postedAt: 9_000 });
    expect(dedupePayments([bank, upi])).toEqual([upi]);
  });

  it('keeps two genuine same-amount payments far apart in time', () => {
    const first = payment({ id: '1' });
    const later = payment({ id: '2', postedAt: DUPLICATE_WINDOW_MS + 1 });
    expect(dedupePayments([first, later])).toHaveLength(2);
  });

  it('drops payments already seen', () => {
    expect(dedupePayments([payment({ id: 'x', postedAt: 60_000 })], [payment({ id: 'old' })])).toEqual([]);
  });
});
