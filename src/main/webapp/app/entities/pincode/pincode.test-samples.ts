import dayjs from 'dayjs/esm';

import { ServiceQuality } from 'app/entities/enumerations/service-quality.model';

import { IPincode, NewPincode } from './pincode.model';

export const sampleWithRequiredData: IPincode = {
  id: 15926,
  code: 'Wooden Rubber',
  isActive: true,
  deliveryAvailable: true,
  codAvailable: true,
  serviceLevel: ServiceQuality['STANDARD'],
  createdDate: dayjs('2025-09-09T20:21'),
};

export const sampleWithPartialData: IPincode = {
  id: 10545,
  code: 'Lebanon invoice invo',
  area: 'Cove',
  district: 'azure Orchestrator input',
  isActive: false,
  deliveryAvailable: false,
  expressDeliveryAvailable: false,
  codAvailable: true,
  standardDeliveryDays: 3,
  isUrban: true,
  serviceLevel: ServiceQuality['BASIC'],
  lastMilePartner: 'Networked Dinar',
  sameDayDeliveryCharge: 20118,
  codCharge: 61391,
  deliveryRestrictions: 'global',
  deliveryTimeSlots: 'Dynamic',
  securityDeposit: 84596,
  verificationRequired: false,
  averageDeliveryRating: 4,
  deliveryAttempts: 46159,
  rtoRate: 44,
  customerComplaintRate: 69,
  createdDate: dayjs('2025-09-10T06:25'),
};

export const sampleWithFullData: IPincode = {
  id: 17444,
  code: 'Small Dollar Berkshi',
  area: 'Trail',
  district: 'indigo',
  isActive: true,
  deliveryAvailable: false,
  expressDeliveryAvailable: false,
  sameDayDeliveryAvailable: true,
  codAvailable: false,
  standardDeliveryDays: 4,
  expressDeliveryDays: 2,
  sameDayDeliveryCutoff: 'Outdoors e',
  isUrban: false,
  serviceLevel: ServiceQuality['PREMIUM'],
  lastMilePartner: 'Salad',
  hubDistance: 16992,
  standardDeliveryCharge: 40101,
  expressDeliveryCharge: 50257,
  sameDayDeliveryCharge: 18635,
  freeDeliveryThreshold: 74925,
  codCharge: 15709,
  latitude: 47291,
  longitude: 38852,
  deliveryRestrictions: 'Serbian',
  specialInstructions: 'Bedfordshire Table',
  blacklistedCategories: 'Borders',
  holidayDelivery: true,
  weekendDelivery: false,
  deliveryTimeSlots: 'Cape users',
  highRiskArea: false,
  securityDeposit: 64064,
  verificationRequired: false,
  averageDeliveryRating: 4,
  deliveryAttempts: 84448,
  successfulDeliveries: 14546,
  rtoRate: 36,
  customerComplaintRate: 12,
  createdDate: dayjs('2025-09-10T08:30'),
  modifiedDate: dayjs('2025-09-10T16:30'),
};

export const sampleWithNewData: NewPincode = {
  code: 'systems extend',
  isActive: true,
  deliveryAvailable: true,
  codAvailable: true,
  serviceLevel: ServiceQuality['BASIC'],
  createdDate: dayjs('2025-09-10T11:37'),
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
