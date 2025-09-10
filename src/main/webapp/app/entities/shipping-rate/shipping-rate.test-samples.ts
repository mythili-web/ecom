import dayjs from 'dayjs/esm';

import { IShippingRate, NewShippingRate } from './shipping-rate.model';

export const sampleWithRequiredData: IShippingRate = {
  id: 66222,
  rate: 93660,
  isActive: false,
};

export const sampleWithPartialData: IShippingRate = {
  id: 94796,
  minOrderValue: 60653,
  rate: 47578,
  fuelSurcharge: 5,
  isActive: true,
  conditions: 'monitor PCI',
  validUntil: dayjs('2025-09-10'),
  createdAt: dayjs('2025-09-10T11:57'),
};

export const sampleWithFullData: IShippingRate = {
  id: 66572,
  minWeight: 73760,
  maxWeight: 795,
  minOrderValue: 39472,
  maxOrderValue: 97424,
  rate: 97284,
  freeShippingThreshold: 47932,
  additionalItemRate: 74006,
  handlingFee: 79324,
  fuelSurcharge: 1,
  isActive: true,
  priority: 38868,
  conditions: 'driver Rue Streamlined',
  validFrom: dayjs('2025-09-10'),
  validUntil: dayjs('2025-09-10'),
  createdAt: dayjs('2025-09-09T23:45'),
};

export const sampleWithNewData: NewShippingRate = {
  rate: 83170,
  isActive: true,
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
