import AsyncStorage from '@react-native-async-storage/async-storage';
import { createContext, ReactNode, useContext, useEffect, useMemo, useRef, useState } from 'react';
import { dedupePayments } from './autolog/dedupe';
import { MerchantMemory, remember, suggestEnvelope } from './autolog/learn';
import { merchantKey, ParsedPayment, parsePaymentNotification, RawNotification } from './autolog/parse';
import { Currency, deviceCurrency, setCurrency, uid } from './format';
import type { EnvelopeKind } from './theme';

export type Envelope = {
  id: string;
  name: string;
  emoji: string;
  kind: EnvelopeKind;
  budget: number;
  createdAt: string;
};

export type TxnKind = 'spend' | 'stuff' | 'refund';

export type Txn = {
  id: string;
  envelopeId: string;
  amount: number;
  note: string;
  kind: TxnKind;
  date: string;
  source?: 'manual' | 'auto';
};

type State = {
  envelopes: Envelope[];
  txns: Txn[];
  lastStuffedAt: string | null;
  plus: boolean;
  onboarded: boolean;
  currency: Currency;
  autolog: boolean;
  inbox: ParsedPayment[];
  processed: ParsedPayment[];
  memory: MerchantMemory;
};

export const FREE_ENVELOPE_LIMIT = 8;

const STORAGE_KEY = 'cheeky/v1';
const PROCESSED_HISTORY = 100;

const STARTER_BUDGETS: Record<Currency, Record<string, number>> = {
  USD: { groceries: 450, 'eating out': 120, 'fun money': 80, rent: 1250, phone: 65, 'rainy day': 200 },
  INR: { groceries: 8000, 'eating out': 4000, 'fun money': 2500, rent: 20000, phone: 299, 'rainy day': 5000 },
};

function seed(currency: Currency = deviceCurrency()): State {
  const now = new Date().toISOString();
  const budgets = STARTER_BUDGETS[currency];
  const env = (name: string, emoji: string, kind: EnvelopeKind): Envelope => ({
    id: uid(),
    name,
    emoji,
    kind,
    budget: budgets[name] * 100,
    createdAt: now,
  });
  return {
    envelopes: [
      env('groceries', '🧺', 'variable'),
      env('eating out', '🍜', 'variable'),
      env('fun money', '🎀', 'variable'),
      env('rent', '🏠', 'fixed'),
      env('phone', '📱', 'fixed'),
      env('rainy day', '☔️', 'savings'),
    ],
    txns: [],
    lastStuffedAt: null,
    plus: false,
    onboarded: false,
    currency,
    autolog: false,
    inbox: [],
    processed: [],
    memory: {},
  };
}

function paymentTxn(payment: ParsedPayment, envelopeId: string, source: Txn['source']): Txn {
  return {
    id: uid(),
    envelopeId,
    amount: payment.direction === 'refund' ? payment.amount : -payment.amount,
    note: payment.merchant,
    kind: payment.direction === 'refund' ? 'refund' : 'spend',
    date: new Date(payment.postedAt).toISOString(),
    source,
  };
}

function importInto(s: State, raw: RawNotification[]): State {
  const parsed = raw.map(parsePaymentNotification).filter((p): p is ParsedPayment => p !== null);
  const fresh = dedupePayments(parsed, [...s.inbox, ...s.processed]);
  if (!fresh.length) return s;

  const filed: Txn[] = [];
  const queued: ParsedPayment[] = [];
  for (const payment of fresh) {
    const suggestion = suggestEnvelope(s.memory, payment.merchantKey, s.envelopes);
    if (suggestion?.confident) filed.push(paymentTxn(payment, suggestion.envelopeId, 'auto'));
    else queued.push(payment);
  }
  return {
    ...s,
    txns: [...filed, ...s.txns].sort((a, b) => b.date.localeCompare(a.date)),
    inbox: [...queued, ...s.inbox].sort((a, b) => b.postedAt - a.postedAt),
    processed: [...fresh, ...s.processed].slice(0, PROCESSED_HISTORY),
  };
}

type Actions = {
  addEnvelope: (e: Omit<Envelope, 'id' | 'createdAt'>) => boolean;
  updateEnvelope: (id: string, patch: Partial<Omit<Envelope, 'id'>>) => void;
  deleteEnvelope: (id: string) => void;
  spend: (envelopeId: string, cents: number, note: string) => void;
  refund: (envelopeId: string, cents: number, note: string) => void;
  stuffAll: (amounts: Record<string, number>) => void;
  deleteTxn: (id: string) => void;
  setPlus: (on: boolean) => void;
  finishOnboarding: () => void;
  reset: () => void;
  setCurrencyPref: (currency: Currency) => void;
  setAutolog: (on: boolean) => void;
  importPayments: (raw: RawNotification[]) => void;
  fileInbox: (paymentId: string, envelopeId: string) => void;
  dismissInbox: (paymentId: string) => void;
};

type Ctx = State &
  Actions & {
    ready: boolean;
    balanceOf: (envelopeId: string) => number;
    canAddEnvelope: boolean;
  };

const StoreContext = createContext<Ctx | null>(null);

export function StoreProvider({ children }: { children: ReactNode }) {
  const [state, setState] = useState<State>(() => seed());
  const [ready, setReady] = useState(false);
  const loaded = useRef(false);

  useEffect(() => {
    AsyncStorage.getItem(STORAGE_KEY)
      .then((raw) => {
        if (!raw) return;
        const saved = JSON.parse(raw) as Partial<State>;
        setState({ ...seed(saved.currency ?? 'USD'), ...saved });
      })
      .catch(() => {})
      .finally(() => {
        loaded.current = true;
        setReady(true);
      });
  }, []);

  setCurrency(state.currency);

  useEffect(() => {
    if (!loaded.current) return;
    AsyncStorage.setItem(STORAGE_KEY, JSON.stringify(state)).catch(() => {});
  }, [state]);

  const value = useMemo<Ctx>(() => {
    const balances = new Map<string, number>();
    for (const t of state.txns) balances.set(t.envelopeId, (balances.get(t.envelopeId) ?? 0) + t.amount);

    const canAddEnvelope = state.plus || state.envelopes.length < FREE_ENVELOPE_LIMIT;

    const addManual = (envelopeId: string, amount: number, note: string, kind: TxnKind) =>
      setState((s) => ({
        ...s,
        memory: remember(s.memory, merchantKey(note), envelopeId),
        txns: [{ id: uid(), envelopeId, amount, note, kind, date: new Date().toISOString(), source: 'manual' }, ...s.txns],
      }));

    return {
      ...state,
      ready,
      canAddEnvelope,
      balanceOf: (id) => balances.get(id) ?? 0,
      addEnvelope: (e) => {
        if (!canAddEnvelope) return false;
        setState((s) => ({
          ...s,
          envelopes: [...s.envelopes, { ...e, id: uid(), createdAt: new Date().toISOString() }],
        }));
        return true;
      },
      updateEnvelope: (id, patch) =>
        setState((s) => ({ ...s, envelopes: s.envelopes.map((e) => (e.id === id ? { ...e, ...patch } : e)) })),
      deleteEnvelope: (id) =>
        setState((s) => ({
          ...s,
          envelopes: s.envelopes.filter((e) => e.id !== id),
          txns: s.txns.filter((t) => t.envelopeId !== id),
        })),
      spend: (envelopeId, cents, note) => addManual(envelopeId, -Math.abs(cents), note, 'spend'),
      refund: (envelopeId, cents, note) => addManual(envelopeId, Math.abs(cents), note, 'refund'),
      stuffAll: (amounts) =>
        setState((s) => {
          const date = new Date().toISOString();
          const fresh: Txn[] = Object.entries(amounts)
            .filter(([, cents]) => cents > 0)
            .map(([envelopeId, cents]) => ({ id: uid(), envelopeId, amount: cents, note: 'stuffed', kind: 'stuff', date }));
          return { ...s, txns: [...fresh, ...s.txns], lastStuffedAt: date };
        }),
      deleteTxn: (id) => setState((s) => ({ ...s, txns: s.txns.filter((t) => t.id !== id) })),
      setPlus: (on) => setState((s) => ({ ...s, plus: on })),
      finishOnboarding: () => setState((s) => ({ ...s, onboarded: true })),
      reset: () => setState((s) => ({ ...seed(s.currency), onboarded: true })),
      setCurrencyPref: (currency) =>
        setState((s) => (s.txns.length || s.onboarded ? { ...s, currency } : seed(currency))),
      setAutolog: (on) => setState((s) => ({ ...s, autolog: on })),
      importPayments: (raw) => setState((s) => importInto(s, raw)),
      fileInbox: (paymentId, envelopeId) =>
        setState((s) => {
          const payment = s.inbox.find((p) => p.id === paymentId);
          if (!payment) return s;
          return {
            ...s,
            inbox: s.inbox.filter((p) => p.id !== paymentId),
            memory: remember(s.memory, payment.merchantKey, envelopeId),
            txns: [paymentTxn(payment, envelopeId, 'auto'), ...s.txns].sort((a, b) => b.date.localeCompare(a.date)),
          };
        }),
      dismissInbox: (paymentId) => setState((s) => ({ ...s, inbox: s.inbox.filter((p) => p.id !== paymentId) })),
    };
  }, [state, ready]);

  return <StoreContext.Provider value={value}>{children}</StoreContext.Provider>;
}

export function useStore(): Ctx {
  const ctx = useContext(StoreContext);
  if (!ctx) throw new Error('useStore must be used inside <StoreProvider>');
  return ctx;
}
