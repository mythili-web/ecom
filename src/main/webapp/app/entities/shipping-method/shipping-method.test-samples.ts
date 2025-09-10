import dayjs from 'dayjs/esm';

import { ServiceLevel } from 'app/entities/enumerations/service-level.model';

import { IShippingMethod, NewShippingMethod } from './shipping-method.model';

export const sampleWithRequiredData: IShippingMethod = {
  id: 46409,
  name: 'Colorado',
  code: 'International Enterp',
  isActive: false,
  serviceLevel: ServiceLevel['GROUND'],
};

export const sampleWithPartialData: IShippingMethod = {
  id: 17151,
  name: 'Cheese Tuna eco-centric',
  code: 'navigate',
  description: 'Handcrafted',
  signatureRequired: false,
  isActive: false,
  sortOrder: 71821,
  estimatedMaxDays: 36673,
  availableForCod: false,
  maxWeight: 23792,
  serviceLevel: ServiceLevel['EXPRESS'],
};

export const sampleWithFullData: IShippingMethod = {
  id: 60962,
  name: 'North Gloves strategic',
  code: 'Product Account',
  description: 'Pants Executive',
  carrier: 'bus',
  deliveryTime: 'mission-critical',
  trackingRequired: false,
  signatureRequired: false,
  insuranceAvailable: true,
  isActive: false,
  sortOrder: 62177,
  estimatedMinDays: 23424,
  estimatedMaxDays: 59860,
  isDefault: false,
  availableForCod: false,
  maxWeight: 7803,
  maxDimensions: 'Human',
  serviceLevel: ServiceLevel['GROUND'],
  createdAt: dayjs('2025-09-10T00:15'),
  updatedAt: dayjs('2025-09-10T09:24'),
};

export const sampleWithNewData: NewShippingMethod = {
  name: 'Assistant',
  code: 'cross-platform optic',
  isActive: true,
  serviceLevel: ServiceLevel['GROUND'],
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
