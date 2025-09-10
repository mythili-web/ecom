import dayjs from 'dayjs/esm';

import { RoleCategory } from 'app/entities/enumerations/role-category.model';

import { IRole, NewRole } from './role.model';

export const sampleWithRequiredData: IRole = {
  id: 56879,
  code: 'Knolls Loan portals',
  name: 'indexing Specialist Center',
  displayName: 'Pizza',
  category: RoleCategory['FINANCE'],
  isActive: true,
  createdDate: dayjs('2025-09-10T04:41'),
};

export const sampleWithPartialData: IRole = {
  id: 81463,
  code: 'revolutionary IB Garden',
  name: 'West',
  displayName: 'Bedfordshire',
  description: 'Granite',
  category: RoleCategory['BUSINESS'],
  level: 1,
  isActive: false,
  restrictions: 'structure feed Palau',
  validityPeriod: 35870,
  canBeRevoked: true,
  createdDate: dayjs('2025-09-10T01:26'),
  modifiedDate: dayjs('2025-09-10T06:36'),
};

export const sampleWithFullData: IRole = {
  id: 22047,
  code: 'panel Kroon',
  name: 'Sleek',
  displayName: 'Frozen service-desk Washington',
  description: 'AGP brand',
  category: RoleCategory['SUPPORT'],
  level: 4,
  isActive: false,
  isDefault: false,
  requiresApproval: true,
  permissions: 'invoice',
  restrictions: 'Kwacha Accounts',
  validityPeriod: 15404,
  maxUsers: 55998,
  currentUsers: 30928,
  canBeRevoked: true,
  revokeReason: 'Dynamic optical Bacon',
  createdDate: dayjs('2025-09-10T17:21'),
  modifiedDate: dayjs('2025-09-10T08:04'),
};

export const sampleWithNewData: NewRole = {
  code: 'Korean',
  name: 'Agent',
  displayName: 'pixel Rubber',
  category: RoleCategory['SYSTEM'],
  isActive: false,
  createdDate: dayjs('2025-09-10T10:39'),
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
