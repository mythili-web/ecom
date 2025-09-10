import dayjs from 'dayjs/esm';

import { IWishlist, NewWishlist } from './wishlist.model';

export const sampleWithRequiredData: IWishlist = {
  id: 32471,
  createdAt: dayjs('2025-09-10T16:19'),
};

export const sampleWithPartialData: IWishlist = {
  id: 10116,
  isPublic: true,
  createdAt: dayjs('2025-09-10T07:02'),
};

export const sampleWithFullData: IWishlist = {
  id: 11482,
  name: 'Central',
  isDefault: true,
  isPublic: false,
  createdAt: dayjs('2025-09-10T15:52'),
  updatedAt: dayjs('2025-09-09T23:51'),
};

export const sampleWithNewData: NewWishlist = {
  createdAt: dayjs('2025-09-10T14:17'),
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
