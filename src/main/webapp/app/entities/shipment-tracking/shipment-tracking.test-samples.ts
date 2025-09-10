import dayjs from 'dayjs/esm';

import { ShipmentStatus } from 'app/entities/enumerations/shipment-status.model';

import { IShipmentTracking, NewShipmentTracking } from './shipment-tracking.model';

export const sampleWithRequiredData: IShipmentTracking = {
  id: 99103,
  status: ShipmentStatus['PENDING'],
  timestamp: dayjs('2025-09-10T11:32'),
};

export const sampleWithPartialData: IShipmentTracking = {
  id: 70521,
  status: ShipmentStatus['LOST'],
  timestamp: dayjs('2025-09-10T02:15'),
  description: 'navigate Hawaii Bahamas',
  isPublic: true,
  facilityName: 'models Gloves heuristic',
  nextExpectedUpdate: dayjs('2025-09-09T21:45'),
  deliveryException: false,
  exceptionReason: 'leading-edge',
};

export const sampleWithFullData: IShipmentTracking = {
  id: 43983,
  status: ShipmentStatus['RETURNED_TO_SENDER'],
  location: 'world-class',
  timestamp: dayjs('2025-09-10T10:11'),
  description: 'National background Kiribati',
  isPublic: false,
  carrierCode: 'Loan Point',
  facilityName: 'THX',
  nextExpectedUpdate: dayjs('2025-09-09T21:19'),
  deliveryException: true,
  exceptionReason: 'alliance deposit ubiquitous',
};

export const sampleWithNewData: NewShipmentTracking = {
  status: ShipmentStatus['EXCEPTION'],
  timestamp: dayjs('2025-09-10T13:15'),
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
