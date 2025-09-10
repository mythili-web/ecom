import dayjs from 'dayjs/esm';

import { IRegionalInventory, NewRegionalInventory } from './regional-inventory.model';

export const sampleWithRequiredData: IRegionalInventory = {
  id: 57749,
  sku: 'application Litas Fish',
  quantity: 31655,
  isActive: true,
};

export const sampleWithPartialData: IRegionalInventory = {
  id: 76625,
  sku: 'Toys',
  quantity: 43471,
  availableQuantity: 17626,
  inTransitQuantity: 24517,
  reorderLevel: 56827,
  maxStockLevel: 54367,
  safetyStock: 20900,
  batchNumber: 'Sausages Optional Optimized',
  isActive: false,
};

export const sampleWithFullData: IRegionalInventory = {
  id: 50112,
  sku: 'Virtual Valley invoice',
  quantity: 4190,
  reservedQuantity: 71705,
  availableQuantity: 97611,
  inTransitQuantity: 93505,
  reorderLevel: 22256,
  maxStockLevel: 33032,
  safetyStock: 37139,
  leadTime: 33010,
  lastRestockedAt: dayjs('2025-09-10T06:53'),
  lastSoldAt: dayjs('2025-09-10T08:51'),
  warehouseCode: 'integrated redundant',
  binLocation: 'digital tolerance',
  batchNumber: 'Sharable Cambridgeshire',
  expiryDate: dayjs('2025-09-10'),
  costPrice: 73847,
  supplierLeadTime: 54460,
  isActive: false,
};

export const sampleWithNewData: NewRegionalInventory = {
  sku: 'Compatible multi-byte',
  quantity: 30618,
  isActive: false,
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
