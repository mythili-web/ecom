import dayjs from 'dayjs/esm';

import { IState, NewState } from './state.model';

export const sampleWithRequiredData: IState = {
  id: 97627,
  name: 'Games microchip',
  code: 'Pants tran',
  isActive: false,
  createdDate: dayjs('2025-09-10T11:28'),
};

export const sampleWithPartialData: IState = {
  id: 1376,
  name: 'Architect',
  code: 'generate',
  isActive: true,
  createdDate: dayjs('2025-09-10T06:56'),
};

export const sampleWithFullData: IState = {
  id: 49962,
  name: 'sticky e-services web-readiness',
  code: 'Group with',
  isActive: true,
  createdDate: dayjs('2025-09-10T06:39'),
  modifiedDate: dayjs('2025-09-10T07:47'),
};

export const sampleWithNewData: NewState = {
  name: 'Small redefine',
  code: 'Buckingham',
  isActive: true,
  createdDate: dayjs('2025-09-09T20:34'),
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
