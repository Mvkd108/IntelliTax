import { remember, suggestEnvelope } from '../learn';

const envelopes = [
  { id: 'g', name: 'groceries' },
  { id: 'e', name: 'eating out' },
  { id: 'f', name: 'fun money' },
];

describe('suggestEnvelope', () => {
  it('uses smart hints for merchants it has never seen', () => {
    expect(suggestEnvelope({}, 'swiggy', envelopes)).toEqual({ envelopeId: 'e', confident: false, reason: 'hint' });
    expect(suggestEnvelope({}, 'blinkit commerce', envelopes)).toMatchObject({ envelopeId: 'g' });
  });

  it('becomes confident enough to auto-file after consistent choices', () => {
    let memory = remember({}, 'ramesh tea stall', 'f');
    expect(suggestEnvelope(memory, 'ramesh tea stall', envelopes)).toMatchObject({ envelopeId: 'f', confident: false });
    memory = remember(memory, 'ramesh tea stall', 'f');
    expect(suggestEnvelope(memory, 'ramesh tea stall', envelopes)).toMatchObject({ envelopeId: 'f', confident: true, reason: 'learned' });
  });

  it('stays unsure when the user splits a merchant across envelopes', () => {
    let memory = remember({}, 'amazon', 'g');
    memory = remember(memory, 'amazon', 'f');
    memory = remember(memory, 'amazon', 'g');
    expect(suggestEnvelope(memory, 'amazon', envelopes)).toMatchObject({ envelopeId: 'g', confident: false });
  });

  it('ignores memory pointing at deleted envelopes', () => {
    const memory = remember(remember({}, 'zomato', 'gone'), 'zomato', 'gone');
    expect(suggestEnvelope(memory, 'zomato', envelopes)).toMatchObject({ envelopeId: 'e', reason: 'hint' });
  });

  it('never learns the unknown merchant', () => {
    expect(remember({}, 'unknown', 'g')).toEqual({});
  });
});
