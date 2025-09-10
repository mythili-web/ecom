import dayjs from 'dayjs/esm';

import { OtpType } from 'app/entities/enumerations/otp-type.model';
import { OtpPurpose } from 'app/entities/enumerations/otp-purpose.model';

import { IOtpVerification, NewOtpVerification } from './otp-verification.model';

export const sampleWithRequiredData: IOtpVerification = {
  id: 79413,
  identifier: 'Liberia website',
  otp: 'withdrawal',
  otpType: OtpType['WHATSAPP'],
  purpose: OtpPurpose['PHONE_VERIFICATION'],
  isUsed: true,
  generatedAt: dayjs('2025-09-09T21:56'),
  expiresAt: dayjs('2025-09-10T03:05'),
  createdDate: dayjs('2025-09-10T03:14'),
};

export const sampleWithPartialData: IOtpVerification = {
  id: 49289,
  identifier: 'transmit Small',
  otp: 'Hat levera',
  otpType: OtpType['WHATSAPP'],
  purpose: OtpPurpose['EMAIL_VERIFICATION'],
  isUsed: false,
  attemptsCount: 7036,
  maxAttempts: 7,
  generatedAt: dayjs('2025-09-10T04:54'),
  expiresAt: dayjs('2025-09-09T21:33'),
  verifiedAt: dayjs('2025-09-10T03:29'),
  ipAddress: 'Garden Frozen California',
  userAgent: 'open-source',
  createdDate: dayjs('2025-09-10T08:22'),
};

export const sampleWithFullData: IOtpVerification = {
  id: 85910,
  identifier: 'help-desk transmit',
  otp: 'repurpose',
  otpType: OtpType['VOICE_CALL'],
  purpose: OtpPurpose['LOGIN'],
  isUsed: true,
  attemptsCount: 37799,
  maxAttempts: 9,
  generatedAt: dayjs('2025-09-10T00:51'),
  expiresAt: dayjs('2025-09-10T05:30'),
  verifiedAt: dayjs('2025-09-10T15:44'),
  ipAddress: 'content-based',
  userAgent: 'customized Shirt',
  deviceFingerprint: 'logistical haptic',
  createdDate: dayjs('2025-09-10T02:11'),
  modifiedDate: dayjs('2025-09-09T22:48'),
};

export const sampleWithNewData: NewOtpVerification = {
  identifier: 'Supervisor',
  otp: 'Designer D',
  otpType: OtpType['EMAIL'],
  purpose: OtpPurpose['REGISTRATION'],
  isUsed: false,
  generatedAt: dayjs('2025-09-10T05:30'),
  expiresAt: dayjs('2025-09-10T05:28'),
  createdDate: dayjs('2025-09-10T00:24'),
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
