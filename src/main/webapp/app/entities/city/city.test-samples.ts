import dayjs from 'dayjs/esm';

import { ICity, NewCity } from './city.model';

export const sampleWithRequiredData: ICity = {
  id: 79135,
  name: 'up multi-byte',
  isActive: false,
  createdDate: dayjs('2025-09-10T17:42'),
};

export const sampleWithPartialData: ICity = {
  id: 62664,
  name: 'EXE',
  isActive: false,
  deliveryAvailable: true,
  codAvailable: false,
  createdDate: dayjs('2025-09-09T19:20'),
  modifiedDate: dayjs('2025-09-09T18:38'),
};

export const sampleWithFullData: ICity = {
  id: 35476,
  name: 'Product Health',
  code: 'District',
  isActive: false,
  deliveryAvailable: false,
  codAvailable: false,
  createdDate: dayjs('2025-09-10T15:21'),
  modifiedDate: dayjs('2025-09-10T05:28'),
};

export const sampleWithNewData: NewCity = {
  name: 'Associate',
  isActive: false,
  createdDate: dayjs('2025-09-10T04:47'),
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
