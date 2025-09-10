import dayjs from 'dayjs/esm';

import { AttributeType } from 'app/entities/enumerations/attribute-type.model';

import { IProductAttribute, NewProductAttribute } from './product-attribute.model';

export const sampleWithRequiredData: IProductAttribute = {
  id: 66308,
  name: 'Keyboard Wooden British',
  value: 'Trafficway Factors',
  type: AttributeType['MATERIAL'],
  createdDate: dayjs('2025-09-10T09:24'),
};

export const sampleWithPartialData: IProductAttribute = {
  id: 68503,
  name: 'Crest Engineer rich',
  value: 'Dakota Operations Wooden',
  type: AttributeType['BRAND'],
  sortOrder: 61321,
  createdDate: dayjs('2025-09-10T11:30'),
  modifiedDate: dayjs('2025-09-10T04:21'),
};

export const sampleWithFullData: IProductAttribute = {
  id: 196,
  name: 'Pines indexing',
  value: 'Awesome drive applications',
  type: AttributeType['COLOR'],
  isSearchable: true,
  isFilterable: true,
  sortOrder: 7685,
  createdDate: dayjs('2025-09-10T09:17'),
  modifiedDate: dayjs('2025-09-10T17:08'),
};

export const sampleWithNewData: NewProductAttribute = {
  name: 'Squares Village Health',
  value: 'Security Fresh',
  type: AttributeType['MATERIAL'],
  createdDate: dayjs('2025-09-10T07:11'),
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
