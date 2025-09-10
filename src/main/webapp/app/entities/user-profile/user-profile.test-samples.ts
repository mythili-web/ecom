import dayjs from 'dayjs/esm';

import { Gender } from 'app/entities/enumerations/gender.model';
import { RegistrationSource } from 'app/entities/enumerations/registration-source.model';
import { AuthMethod } from 'app/entities/enumerations/auth-method.model';

import { IUserProfile, NewUserProfile } from './user-profile.model';

export const sampleWithRequiredData: IUserProfile = {
  id: 10373,
  createdDate: dayjs('2025-09-10T04:44'),
};

export const sampleWithPartialData: IUserProfile = {
  id: 82951,
  phoneNumber: 'Automated deposit',
  alternateEmail: 'Switzerland payment',
  dateOfBirth: dayjs('2025-09-09'),
  isPhoneVerified: true,
  timezone: 'Bacon',
  lastLoginAt: dayjs('2025-09-10T16:42'),
  primaryRole: 'Iowa Virgin District',
  accountLockedUntil: dayjs('2025-09-10T02:42'),
  twoFactorSecret: 'back-end firewall Sleek',
  createdDate: dayjs('2025-09-10T16:59'),
  modifiedDate: dayjs('2025-09-09T19:14'),
};

export const sampleWithFullData: IUserProfile = {
  id: 99432,
  phoneNumber: 'Hampshire online ove',
  alternateEmail: 'integrate Small withdrawal',
  dateOfBirth: dayjs('2025-09-10'),
  gender: Gender['MALE'],
  profilePicture: 'Personal',
  isEmailVerified: true,
  isPhoneVerified: false,
  preferredLanguage: 'e-business International Tokelau',
  timezone: 'Zealand',
  lastLoginAt: dayjs('2025-09-10T08:34'),
  isActive: false,
  primaryRole: 'Kansas',
  registrationSource: RegistrationSource['MOBILE_APP'],
  preferredAuthMethod: AuthMethod['SOCIAL_GOOGLE'],
  countryCode: 'GL',
  phoneCountryCode: 'compr',
  formattedPhoneNumber: 'Pennsylvania',
  phoneVerifiedAt: dayjs('2025-09-09T18:12'),
  emailVerifiedAt: dayjs('2025-09-09T21:59'),
  lastLoginMethod: AuthMethod['SOCIAL_GOOGLE'],
  failedLoginAttempts: 30748,
  accountLockedUntil: dayjs('2025-09-10T03:07'),
  twoFactorEnabled: false,
  twoFactorSecret: 'parse',
  backupCodes: 'Kenya',
  createdDate: dayjs('2025-09-10T18:02'),
  modifiedDate: dayjs('2025-09-10T05:25'),
};

export const sampleWithNewData: NewUserProfile = {
  createdDate: dayjs('2025-09-10T08:10'),
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
