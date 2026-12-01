import AsyncStorage from '@react-native-async-storage/async-storage';
import { createContext, ReactNode, useContext, useEffect, useMemo, useRef, useState } from 'react';
import { uid } from './format';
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
};

type State = {
  envelopes: Envelope[];
  txns: Txn[];
  lastStuffedAt: string | null;
  plus: boolean;
  onboarded: boolean;
};

export const FREE_ENVELOPE_LIMIT = 8;

const STORAGE_KEY = 'cheeky/v1';

function seed(): State {
  const now = new Date().toISOString();
  const env = (name: string, emoji: string, kind: EnvelopeKind, dollars: number): Envelope => ({
    id: uid(),
    name,
    emoji,
    kind,
    budget: dollars * 100,
    createdAt: now,
  });
  return {
    envelopes: [
      env('groceries', '🧺', 'variable', 450),
      env('eating out', '🍜', 'variable', 120),
      env('fun money', '🎀', 'variable', 80),
      env('rent', '🏠', 'fixed', 1250),
      env('phone', '📱', 'fixed', 65),
      env('rainy day', '☔️', 'savings', 200),
    ],
    txns: [],
    lastStuffedAt: null,
    plus: false,
    onboarded: false,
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
};

type Ctx = State & Actions & {
  ready: boolean;
  balanceOf: (envelopeId: string) => number;
  canAddEnvelope: boolean;
};

const StoreContext = createContext<Ctx | null>(null);

export function StoreProvider({ children }: { children: ReactNode }) {
  const [state, setState] = useState<State>(seed);
  const [ready, setReady] = useState(false);
  const loaded = useRef(false);

  useEffect(() => {
    AsyncStorage.getItem(STORAGE_KEY)
      .then((raw) => {
        if (raw) setState({ ...seed(), ...JSON.parse(raw) });
      })
      .catch(() => {})
      .finally(() => {
        loaded.current = true;
        setReady(true);
      });
  }, []);

  useEffect(() => {
    if (!loaded.current) return;
    AsyncStorage.setItem(STORAGE_KEY, JSON.stringify(state)).catch(() => {});
  }, [state]);

  const value = useMemo<Ctx>(() => {
    const balances = new Map<string, number>();
    for (const t of state.txns) balances.set(t.envelopeId, (balances.get(t.envelopeId) ?? 0) + t.amount);

    const canAddEnvelope = state.plus || state.envelopes.length < FREE_ENVELOPE_LIMIT;

    const addTxn = (t: Omit<Txn, 'id' | 'date'>) =>
      setState((s) => ({ ...s, txns: [{ ...t, id: uid(), date: new Date().toISOString() }, ...s.txns] }));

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
      spend: (envelopeId, cents, note) => addTxn({ envelopeId, amount: -Math.abs(cents), note, kind: 'spend' }),
      refund: (envelopeId, cents, note) => addTxn({ envelopeId, amount: Math.abs(cents), note, kind: 'refund' }),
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
      reset: () => setState({ ...seed(), onboarded: true }),
    };
  }, [state, ready]);

  return <StoreContext.Provider value={value}>{children}</StoreContext.Provider>;
}

export function useStore(): Ctx {
  const ctx = useContext(StoreContext);
  if (!ctx) throw new Error('useStore must be used inside <StoreProvider>');
  return ctx;
}
