import dayjs from 'dayjs/esm';

import { CategoryType } from 'app/entities/enumerations/category-type.model';
import { StatusType } from 'app/entities/enumerations/status-type.model';

import { ICategory, NewCategory } from './category.model';

export const sampleWithRequiredData: ICategory = {
  id: 2529,
  name: 'Namibia Sausages',
  slug: 'Clothing navigate gold',
  isActive: true,
  categoryType: CategoryType['FEATURED_CATEGORY'],
  createdDate: dayjs('2025-09-10T09:38'),
};

export const sampleWithPartialData: ICategory = {
  id: 25578,
  name: 'SDD Accounts Computer',
  description: 'interface',
  slug: 'Mexico pixel syndicate',
  image: 'Group indexing Kong',
  isActive: true,
  sortOrder: 65410,
  level: 41658,
  categoryType: CategoryType['DIGITAL_CATEGORY'],
  createdDate: dayjs('2025-09-10T14:44'),
  modifiedDate: dayjs('2025-09-10T08:26'),
};

export const sampleWithFullData: ICategory = {
  id: 62439,
  name: 'Music',
  description: 'parse',
  slug: 'compressing Pizza',
  image: 'Agent monitor optimal',
  icon: 'initiative',
  isActive: true,
  sortOrder: 96166,
  metaTitle: 'back Tanzanian Investment',
  metaDescription: 'Account Ouguiya Plastic',
  metaKeywords: 'matrix',
  level: 71215,
  path: 'Electronics',
  categoryType: CategoryType['FEATURED_CATEGORY'],
  status: StatusType['PENDING'],
  createdDate: dayjs('2025-09-10T15:18'),
  modifiedDate: dayjs('2025-09-10T11:03'),
};

export const sampleWithNewData: NewCategory = {
  name: 'Table',
  slug: 'mesh',
  isActive: true,
  categoryType: CategoryType['SERVICE_CATEGORY'],
  createdDate: dayjs('2025-09-09T23:17'),
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
