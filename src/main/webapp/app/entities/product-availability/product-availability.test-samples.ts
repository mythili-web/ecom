import dayjs from 'dayjs/esm';

import { IProductAvailability, NewProductAvailability } from './product-availability.model';

export const sampleWithRequiredData: IProductAvailability = {
  id: 22008,
  isAvailable: true,
  createdDate: dayjs('2025-09-10T02:10'),
};

export const sampleWithPartialData: IProductAvailability = {
  id: 12045,
  isAvailable: false,
  isShippingAllowed: true,
  isCodAllowed: false,
  freeShippingThreshold: 50240,
  customDuty: 25,
  createdDate: dayjs('2025-09-09T23:05'),
  modifiedDate: dayjs('2025-09-10T11:46'),
};

export const sampleWithFullData: IProductAvailability = {
  id: 94541,
  isAvailable: false,
  availableFromDate: dayjs('2025-09-10T05:05'),
  availableToDate: dayjs('2025-09-10T00:24'),
  isShippingAllowed: true,
  isCodAllowed: false,
  deliveryTime: 46454,
  shippingCost: 41263,
  freeShippingThreshold: 50852,
  taxRate: 61,
  customDuty: 53,
  importRestrictions: 'Incredible Steel',
  createdDate: dayjs('2025-09-10T10:40'),
  modifiedDate: dayjs('2025-09-10T00:07'),
};

export const sampleWithNewData: NewProductAvailability = {
  isAvailable: false,
  createdDate: dayjs('2025-09-10T06:09'),
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
