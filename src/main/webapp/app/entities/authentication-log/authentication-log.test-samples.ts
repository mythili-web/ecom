import dayjs from 'dayjs/esm';

import { AuthMethod } from 'app/entities/enumerations/auth-method.model';
import { AuthStatus } from 'app/entities/enumerations/auth-status.model';

import { IAuthenticationLog, NewAuthenticationLog } from './authentication-log.model';

export const sampleWithRequiredData: IAuthenticationLog = {
  id: 24678,
  username: 'Metal',
  authMethod: AuthMethod['SOCIAL_FACEBOOK'],
  status: AuthStatus['FAILED'],
  attemptedAt: dayjs('2025-09-10T10:33'),
  isSuccessful: true,
  createdDate: dayjs('2025-09-10T16:10'),
};

export const sampleWithPartialData: IAuthenticationLog = {
  id: 21345,
  username: 'network recontextualize',
  authMethod: AuthMethod['SOCIAL_FACEBOOK'],
  status: AuthStatus['RATE_LIMITED'],
  userAgent: 'microchip Indiana',
  failureReason: 'portal',
  sessionId: 'TCP deposit Auto',
  attemptedAt: dayjs('2025-09-09T23:18'),
  completedAt: dayjs('2025-09-09T20:11'),
  isSuccessful: true,
  riskScore: 64,
  createdDate: dayjs('2025-09-10T01:53'),
  modifiedDate: dayjs('2025-09-10T17:27'),
};

export const sampleWithFullData: IAuthenticationLog = {
  id: 48771,
  username: 'Solutions',
  authMethod: AuthMethod['PHONE'],
  provider: 'withdrawal solution card',
  status: AuthStatus['EXPIRED'],
  ipAddress: 'hacking',
  userAgent: 'magnetic Customizable Computers',
  location: 'pink Plastic Account',
  deviceInfo: 'encryption Savings',
  failureReason: 'Loan',
  sessionId: 'ubiquitous invoice',
  attemptedAt: dayjs('2025-09-09T18:54'),
  completedAt: dayjs('2025-09-10T10:42'),
  isSuccessful: true,
  twoFactorUsed: false,
  riskScore: 58,
  createdDate: dayjs('2025-09-10T02:00'),
  modifiedDate: dayjs('2025-09-10T07:34'),
};

export const sampleWithNewData: NewAuthenticationLog = {
  username: 'Jewelery auxiliary niches',
  authMethod: AuthMethod['SOCIAL_APPLE'],
  status: AuthStatus['SUCCESS'],
  attemptedAt: dayjs('2025-09-09T22:48'),
  isSuccessful: true,
  createdDate: dayjs('2025-09-10T01:00'),
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
