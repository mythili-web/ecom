import dayjs from 'dayjs/esm';

import { ShipmentStatus } from 'app/entities/enumerations/shipment-status.model';

import { IShipment, NewShipment } from './shipment.model';

export const sampleWithRequiredData: IShipment = {
  id: 17812,
  status: ShipmentStatus['DAMAGED'],
};

export const sampleWithPartialData: IShipment = {
  id: 46802,
  carrier: 'Forward coherent',
  carrierService: 'Movies multi-byte',
  status: ShipmentStatus['LABEL_CREATED'],
  estimatedDeliveryDate: dayjs('2025-09-10'),
  actualDeliveryDate: dayjs('2025-09-09'),
  weight: 6953,
  dimensions: 'Communications cohesive withdrawal',
  insuranceValue: 9401,
  pickupLocation: 'Mouse',
  deliveryLocation: 'feed',
  deliveredTo: 'utilize Shoal',
  failureReason: 'brand portals functionalities',
  returnToSender: true,
  notes: '../fake-data/blob/hipster.txt',
  createdAt: dayjs('2025-09-10T05:19'),
};

export const sampleWithFullData: IShipment = {
  id: 81225,
  trackingNumber: 'Kansas Account front-end',
  carrier: 'teal',
  carrierService: 'program bypass software',
  status: ShipmentStatus['LOST'],
  shippedDate: dayjs('2025-09-10T08:52'),
  estimatedDeliveryDate: dayjs('2025-09-10'),
  actualDeliveryDate: dayjs('2025-09-09'),
  weight: 72704,
  dimensions: 'Team-oriented area',
  packageCount: 30156,
  shippingCost: 88300,
  insuranceValue: 7136,
  codAmount: 42366,
  deliveryInstructions: 'expedite Barbuda Quality',
  pickupLocation: 'superstructure Buckinghamshire withdrawal',
  deliveryLocation: 'Savings Steel Principal',
  deliveredTo: 'Paradigm',
  deliverySignature: 'interface Cambridgeshire Loan',
  failureReason: 'brand',
  returnToSender: false,
  notes: '../fake-data/blob/hipster.txt',
  createdAt: dayjs('2025-09-10T13:53'),
  updatedAt: dayjs('2025-09-09T20:03'),
};

export const sampleWithNewData: NewShipment = {
  status: ShipmentStatus['DAMAGED'],
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
