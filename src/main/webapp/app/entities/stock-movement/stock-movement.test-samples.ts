import dayjs from 'dayjs/esm';

import { MovementType } from 'app/entities/enumerations/movement-type.model';

import { IStockMovement, NewStockMovement } from './stock-movement.model';

export const sampleWithRequiredData: IStockMovement = {
  id: 44614,
  movementType: MovementType['STOCK_IN'],
  quantity: 71062,
  movementDate: dayjs('2025-09-10T00:55'),
  createdDate: dayjs('2025-09-10T16:33'),
};

export const sampleWithPartialData: IStockMovement = {
  id: 86281,
  movementType: MovementType['ADJUSTMENT'],
  quantity: 43583,
  movementDate: dayjs('2025-09-10T13:51'),
  createdDate: dayjs('2025-09-10T00:06'),
};

export const sampleWithFullData: IStockMovement = {
  id: 42624,
  movementType: MovementType['RETURN'],
  quantity: 19180,
  previousStock: 23420,
  currentStock: 60311,
  reason: 'back-end drive',
  referenceNumber: 'Generic systematic',
  movementDate: dayjs('2025-09-10T07:31'),
  notes: 'Designer invoice',
  createdDate: dayjs('2025-09-10T07:17'),
  modifiedDate: dayjs('2025-09-10T16:23'),
};

export const sampleWithNewData: NewStockMovement = {
  movementType: MovementType['EXPIRED'],
  quantity: 85873,
  movementDate: dayjs('2025-09-10T18:21'),
  createdDate: dayjs('2025-09-09T23:53'),
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
