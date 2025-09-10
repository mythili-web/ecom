import dayjs from 'dayjs/esm';

import { IPaymentCategory, NewPaymentCategory } from './payment-category.model';

export const sampleWithRequiredData: IPaymentCategory = {
  id: 41443,
  code: 'local Islands,',
  name: 'parsing',
  displayName: 'efficient Rial',
  isActive: false,
};

export const sampleWithPartialData: IPaymentCategory = {
  id: 95442,
  code: 'Account pricing',
  name: 'compressing',
  displayName: 'Iraq static Intranet',
  color: 'sky blue',
  isActive: false,
  sortOrder: 1130,
  createdAt: dayjs('2025-09-10T02:04'),
  updatedAt: dayjs('2025-09-10T17:33'),
};

export const sampleWithFullData: IPaymentCategory = {
  id: 95286,
  code: 'Cheese',
  name: 'Assistant Concrete Washington',
  displayName: 'black transition',
  description: 'dedicated',
  icon: 'Mews Synchronised',
  color: 'salmon',
  isActive: false,
  sortOrder: 63329,
  isPopular: true,
  regionSpecific: false,
  supportedRegions: 'Tennessee program Steel',
  createdAt: dayjs('2025-09-09T19:43'),
  updatedAt: dayjs('2025-09-10T16:38'),
};

export const sampleWithNewData: NewPaymentCategory = {
  code: 'Plastic Soap dynamic',
  name: 'eyeballs',
  displayName: 'platforms Knoll',
  isActive: true,
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
