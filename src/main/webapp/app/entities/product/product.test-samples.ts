import dayjs from 'dayjs/esm';

import { StockStatus } from 'app/entities/enumerations/stock-status.model';
import { ProductVisibility } from 'app/entities/enumerations/product-visibility.model';

import { IProduct, NewProduct } from './product.model';

export const sampleWithRequiredData: IProduct = {
  id: 77672,
  name: 'Customer-focused',
  sku: 'cross-platform Unbranded deposit',
  price: 49054,
  isActive: false,
  createdDate: dayjs('2025-09-10T08:35'),
};

export const sampleWithPartialData: IProduct = {
  id: 22675,
  name: 'Customer',
  description: '../fake-data/blob/hipster.txt',
  sku: 'Plastic Incredible Agent',
  price: 67547,
  discountPrice: 26721,
  dimensions: 'array Gabon',
  isActive: true,
  isVirtual: true,
  allowBackorder: true,
  trackQuantity: true,
  minimumQuantity: 36945,
  maximumQuantity: 33840,
  stockStatus: StockStatus['IN_STOCK'],
  visibility: ProductVisibility['CATALOG_ONLY'],
  metaDescription: 'Marketing Intelligent structure',
  tags: 'sensor',
  averageRating: 2,
  createdDate: dayjs('2025-09-10T02:38'),
};

export const sampleWithFullData: IProduct = {
  id: 30260,
  name: 'architectures enhance',
  description: '../fake-data/blob/hipster.txt',
  shortDescription: 'bricks-and-clicks transmitter',
  sku: 'out-of-the-box',
  barcode: 'Franc',
  price: 72215,
  discountPrice: 71191,
  weight: 59465,
  dimensions: 'Pound copy Account',
  isActive: false,
  isFeatured: true,
  isDigital: false,
  isVirtual: true,
  allowBackorder: false,
  trackQuantity: false,
  minimumQuantity: 68114,
  maximumQuantity: 37410,
  stockStatus: StockStatus['LOW_STOCK'],
  visibility: ProductVisibility['PRIVATE'],
  metaTitle: 'system harness Clothing',
  metaDescription: 'monetize',
  metaKeywords: 'Plains Towels',
  tags: 'program green Dobra',
  averageRating: 2,
  totalReviews: 4721,
  totalSales: 90094,
  createdDate: dayjs('2025-09-10T02:34'),
  modifiedDate: dayjs('2025-09-10T08:39'),
};

export const sampleWithNewData: NewProduct = {
  name: 'Adaptive Pants B2C',
  sku: 'portal',
  price: 19912,
  isActive: true,
  createdDate: dayjs('2025-09-10T14:39'),
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
