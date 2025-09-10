import dayjs from 'dayjs/esm';

import { ICartItem, NewCartItem } from './cart-item.model';

export const sampleWithRequiredData: ICartItem = {
  id: 44067,
  quantity: 2441,
  unitPrice: 44748,
  totalPrice: 53483,
  addedAt: dayjs('2025-09-10T12:49'),
};

export const sampleWithPartialData: ICartItem = {
  id: 78154,
  quantity: 2042,
  unitPrice: 47026,
  totalPrice: 42715,
  addedAt: dayjs('2025-09-10T12:55'),
};

export const sampleWithFullData: ICartItem = {
  id: 34491,
  quantity: 98313,
  unitPrice: 55722,
  totalPrice: 24570,
  addedAt: dayjs('2025-09-10T11:30'),
  variantInfo: 'Account turn-key Loan',
};

export const sampleWithNewData: NewCartItem = {
  quantity: 55355,
  unitPrice: 71531,
  totalPrice: 88013,
  addedAt: dayjs('2025-09-10T02:12'),
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
