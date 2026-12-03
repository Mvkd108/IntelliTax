export type MerchantMemory = Record<string, Record<string, number>>;

export type EnvelopeRef = { id: string; name: string };

export type Suggestion = { envelopeId: string; confident: boolean; reason: 'learned' | 'hint' };

const AUTO_FILE_MIN_COUNT = 2;
const AUTO_FILE_MIN_SHARE = 0.8;

const HINTS: [RegExp, RegExp][] = [
  [/swiggy|zomato|eatsure|domino|pizza|kfc|mcdonald|burger|cafe|restaurant|starbucks|chai|biryani/, /eat|food|dining|restaurant|takeout|swiggy/],
  [/blinkit|zepto|bigbasket|instamart|dmart|reliance fresh|jiomart|grocer|kirana|more retail|nature s basket/, /grocer|food|kirana/],
  [/uber|ola|rapido|metro|irctc|redbus|petrol|fuel|indian oil|hpcl|bpcl|fastag/, /travel|transport|commute|fuel|petrol|cab|gas|car/],
  [/netflix|spotify|prime|hotstar|jiocinema|youtube|apple/, /subscri|stream|ott|fun/],
  [/jio|airtel|vodafone|\bvi\b|bsnl|recharge/, /phone|mobile|recharge|internet/],
  [/bescom|tata power|adani|electricity|msedcl|bses|water|gas bill|broadband|act fibernet/, /bill|electric|utilit/],
  [/myntra|ajio|nykaa|meesho|flipkart|amazon/, /shop|cloth|fun|beauty|personal/],
  [/apollo|pharmeasy|1mg|netmeds|medplus|hospital|clinic/, /health|medic|pharma|care/],
  [/rent|nobroker|landlord/, /rent|home|house/],
];

export function remember(memory: MerchantMemory, key: string, envelopeId: string): MerchantMemory {
  if (!key || key === 'unknown') return memory;
  const counts = memory[key] ?? {};
  return { ...memory, [key]: { ...counts, [envelopeId]: (counts[envelopeId] ?? 0) + 1 } };
}

function fromMemory(memory: MerchantMemory, key: string, envelopes: EnvelopeRef[]): Suggestion | null {
  const counts = Object.entries(memory[key] ?? {}).filter(([id]) => envelopes.some((e) => e.id === id));
  if (!counts.length) return null;
  const total = counts.reduce((sum, [, n]) => sum + n, 0);
  const [envelopeId, top] = counts.sort((a, b) => b[1] - a[1])[0];
  return { envelopeId, reason: 'learned', confident: top >= AUTO_FILE_MIN_COUNT && top / total >= AUTO_FILE_MIN_SHARE };
}

function fromHints(key: string, envelopes: EnvelopeRef[]): Suggestion | null {
  for (const [merchantPattern, envelopePattern] of HINTS) {
    if (!merchantPattern.test(key)) continue;
    const match = envelopes.find((e) => envelopePattern.test(e.name.toLowerCase()));
    if (match) return { envelopeId: match.id, reason: 'hint', confident: false };
  }
  return null;
}

export function suggestEnvelope(memory: MerchantMemory, key: string, envelopes: EnvelopeRef[]): Suggestion | null {
  return fromMemory(memory, key, envelopes) ?? fromHints(key, envelopes);
}
