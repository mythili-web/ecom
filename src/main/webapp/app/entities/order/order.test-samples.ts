import dayjs from 'dayjs/esm';

import { OrderStatus } from 'app/entities/enumerations/order-status.model';
import { PaymentStatus } from 'app/entities/enumerations/payment-status.model';
import { CustomerType } from 'app/entities/enumerations/customer-type.model';
import { OrderSource } from 'app/entities/enumerations/order-source.model';
import { DeviceType } from 'app/entities/enumerations/device-type.model';

import { IOrder, NewOrder } from './order.model';

export const sampleWithRequiredData: IOrder = {
  id: 47761,
  orderNumber: 'firewall web-enabled',
  orderDate: dayjs('2025-09-09T22:02'),
  status: OrderStatus['PENDING'],
  totalAmount: 68170,
  finalAmount: 93694,
  currency: 'Cot',
  paymentStatus: PaymentStatus['FAILED'],
  customerType: CustomerType['DISTRIBUTOR'],
};

export const sampleWithPartialData: IOrder = {
  id: 82907,
  orderNumber: 'Future',
  orderDate: dayjs('2025-09-10T18:08'),
  status: OrderStatus['CANCELLED'],
  totalAmount: 94385,
  taxAmount: 57131,
  finalAmount: 47987,
  currency: 'Wal',
  paymentStatus: PaymentStatus['REFUNDED'],
  shippingMethod: 'Fresh',
  customerType: CustomerType['WHOLESALE'],
  couponCode: 'Creative Wooden',
  source: OrderSource['MARKETPLACE'],
  deviceType: DeviceType['DESKTOP'],
};

export const sampleWithFullData: IOrder = {
  id: 75930,
  orderNumber: 'revolutionary Savings Bulgaria',
  orderDate: dayjs('2025-09-09T22:36'),
  status: OrderStatus['PROCESSING'],
  totalAmount: 21738,
  discountAmount: 53488,
  taxAmount: 66475,
  shippingAmount: 13373,
  finalAmount: 91966,
  currency: 'con',
  paymentStatus: PaymentStatus['PENDING'],
  shippingMethod: 'Loti',
  trackingNumber: 'SSL SMTP',
  estimatedDelivery: dayjs('2025-09-10'),
  actualDelivery: dayjs('2025-09-10'),
  notes: '../fake-data/blob/hipster.txt',
  customerType: CustomerType['WHOLESALE'],
  isGift: true,
  giftMessage: 'payment support Handcrafted',
  couponCode: 'collaboration Horizontal Fantastic',
  source: OrderSource['EMAIL'],
  deviceType: DeviceType['DESKTOP'],
  ipAddress: 'Pizza',
};

export const sampleWithNewData: NewOrder = {
  orderNumber: 'Rubber Home invoice',
  orderDate: dayjs('2025-09-10T14:15'),
  status: OrderStatus['SHIPPED'],
  totalAmount: 73681,
  finalAmount: 30243,
  currency: 'dri',
  paymentStatus: PaymentStatus['COMPLETED'],
  customerType: CustomerType['B2C'],
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
