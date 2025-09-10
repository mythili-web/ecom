import dayjs from 'dayjs/esm';

import { AdjustmentType } from 'app/entities/enumerations/adjustment-type.model';
import { AdjustmentScope } from 'app/entities/enumerations/adjustment-scope.model';

import { IOrderAdjustment, NewOrderAdjustment } from './order-adjustment.model';

export const sampleWithRequiredData: IOrderAdjustment = {
  id: 33620,
  adjustmentType: AdjustmentType['MEMBERSHIP_DISCOUNT'],
  name: 'Orchestrator red',
  amount: 92065,
  isPercentage: false,
  adjustmentScope: AdjustmentScope['SHIPPING_LEVEL'],
  isActive: false,
  createdDate: dayjs('2025-09-09T22:34'),
};

export const sampleWithPartialData: IOrderAdjustment = {
  id: 39287,
  adjustmentType: AdjustmentType['CONVENIENCE_FEE'],
  name: 'Buckinghamshire copying didactic',
  amount: 73718,
  isPercentage: true,
  adjustmentScope: AdjustmentScope['SHIPPING_LEVEL'],
  priority: 14922,
  isActive: false,
  isAutoApplied: false,
  maxUsageCount: 74524,
  currentUsageCount: 55513,
  maximumDiscountAmount: 466,
  approvedAt: dayjs('2025-09-10T13:48'),
  createdDate: dayjs('2025-09-10T16:07'),
};

export const sampleWithFullData: IOrderAdjustment = {
  id: 43944,
  adjustmentType: AdjustmentType['MEMBERSHIP_DISCOUNT'],
  name: 'Clothing Comoros',
  description: 'Pound Fish Haiti',
  amount: 38909,
  percentage: 87,
  isPercentage: false,
  adjustmentScope: AdjustmentScope['TAX_LEVEL'],
  priority: 77748,
  isActive: true,
  isAutoApplied: false,
  conditions: 'copy',
  maxUsageCount: 74251,
  currentUsageCount: 80441,
  applicableUserTypes: 'Right-sized Salad',
  minimumOrderValue: 24092,
  maximumDiscountAmount: 96256,
  startDate: dayjs('2025-09-10T10:32'),
  endDate: dayjs('2025-09-10T08:17'),
  approvedAt: dayjs('2025-09-10T08:30'),
  createdDate: dayjs('2025-09-09T23:25'),
  modifiedDate: dayjs('2025-09-09T23:57'),
};

export const sampleWithNewData: NewOrderAdjustment = {
  adjustmentType: AdjustmentType['PROCESSING_FEE'],
  name: 'Fort calculating open-source',
  amount: 46906,
  isPercentage: false,
  adjustmentScope: AdjustmentScope['TOTAL_LEVEL'],
  isActive: false,
  createdDate: dayjs('2025-09-10T01:27'),
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
