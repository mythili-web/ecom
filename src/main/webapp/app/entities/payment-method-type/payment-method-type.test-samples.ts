import dayjs from 'dayjs/esm';

import { IPaymentMethodType, NewPaymentMethodType } from './payment-method-type.model';

export const sampleWithRequiredData: IPaymentMethodType = {
  id: 27086,
  code: 'Legacy',
  name: 'Steel quantify Rubber',
  displayName: 'integrate copy',
  isDigital: false,
  isActive: true,
};

export const sampleWithPartialData: IPaymentMethodType = {
  id: 83705,
  code: 'Buckinghamshire Legacy Metal',
  name: 'Loan Account Bike',
  displayName: 'Handmade',
  description: 'Pound',
  isDigital: false,
  isInstant: false,
  iconUrl: 'index',
  isActive: true,
  processingTime: 'Forks redundant',
  fees: 'compressing Bedfordshire',
  popularity: 70,
  sortOrder: 89913,
  createdAt: dayjs('2025-09-10T04:43'),
  updatedAt: dayjs('2025-09-10T14:16'),
};

export const sampleWithFullData: IPaymentMethodType = {
  id: 30920,
  code: 'Berkshire Investor orchid',
  name: 'Tools',
  displayName: 'Associate array',
  description: 'New',
  isDigital: false,
  requiresKyc: false,
  isInstant: true,
  logoUrl: 'Illinois Strategist Grass-roots',
  iconUrl: 'quantify',
  isActive: false,
  supportedCurrencies: 'innovate Berkshire',
  minimumAmount: 47601,
  maximumAmount: 66282,
  processingTime: 'Open-source orange Berkshire',
  fees: 'Fresh',
  popularity: 51,
  ageRestriction: 67801,
  sortOrder: 46351,
  createdAt: dayjs('2025-09-10T13:03'),
  updatedAt: dayjs('2025-09-10T04:52'),
};

export const sampleWithNewData: NewPaymentMethodType = {
  code: 'Generic capability optimize',
  name: 'sky',
  displayName: 'best-of-breed Bedfordshire Small',
  isDigital: true,
  isActive: false,
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
