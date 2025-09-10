import dayjs from 'dayjs/esm';

import { OrderEventType } from 'app/entities/enumerations/order-event-type.model';
import { OrderStatus } from 'app/entities/enumerations/order-status.model';
import { EventSource } from 'app/entities/enumerations/event-source.model';

import { IOrderHistory, NewOrderHistory } from './order-history.model';

export const sampleWithRequiredData: IOrderHistory = {
  id: 47374,
  eventType: OrderEventType['REFUND_FAILED'],
  eventDate: dayjs('2025-09-09T19:50'),
  eventSource: EventSource['CUSTOMER'],
  description: 'JSON',
  isSystemEvent: true,
  isPublicVisible: true,
};

export const sampleWithPartialData: IOrderHistory = {
  id: 98467,
  eventType: OrderEventType['FRAUD_DETECTED'],
  previousStatus: OrderStatus['PROCESSING'],
  eventDate: dayjs('2025-09-10T08:39'),
  eventSource: EventSource['CUSTOMER'],
  description: 'Pass',
  notes: '../fake-data/blob/hipster.txt',
  userAgent: 'communities',
  isSystemEvent: true,
  isPublicVisible: true,
  notificationSent: false,
  referenceNumber: 'Borders',
  currency: 'out',
  attachments: 'leading-edge Mobility',
  errorMessage: 'Brazil Liaison teal',
  isReversible: true,
  reversedAt: dayjs('2025-09-10T07:29'),
  reversalReason: 'redundant Branding Games',
};

export const sampleWithFullData: IOrderHistory = {
  id: 21480,
  eventType: OrderEventType['DISCOUNT_REMOVED'],
  previousStatus: OrderStatus['REFUNDED'],
  newStatus: OrderStatus['SHIPPED'],
  eventDate: dayjs('2025-09-10T18:22'),
  eventSource: EventSource['INVENTORY_SYSTEM'],
  description: 'pink SSL Wisconsin',
  notes: '../fake-data/blob/hipster.txt',
  metadata: 'Response Personal',
  ipAddress: 'mission-critical Pants cutting-edge',
  userAgent: 'Ergonomic withdrawal Sleek',
  location: 'Myanmar Factors',
  isSystemEvent: true,
  isPublicVisible: true,
  notificationSent: false,
  referenceNumber: 'payment bandwidth Soft',
  amount: 23628,
  currency: 'act',
  attachments: 'neural-net Function-based',
  duration: 97214,
  errorCode: 'background',
  errorMessage: 'withdrawal',
  retryCount: 85015,
  isReversible: true,
  reversedAt: dayjs('2025-09-10T05:10'),
  reversalReason: 'and online',
};

export const sampleWithNewData: NewOrderHistory = {
  eventType: OrderEventType['RETURN_APPROVED'],
  eventDate: dayjs('2025-09-10T15:08'),
  eventSource: EventSource['WEB_APP'],
  description: 'Lakes Maine Account',
  isSystemEvent: true,
  isPublicVisible: true,
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
