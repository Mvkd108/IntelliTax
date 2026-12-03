export type CapturedNotification = {
  id: string;
  packageName: string;
  title: string;
  text: string;
  postedAt: number;
};

export type PaymentListenerModuleEvents = {
  onPaymentCaptured: (payment: CapturedNotification) => void;
};
