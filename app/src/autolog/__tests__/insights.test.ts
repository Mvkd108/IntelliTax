import { spendingInsights } from '../insights';

const envelopes = [{ id: 'e', name: 'eating out', budget: 100_00, kind: 'variable' }];
const saturday = '2026-11-28T12:00:00';
const spend = (amount: number, note: string, date = saturday) => ({ amount: -amount, kind: 'spend', note, date, envelopeId: 'e' });

describe('spendingInsights', () => {
  it('waits for enough data', () => {
    expect(spendingInsights([spend(10_00, 'swiggy')], envelopes)).toEqual([]);
  });

  it('spots burn rate, weekend habits and the top merchant', () => {
    const txns = [spend(20_00, 'swiggy'), spend(15_00, 'swiggy'), spend(10_00, 'zomato'), spend(5_00, 'chai'), spend(5_00, 'chai')];
    const insights = spendingInsights(txns, envelopes, new Date('2026-11-30T12:00:00'));
    expect(insights).toHaveLength(3);
    expect(insights[0]).toMatch(/eating out burned 55%/);
    expect(insights[1]).toMatch(/100% of your spending happens on weekends/);
    expect(insights[2]).toMatch(/^swiggy is your #1 spot/);
  });
});
