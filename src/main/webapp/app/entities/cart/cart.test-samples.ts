import dayjs from 'dayjs/esm';

import { CartStatus } from 'app/entities/enumerations/cart-status.model';

import { ICart, NewCart } from './cart.model';

export const sampleWithRequiredData: ICart = {
  id: 50053,
  sessionId: 'Forward Music input',
  createdAt: dayjs('2025-09-10T02:58'),
};

export const sampleWithPartialData: ICart = {
  id: 46460,
  sessionId: 'empower Specialist Wooden',
  createdAt: dayjs('2025-09-10T13:43'),
  updatedAt: dayjs('2025-09-09T22:28'),
  expiresAt: dayjs('2025-09-10T10:12'),
  totalAmount: 80537,
  currency: 'Clo',
};

export const sampleWithFullData: ICart = {
  id: 49574,
  sessionId: 'functionalities withdrawal azure',
  createdAt: dayjs('2025-09-10T05:55'),
  updatedAt: dayjs('2025-09-09T23:30'),
  expiresAt: dayjs('2025-09-09T19:01'),
  totalItems: 61654,
  totalAmount: 70187,
  currency: 'dep',
  status: CartStatus['CONVERTED'],
};

export const sampleWithNewData: NewCart = {
  sessionId: 'Mobility Station Landing',
  createdAt: dayjs('2025-09-10T08:42'),
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
