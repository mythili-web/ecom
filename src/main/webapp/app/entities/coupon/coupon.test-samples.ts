import dayjs from 'dayjs/esm';

import { DiscountType } from 'app/entities/enumerations/discount-type.model';
import { CustomerType } from 'app/entities/enumerations/customer-type.model';

import { ICoupon, NewCoupon } from './coupon.model';

export const sampleWithRequiredData: ICoupon = {
  id: 12032,
  code: 'navigating SDR innovative',
  name: 'driver Quality-focused',
  discountType: DiscountType['FIXED_AMOUNT'],
  discountValue: 86667,
  startDate: dayjs('2025-09-10T05:48'),
  endDate: dayjs('2025-09-10T16:32'),
  isActive: false,
};

export const sampleWithPartialData: ICoupon = {
  id: 6689,
  code: 'mobile multi-byte',
  name: 'optimize Consultant monitor',
  discountType: DiscountType['PERCENTAGE'],
  discountValue: 53412,
  minimumAmount: 1062,
  usageLimit: 39334,
  usageCount: 83420,
  userUsageLimit: 70176,
  startDate: dayjs('2025-09-10T12:41'),
  endDate: dayjs('2025-09-10T10:26'),
  isActive: true,
  applicableProducts: 'Bacon Corporate innovative',
  excludedProducts: 'User-friendly',
  customerType: CustomerType['DISTRIBUTOR'],
  firstTimeOnly: false,
};

export const sampleWithFullData: ICoupon = {
  id: 32231,
  code: 'Corporate',
  name: 'Rustic',
  description: 'withdrawal',
  discountType: DiscountType['FIXED_AMOUNT'],
  discountValue: 57353,
  minimumAmount: 59162,
  maximumDiscount: 28186,
  usageLimit: 56059,
  usageCount: 85601,
  userUsageLimit: 22984,
  startDate: dayjs('2025-09-10T03:39'),
  endDate: dayjs('2025-09-10T09:37'),
  isActive: false,
  applicableProducts: 'target',
  applicableCategories: 'Centers',
  excludedProducts: 'Pizza',
  customerType: CustomerType['B2B'],
  firstTimeOnly: false,
  stackable: false,
};

export const sampleWithNewData: NewCoupon = {
  code: 'Idaho microchip',
  name: 'line Loan',
  discountType: DiscountType['BUY_X_GET_Y'],
  discountValue: 96221,
  startDate: dayjs('2025-09-10T02:50'),
  endDate: dayjs('2025-09-10T15:25'),
  isActive: false,
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
