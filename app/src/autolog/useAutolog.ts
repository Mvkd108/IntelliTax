import { useCallback, useEffect, useState } from 'react';
import { AppState, Platform } from 'react-native';
import PaymentListener from '../../modules/payment-listener';
import { useStore } from '../store';
import { PAYMENT_APPS } from './sources';

export const autologSupported = Platform.OS === 'android' && PaymentListener !== null;

export function useAutologAccess() {
  const [granted, setGranted] = useState(() => PaymentListener?.hasAccess() ?? false);

  useEffect(() => {
    if (!PaymentListener) return;
    const sub = AppState.addEventListener('change', (status) => {
      if (status === 'active') setGranted(PaymentListener?.hasAccess() ?? false);
    });
    return () => sub.remove();
  }, []);

  const requestAccess = useCallback(() => PaymentListener?.openAccessSettings(), []);
  return { granted, requestAccess };
}

export function useAutologSync() {
  const { autolog, plus, ready, importPayments } = useStore();
  const active = autologSupported && autolog && plus && ready;

  useEffect(() => {
    const listener = PaymentListener;
    if (!active || !listener) return;

    listener.setWatchedPackages(Object.keys(PAYMENT_APPS));

    const drain = () => {
      const captured = listener.getCaptured();
      if (!captured.length) return;
      importPayments(captured);
      listener.clearCaptured(captured.map((c) => c.id));
    };

    drain();
    const live = listener.addListener('onPaymentCaptured', drain);
    const foreground = AppState.addEventListener('change', (status) => status === 'active' && drain());
    return () => {
      live.remove();
      foreground.remove();
    };
  }, [active, importPayments]);
}
