import dayjs from 'dayjs/esm';

import { ConfigDataType } from 'app/entities/enumerations/config-data-type.model';

import { IAppConfiguration, NewAppConfiguration } from './app-configuration.model';

export const sampleWithRequiredData: IAppConfiguration = {
  id: 62152,
  key: 'Soap',
  value: '../fake-data/blob/hipster.txt',
  dataType: ConfigDataType['TEXT'],
  createdDate: dayjs('2025-09-09T23:36'),
};

export const sampleWithPartialData: IAppConfiguration = {
  id: 75850,
  key: 'quantifying interfaces',
  value: '../fake-data/blob/hipster.txt',
  isPublic: false,
  dataType: ConfigDataType['STRING'],
  createdDate: dayjs('2025-09-10T01:52'),
};

export const sampleWithFullData: IAppConfiguration = {
  id: 24887,
  key: 'Chief',
  value: '../fake-data/blob/hipster.txt',
  description: 'Kids Buckinghamshire innovative',
  category: 'auxiliary',
  isPublic: true,
  dataType: ConfigDataType['JSON'],
  validation: 'Car Security',
  defaultValue: 'copying',
  createdDate: dayjs('2025-09-10T08:36'),
  modifiedDate: dayjs('2025-09-10T09:09'),
};

export const sampleWithNewData: NewAppConfiguration = {
  key: 'productize Avon Handmade',
  value: '../fake-data/blob/hipster.txt',
  dataType: ConfigDataType['DECIMAL'],
  createdDate: dayjs('2025-09-09T20:09'),
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
