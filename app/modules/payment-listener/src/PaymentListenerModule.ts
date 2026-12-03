import { NativeModule, requireOptionalNativeModule } from 'expo';
import { CapturedNotification, PaymentListenerModuleEvents } from './PaymentListener.types';

declare class PaymentListenerModule extends NativeModule<PaymentListenerModuleEvents> {
  hasAccess(): boolean;
  openAccessSettings(): void;
  setWatchedPackages(packages: string[]): void;
  getCaptured(): CapturedNotification[];
  clearCaptured(ids: string[]): void;
}

export default requireOptionalNativeModule<PaymentListenerModule>('PaymentListener');
