import dayjs from 'dayjs/esm';

import { ISecurityLevel, NewSecurityLevel } from './security-level.model';

export const sampleWithRequiredData: ISecurityLevel = {
  id: 85842,
  code: 'Home open-source bac',
  name: 'International',
  isActive: false,
};

export const sampleWithPartialData: ISecurityLevel = {
  id: 82684,
  code: 'PNG Tasty Regional',
  name: 'hacking',
  description: 'override executive calculating',
  riskScore: 83,
  isActive: true,
  createdAt: dayjs('2025-09-10T12:32'),
  updatedAt: dayjs('2025-09-10T12:20'),
};

export const sampleWithFullData: ISecurityLevel = {
  id: 62135,
  code: 'Incredible',
  name: 'turn-key panel Infrastructure',
  description: 'Arkansas Account Greenland',
  requirementsList: 'Persevering e-business',
  riskScore: 59,
  isActive: true,
  sortOrder: 21735,
  createdAt: dayjs('2025-09-10T02:47'),
  updatedAt: dayjs('2025-09-10T18:17'),
};

export const sampleWithNewData: NewSecurityLevel = {
  code: 'Mouse uniform Concre',
  name: 'copy process',
  isActive: true,
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
