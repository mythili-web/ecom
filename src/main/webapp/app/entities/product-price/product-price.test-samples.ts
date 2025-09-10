import dayjs from 'dayjs/esm';

import { PriceType } from 'app/entities/enumerations/price-type.model';

import { IProductPrice, NewProductPrice } from './product-price.model';

export const sampleWithRequiredData: IProductPrice = {
  id: 97826,
  basePrice: 17384,
  currency: 'tra',
  isActive: true,
  priceType: PriceType['REGULAR'],
  createdDate: dayjs('2025-09-10T08:49'),
};

export const sampleWithPartialData: IProductPrice = {
  id: 18872,
  basePrice: 71873,
  currency: 'Ark',
  isActive: false,
  startDate: dayjs('2025-09-10T13:40'),
  endDate: dayjs('2025-09-10T11:58'),
  priceType: PriceType['REGIONAL_DISCOUNT'],
  minimumQuantity: 26578,
  createdDate: dayjs('2025-09-09T18:22'),
};

export const sampleWithFullData: IProductPrice = {
  id: 244,
  basePrice: 70634,
  salePrice: 23110,
  currency: 'mon',
  isActive: true,
  startDate: dayjs('2025-09-09T18:31'),
  endDate: dayjs('2025-09-10T06:59'),
  priceType: PriceType['WHOLESALE'],
  minimumQuantity: 84467,
  maximumQuantity: 3383,
  createdDate: dayjs('2025-09-09T21:56'),
  modifiedDate: dayjs('2025-09-10T00:34'),
};

export const sampleWithNewData: NewProductPrice = {
  basePrice: 75025,
  currency: 'Mou',
  isActive: false,
  priceType: PriceType['REGIONAL_DISCOUNT'],
  createdDate: dayjs('2025-09-10T17:20'),
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
