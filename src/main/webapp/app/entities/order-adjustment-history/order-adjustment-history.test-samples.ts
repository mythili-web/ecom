import dayjs from 'dayjs/esm';

import { IOrderAdjustmentHistory, NewOrderAdjustmentHistory } from './order-adjustment-history.model';

export const sampleWithRequiredData: IOrderAdjustmentHistory = {
  id: 49451,
  originalAmount: 5060,
  adjustedAmount: 53175,
  adjustmentValue: 91526,
  appliedAt: dayjs('2025-09-09T22:09'),
  createdDate: dayjs('2025-09-10T10:30'),
};

export const sampleWithPartialData: IOrderAdjustmentHistory = {
  id: 40723,
  originalAmount: 53222,
  adjustedAmount: 12825,
  adjustmentValue: 5746,
  appliedAt: dayjs('2025-09-10T08:48'),
  reversedAt: dayjs('2025-09-09T23:56'),
  reversalReason: 'Tome Steel Vermont',
  createdDate: dayjs('2025-09-09T19:25'),
};

export const sampleWithFullData: IOrderAdjustmentHistory = {
  id: 62070,
  originalAmount: 21496,
  adjustedAmount: 56714,
  adjustmentValue: 44470,
  calculationDetails: 'XML',
  appliedAt: dayjs('2025-09-10T05:53'),
  reason: '24/365',
  isReversed: false,
  reversedAt: dayjs('2025-09-10T03:05'),
  reversalReason: 'invoice utilize',
  createdDate: dayjs('2025-09-10T04:32'),
  modifiedDate: dayjs('2025-09-10T01:46'),
};

export const sampleWithNewData: NewOrderAdjustmentHistory = {
  originalAmount: 22355,
  adjustedAmount: 74595,
  adjustmentValue: 16771,
  appliedAt: dayjs('2025-09-10T14:14'),
  createdDate: dayjs('2025-09-10T14:41'),
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
