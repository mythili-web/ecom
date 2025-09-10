import dayjs from 'dayjs/esm';

import { IProductVariant, NewProductVariant } from './product-variant.model';

export const sampleWithRequiredData: IProductVariant = {
  id: 19831,
  sku: 'Shirt reboot',
  price: 17226,
  isActive: false,
  createdDate: dayjs('2025-09-10T03:22'),
};

export const sampleWithPartialData: IProductVariant = {
  id: 80268,
  sku: 'Mobility integrate',
  price: 50497,
  discountPrice: 57953,
  isActive: false,
  createdDate: dayjs('2025-09-10T10:40'),
  modifiedDate: dayjs('2025-09-10T08:56'),
};

export const sampleWithFullData: IProductVariant = {
  id: 49219,
  sku: 'frame Cross-platform Jewelery',
  price: 48105,
  discountPrice: 59238,
  stockQuantity: 12558,
  isActive: true,
  variantValues: 'Pre-emptive Buckinghamshire',
  createdDate: dayjs('2025-09-10T13:46'),
  modifiedDate: dayjs('2025-09-10T10:50'),
};

export const sampleWithNewData: NewProductVariant = {
  sku: 'withdrawal',
  price: 52189,
  isActive: false,
  createdDate: dayjs('2025-09-10T03:36'),
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
