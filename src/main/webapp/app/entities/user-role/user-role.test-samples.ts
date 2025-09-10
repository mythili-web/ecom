import dayjs from 'dayjs/esm';

import { AssignmentSource } from 'app/entities/enumerations/assignment-source.model';

import { IUserRole, NewUserRole } from './user-role.model';

export const sampleWithRequiredData: IUserRole = {
  id: 43156,
  assignedAt: dayjs('2025-09-10T02:46'),
  isActive: false,
  createdDate: dayjs('2025-09-10T14:52'),
};

export const sampleWithPartialData: IUserRole = {
  id: 48814,
  assignedAt: dayjs('2025-09-10T02:56'),
  isActive: false,
  expiresAt: dayjs('2025-09-09T23:17'),
  suspendedAt: dayjs('2025-09-10T03:24'),
  suspensionReason: 'Iowa 1080p',
  notes: 'function SAS Bulgarian',
  revokedAt: dayjs('2025-09-09T21:29'),
  revocationReason: 'Division Industrial',
  createdDate: dayjs('2025-09-10T15:01'),
  modifiedDate: dayjs('2025-09-10T12:36'),
};

export const sampleWithFullData: IUserRole = {
  id: 50029,
  assignedAt: dayjs('2025-09-10T06:30'),
  isActive: true,
  priority: 5,
  expiresAt: dayjs('2025-09-10T09:23'),
  suspendedAt: dayjs('2025-09-10T11:13'),
  suspensionReason: 'heuristic',
  notes: 'Regional Credit Reactive',
  source: AssignmentSource['AUTO_ASSIGNED'],
  approvedAt: dayjs('2025-09-09T22:23'),
  revokedAt: dayjs('2025-09-10T15:37'),
  revocationReason: 'capacitor',
  metadata: 'Account leverage Islands',
  createdDate: dayjs('2025-09-10T05:47'),
  modifiedDate: dayjs('2025-09-10T12:34'),
};

export const sampleWithNewData: NewUserRole = {
  assignedAt: dayjs('2025-09-10T07:46'),
  isActive: true,
  createdDate: dayjs('2025-09-10T00:42'),
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
