import dayjs from 'dayjs/esm';

import { AuthMethod } from 'app/entities/enumerations/auth-method.model';

import { ICountry, NewCountry } from './country.model';

export const sampleWithRequiredData: ICountry = {
  id: 4746,
  name: 'SCSI Configuration deposit',
  code: 'Tun',
  phoneCode: 'niche',
  currency: 'e-t',
  timezone: 'deposit',
  dateFormat: 'Progressive Martinique',
  isActive: false,
  primaryAuthMethod: AuthMethod['SOCIAL_APPLE'],
  requirePhoneVerification: true,
  requireEmailVerification: false,
  allowSocialLogin: true,
  createdDate: dayjs('2025-09-10T04:30'),
};

export const sampleWithPartialData: ICountry = {
  id: 45227,
  name: 'deposit Buckinghamshire',
  code: 'Fan',
  phoneCode: 'orche',
  currency: 'Out',
  timezone: 'middleware streamline',
  dateFormat: 'Pizza invoice green',
  isActive: true,
  supportedLanguages: 'panel bandwidth',
  taxRate: 8890,
  primaryAuthMethod: AuthMethod['SOCIAL_GOOGLE'],
  phoneNumberFormat: 'Re-contextualized',
  requirePhoneVerification: true,
  requireEmailVerification: true,
  allowSocialLogin: false,
  supportedSocialProviders: 'override',
  createdDate: dayjs('2025-09-10T05:34'),
  modifiedDate: dayjs('2025-09-10T03:49'),
};

export const sampleWithFullData: ICountry = {
  id: 53614,
  name: 'Ergonomic RSS',
  code: 'Rub',
  phoneCode: 'matri',
  currency: 'Han',
  timezone: 'eyeballs Intuitive application',
  dateFormat: 'Chief transmit',
  isActive: false,
  supportedPaymentGateways: 'scale',
  supportedLanguages: 'Oregon supply-chains Security',
  taxRate: 41286,
  primaryAuthMethod: AuthMethod['TWO_FACTOR'],
  secondaryAuthMethod: AuthMethod['SOCIAL_FACEBOOK'],
  phoneNumberFormat: 'Harbors Vietnam Run',
  requirePhoneVerification: true,
  requireEmailVerification: false,
  allowSocialLogin: true,
  supportedSocialProviders: 'Mountain',
  otpLength: 8,
  otpExpiryMinutes: 27,
  createdDate: dayjs('2025-09-10T04:14'),
  modifiedDate: dayjs('2025-09-10T04:52'),
};

export const sampleWithNewData: NewCountry = {
  name: 'payment',
  code: 'Boo',
  phoneCode: 'seize',
  currency: 'uti',
  timezone: 'Pula Shirt',
  dateFormat: 'bypass Lead Strategist',
  isActive: true,
  primaryAuthMethod: AuthMethod['USERNAME'],
  requirePhoneVerification: false,
  requireEmailVerification: true,
  allowSocialLogin: false,
  createdDate: dayjs('2025-09-10T04:07'),
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
