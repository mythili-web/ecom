import dayjs from 'dayjs/esm';

import { IProductMediaVariant, NewProductMediaVariant } from './product-media-variant.model';

export const sampleWithRequiredData: IProductMediaVariant = {
  id: 80981,
  variantAttributeValues: 'Customer',
  createdDate: dayjs('2025-09-10T12:11'),
};

export const sampleWithPartialData: IProductMediaVariant = {
  id: 81848,
  variantAttributeValues: 'bluetooth',
  isMain: false,
  createdDate: dayjs('2025-09-09T20:23'),
};

export const sampleWithFullData: IProductMediaVariant = {
  id: 2720,
  variantAttributeValues: 'implement Kentucky Table',
  isMain: false,
  sortOrder: 10033,
  createdDate: dayjs('2025-09-09T23:55'),
  modifiedDate: dayjs('2025-09-10T04:47'),
};

export const sampleWithNewData: NewProductMediaVariant = {
  variantAttributeValues: 'Account Balboa',
  createdDate: dayjs('2025-09-09T20:20'),
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
