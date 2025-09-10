import dayjs from 'dayjs/esm';

import { ReturnReason } from 'app/entities/enumerations/return-reason.model';
import { ReturnStatus } from 'app/entities/enumerations/return-status.model';
import { RefundMethod } from 'app/entities/enumerations/refund-method.model';

import { IReturnOrder, NewReturnOrder } from './return-order.model';

export const sampleWithRequiredData: IReturnOrder = {
  id: 33717,
  returnNumber: 'transparent Functionality application',
  returnDate: dayjs('2025-09-09T21:26'),
  reason: ReturnReason['SEASONAL_PREFERENCE'],
  status: ReturnStatus['PICKUP_SCHEDULED'],
  returnAmount: 19847,
  createdDate: dayjs('2025-09-10T18:28'),
};

export const sampleWithPartialData: IReturnOrder = {
  id: 28309,
  returnNumber: 'Rubber Buckinghamshire Fresh',
  returnDate: dayjs('2025-09-10T16:58'),
  reason: ReturnReason['RECIPIENT_PREFERENCE'],
  status: ReturnStatus['EXCHANGED'],
  returnAmount: 89646,
  refundMethod: RefundMethod['CASH'],
  refundDate: dayjs('2025-09-10T02:31'),
  pickupDate: dayjs('2025-09-09'),
  notes: '../fake-data/blob/hipster.txt',
  processedDate: dayjs('2025-09-10T16:09'),
  createdDate: dayjs('2025-09-10T10:04'),
  modifiedDate: dayjs('2025-09-09T21:38'),
};

export const sampleWithFullData: IReturnOrder = {
  id: 72542,
  returnNumber: 'Market dot-com',
  returnDate: dayjs('2025-09-10T06:29'),
  reason: ReturnReason['DAMAGED_IN_SHIPPING'],
  status: ReturnStatus['RECEIVED'],
  returnAmount: 54995,
  refundAmount: 50778,
  refundMethod: RefundMethod['CASH'],
  refundDate: dayjs('2025-09-10T10:51'),
  isPickupRequired: false,
  pickupDate: dayjs('2025-09-10'),
  notes: '../fake-data/blob/hipster.txt',
  images: 'compressing Handmade',
  adminNotes: '../fake-data/blob/hipster.txt',
  processedDate: dayjs('2025-09-10T15:36'),
  createdDate: dayjs('2025-09-09T18:35'),
  modifiedDate: dayjs('2025-09-10T08:05'),
};

export const sampleWithNewData: NewReturnOrder = {
  returnNumber: 'Grocery Creek',
  returnDate: dayjs('2025-09-10T18:21'),
  reason: ReturnReason['CHANGED_MIND'],
  status: ReturnStatus['RECEIVED'],
  returnAmount: 93744,
  createdDate: dayjs('2025-09-10T14:16'),
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
