import dayjs from 'dayjs/esm';

import { EntityType } from 'app/entities/enumerations/entity-type.model';

import { IStatusHistory, NewStatusHistory } from './status-history.model';

export const sampleWithRequiredData: IStatusHistory = {
  id: 74089,
  entityType: EntityType['RETURN_ORDER'],
  newStatus: 'Uganda Avon Metal',
  changedAt: dayjs('2025-09-10T16:23'),
  createdDate: dayjs('2025-09-10T04:50'),
};

export const sampleWithPartialData: IStatusHistory = {
  id: 74254,
  entityType: EntityType['PRODUCT'],
  previousStatus: 'Nakfa CSS',
  newStatus: 'Handmade Designer payment',
  changedAt: dayjs('2025-09-10T12:48'),
  createdDate: dayjs('2025-09-10T12:04'),
  modifiedDate: dayjs('2025-09-10T15:24'),
};

export const sampleWithFullData: IStatusHistory = {
  id: 41475,
  entityType: EntityType['VENDOR'],
  previousStatus: 'redefine up',
  newStatus: 'Towels calculate',
  changedAt: dayjs('2025-09-10T16:33'),
  reason: 'Program Reunion Jewelery',
  notes: '../fake-data/blob/hipster.txt',
  createdDate: dayjs('2025-09-09T21:59'),
  modifiedDate: dayjs('2025-09-10T02:22'),
};

export const sampleWithNewData: NewStatusHistory = {
  entityType: EntityType['PRODUCT'],
  newStatus: 'International payment parsing',
  changedAt: dayjs('2025-09-09T19:41'),
  createdDate: dayjs('2025-09-09T20:46'),
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
