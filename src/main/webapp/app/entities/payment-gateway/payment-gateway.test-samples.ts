import dayjs from 'dayjs/esm';

import { IPaymentGateway, NewPaymentGateway } from './payment-gateway.model';

export const sampleWithRequiredData: IPaymentGateway = {
  id: 90745,
  name: 'Card Refined visualize',
  code: 'Place Micronesia Cheese',
  isActive: false,
  createdDate: dayjs('2025-09-10T08:16'),
};

export const sampleWithPartialData: IPaymentGateway = {
  id: 91483,
  name: 'quantifying',
  code: 'Clothing leading-edge',
  description: 'Via cross-platform Handmade',
  isActive: false,
  supportedCountries: 'Executive Berkshire',
  logoUrl: 'Awesome',
  testMode: true,
  sortOrder: 95059,
  globalFees: 'Tactics Division',
  requiresSsl: true,
  supportEmail: 'Malawi',
  supportPhone: 'Tasty Sharable',
  createdDate: dayjs('2025-09-10T01:53'),
};

export const sampleWithFullData: IPaymentGateway = {
  id: 73897,
  name: 'Idaho Account',
  code: 'wireless Mills',
  description: 'Chicken Loan',
  isActive: true,
  supportedCurrencies: 'integrate',
  supportedCountries: 'Engineer Pants Pennsylvania',
  logoUrl: 'connect solution-oriented Soap',
  websiteUrl: 'e-markets Cotton transmitting',
  apiVersion: 'Keyboard District',
  testMode: true,
  configuration: 'Maryland transmitting',
  processingTime: 'Jersey Integration Chief',
  sortOrder: 85681,
  globalFees: 'Analyst',
  requiresSsl: true,
  webhookUrl: 'Wooden',
  supportEmail: 'Computer',
  supportPhone: 'blue',
  createdDate: dayjs('2025-09-10T02:34'),
  modifiedDate: dayjs('2025-09-10T07:42'),
};

export const sampleWithNewData: NewPaymentGateway = {
  name: 'override',
  code: 'cross-platform',
  isActive: true,
  createdDate: dayjs('2025-09-10T14:37'),
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
