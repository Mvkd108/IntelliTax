import { money, setCurrency } from '../format';

describe('money', () => {
  afterEach(() => setCurrency('USD'));

  it('formats dollars with cents', () => {
    expect(money(123400)).toBe('$1,234.00');
  });

  it('formats rupees in lakh grouping without paise on round amounts', () => {
    setCurrency('INR');
    expect(money(12345600)).toBe('₹1,23,456');
    expect(money(31240)).toBe('₹312.40');
    expect(money(-50000, { sign: true })).toBe('-₹500');
  });
});
