import dayjs from 'dayjs/esm';

import { IWishlistItem, NewWishlistItem } from './wishlist-item.model';

export const sampleWithRequiredData: IWishlistItem = {
  id: 4295,
  addedAt: dayjs('2025-09-10T06:15'),
};

export const sampleWithPartialData: IWishlistItem = {
  id: 29119,
  addedAt: dayjs('2025-09-10T09:37'),
};

export const sampleWithFullData: IWishlistItem = {
  id: 38402,
  addedAt: dayjs('2025-09-10T02:10'),
  priority: 68893,
  notes: 'deploy Sharable',
};

export const sampleWithNewData: NewWishlistItem = {
  addedAt: dayjs('2025-09-09T23:55'),
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
