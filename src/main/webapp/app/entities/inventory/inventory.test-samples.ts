import dayjs from 'dayjs/esm';

import { IInventory, NewInventory } from './inventory.model';

export const sampleWithRequiredData: IInventory = {
  id: 70625,
  sku: 'Island',
  quantity: 84577,
  createdDate: dayjs('2025-09-09T19:20'),
};

export const sampleWithPartialData: IInventory = {
  id: 15109,
  sku: 'bypass Grocery reinvent',
  quantity: 54448,
  reservedQuantity: 13458,
  availableQuantity: 58777,
  reorderLevel: 17115,
  lastSoldAt: dayjs('2025-09-09T23:16'),
  location: 'Streamlined',
  createdDate: dayjs('2025-09-09T20:41'),
  modifiedDate: dayjs('2025-09-09T19:39'),
};

export const sampleWithFullData: IInventory = {
  id: 14184,
  sku: 'Berkshire Yuan Cotton',
  quantity: 49798,
  reservedQuantity: 41113,
  availableQuantity: 66627,
  reorderLevel: 96993,
  maxStockLevel: 48610,
  lastRestockedAt: dayjs('2025-09-09T21:23'),
  lastSoldAt: dayjs('2025-09-10T13:17'),
  location: 'Rustic Tennessee',
  batchNumber: 'Specialist invoice',
  expiryDate: dayjs('2025-09-09'),
  costPrice: 57882,
  createdDate: dayjs('2025-09-09T23:14'),
  modifiedDate: dayjs('2025-09-09T20:40'),
};

export const sampleWithNewData: NewInventory = {
  sku: 'Architect',
  quantity: 58158,
  createdDate: dayjs('2025-09-09T18:41'),
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
