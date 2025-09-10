import dayjs from 'dayjs/esm';

import { GiftCardDeliveryMethod } from 'app/entities/enumerations/gift-card-delivery-method.model';

import { IGiftCard, NewGiftCard } from './gift-card.model';

export const sampleWithRequiredData: IGiftCard = {
  id: 81888,
  code: 'compress Avon Soft',
  balance: 87152,
  originalAmount: 1062,
  issuedDate: dayjs('2025-09-09T23:23'),
  isActive: false,
  deliveryMethod: GiftCardDeliveryMethod['SMS'],
};

export const sampleWithPartialData: IGiftCard = {
  id: 7464,
  code: 'Rand',
  balance: 71247,
  originalAmount: 13884,
  issuedDate: dayjs('2025-09-10T16:31'),
  activationDate: dayjs('2025-09-10T07:16'),
  isActive: true,
  recipientEmail: 'Frozen Configuration Central',
  recipientPhone: 'violet',
  deliveryMethod: GiftCardDeliveryMethod['PRINT_AT_HOME'],
  lastUsedAt: dayjs('2025-09-10T11:02'),
  pin: 'bleeding-e',
  isRedeemable: true,
  restrictedCategories: 'Handmade systems',
};

export const sampleWithFullData: IGiftCard = {
  id: 64463,
  code: 'Administrator bluetooth array',
  balance: 43636,
  originalAmount: 32837,
  issuedDate: dayjs('2025-09-10T01:42'),
  activationDate: dayjs('2025-09-09T22:40'),
  expiryDate: dayjs('2025-09-09'),
  isActive: true,
  recipientEmail: 'maroon',
  recipientName: 'bluetooth Shoes Island',
  recipientPhone: 'bus state monitor',
  message: 'Forward',
  purchaserEmail: 'Loan Credit',
  purchaserName: 'Franc',
  purchaserPhone: 'Forward real-time',
  deliveryMethod: GiftCardDeliveryMethod['PHYSICAL_MAIL'],
  scheduledDeliveryDate: dayjs('2025-09-10'),
  isDelivered: true,
  deliveredAt: dayjs('2025-09-09T20:36'),
  lastUsedAt: dayjs('2025-09-10T06:06'),
  usageCount: 7085,
  pin: 'Islands',
  isRedeemable: true,
  restrictedCategories: 'invoice',
  minimumOrderValue: 30060,
  createdAt: dayjs('2025-09-09T20:13'),
  updatedAt: dayjs('2025-09-10T05:48'),
};

export const sampleWithNewData: NewGiftCard = {
  code: 'fresh-thinking Automotive Buckinghamshire',
  balance: 79304,
  originalAmount: 22170,
  issuedDate: dayjs('2025-09-10T07:41'),
  isActive: false,
  deliveryMethod: GiftCardDeliveryMethod['IN_STORE_PICKUP'],
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
