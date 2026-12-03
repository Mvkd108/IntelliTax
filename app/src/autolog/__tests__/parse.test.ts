import { merchantKey, parsePaymentNotification, RawNotification } from '../parse';

const note = (title: string, text: string, packageName = 'com.phonepe.app'): RawNotification => ({
  id: `${packageName}:${title}`,
  packageName,
  title,
  text,
  postedAt: 1_000,
});

describe('parsePaymentNotification', () => {
  it.each([
    ['₹250 paid to Swiggy', 'Paid via SBI ••1234', 25000, 'swiggy'],
    ['Payment Successful', '₹1,249.00 paid to BLINKIT COMMERCE PRIVATE LIMITED', 124900, 'blinkit commerce'],
    ['Paytm', 'Paid Rs.85 to Ramesh Tea Stall', 8500, 'ramesh tea stall'],
    ['Transaction alert', 'Rs.499.00 debited from A/c XX1234 on 02-12-26 to VPA zomato@ybl. UPI Ref 1234', 49900, 'zomato'],
    ['Money sent', 'You sent INR 1200 to priya.sharma@okaxis using UPI', 120000, 'priya sharma'],
    ['Paid to Uber India', '₹312.40', 31240, 'uber'],
  ])('reads a debit: %s / %s', (title, text, amount, key) => {
    const parsed = parsePaymentNotification(note(title, text));
    expect(parsed).toMatchObject({ amount, direction: 'debit', merchantKey: key });
  });

  it('reads a refund', () => {
    expect(parsePaymentNotification(note('Refund', 'Refund of ₹199 for Myntra order is credited'))).toMatchObject({
      amount: 19900,
      direction: 'refund',
    });
  });

  it.each([
    ['Payment request', 'Rahul requested ₹500 from you'],
    ['Money received', 'Received ₹1,000 from Mom'],
    ['OTP', '123456 is your OTP for payment of ₹2,000'],
    ['Bill due', 'Your electricity bill of ₹1,340 is due tomorrow'],
    ['Offer', 'Win cashback up to ₹100 on your next payment'],
    ['Failed', 'Payment of ₹300 to Swiggy failed'],
    ['Hello', 'No money here'],
  ])('ignores non-spends: %s', (title, text) => {
    expect(parsePaymentNotification(note(title, text))).toBeNull();
  });

  it('falls back to an unknown merchant', () => {
    expect(parsePaymentNotification(note('Debited', 'Rs 50 debited from your account'))).toMatchObject({
      merchant: 'unknown payment',
      merchantKey: 'unknown',
    });
  });
});

describe('merchantKey', () => {
  it('normalises names, handles and company suffixes', () => {
    expect(merchantKey('BLINKIT COMMERCE PRIVATE LIMITED')).toBe('blinkit commerce');
    expect(merchantKey('zomato@ybl')).toBe('zomato');
    expect(merchantKey('VPA swiggy@icici')).toBe('swiggy');
  });
});
