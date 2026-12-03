export type PaymentDirection = 'debit' | 'refund';

export type ParsedPayment = {
  id: string;
  packageName: string;
  amount: number;
  direction: PaymentDirection;
  merchant: string;
  merchantKey: string;
  postedAt: number;
};

export type RawNotification = {
  id: string;
  packageName: string;
  title: string;
  text: string;
  postedAt: number;
};

const AMOUNT = /(?:₹|\brs\.?|\binr)\s?([\d,]+(?:\.\d{1,2})?)/i;
const NOT_A_PAYMENT = /\b(request(?:ed|s)?|collect|due|reminder|failed|declined|unsuccessful|pending|otp|offer|win|upto|up to|limit|statement|bill generated|autopay set)\b/i;
const REFUND = /\b(refund(?:ed)?|reversed|reversal|cashback received)\b/i;
const DEBIT = /\b(paid|sent|debited|spent|payment of|payment to|purchase|transferred|withdrawn)\b/i;
const MERCHANT = /\b(?:paid to|sent to|payment to|to|at|towards|for)\s+([A-Za-z0-9@&'._ -]{2,40}?)(?=\s+(?:on|via|using|from|ref|upi|txn|a\/c|ac|is|has|was)\b|[.,!|](?:\s|$)|$)/i;
const SUFFIXES = /\b(pvt|private|ltd|limited|llp|india|technologies|tech|services|retail|online)\b/g;

const withoutVpaPrefix = (merchant: string) => merchant.replace(/^\s*vpa\s+/i, '');

export function merchantKey(merchant: string): string {
  const name = withoutVpaPrefix(merchant);
  const handle = name.includes('@') ? name.split('@')[0] : name;
  return handle.toLowerCase().replace(SUFFIXES, ' ').replace(/[^a-z0-9]+/g, ' ').trim();
}

function prettyMerchant(raw: string): string {
  const name = withoutVpaPrefix(raw);
  const handle = name.includes('@') ? name.split('@')[0] : name;
  return handle.replace(/[._]+/g, ' ').replace(/\s+/g, ' ').trim().toLowerCase();
}

export function parsePaymentNotification(raw: RawNotification): ParsedPayment | null {
  const body = `${raw.title}. ${raw.text}`.replace(/\s+/g, ' ');
  if (NOT_A_PAYMENT.test(body)) return null;

  const amountMatch = body.match(AMOUNT);
  if (!amountMatch) return null;
  const amount = Math.round(Number(amountMatch[1].replace(/,/g, '')) * 100);
  if (!Number.isFinite(amount) || amount <= 0) return null;

  const direction: PaymentDirection | null = REFUND.test(body) ? 'refund' : DEBIT.test(body) ? 'debit' : null;
  if (!direction) return null;

  const merchantRaw = body.match(MERCHANT)?.[1] ?? '';
  const merchant = prettyMerchant(merchantRaw) || 'unknown payment';

  return {
    id: raw.id,
    packageName: raw.packageName,
    amount,
    direction,
    merchant,
    merchantKey: merchantKey(merchantRaw) || 'unknown',
    postedAt: raw.postedAt,
  };
}
