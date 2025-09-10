import dayjs from 'dayjs/esm';

import { ICouponUsage, NewCouponUsage } from './coupon-usage.model';

export const sampleWithRequiredData: ICouponUsage = {
  id: 71578,
  usageDate: dayjs('2025-09-09T23:36'),
  discountAmount: 56428,
  orderAmount: 44387,
};

export const sampleWithPartialData: ICouponUsage = {
  id: 54191,
  usageDate: dayjs('2025-09-09T22:36'),
  discountAmount: 163,
  orderAmount: 12135,
};

export const sampleWithFullData: ICouponUsage = {
  id: 80675,
  usageDate: dayjs('2025-09-10T01:02'),
  discountAmount: 43476,
  orderAmount: 18643,
};

export const sampleWithNewData: NewCouponUsage = {
  usageDate: dayjs('2025-09-09T20:27'),
  discountAmount: 31679,
  orderAmount: 98885,
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
