import dayjs from 'dayjs/esm';

import { GiftCardTransactionType } from 'app/entities/enumerations/gift-card-transaction-type.model';

import { IGiftCardTransaction, NewGiftCardTransaction } from './gift-card-transaction.model';

export const sampleWithRequiredData: IGiftCardTransaction = {
  id: 26769,
  transactionType: GiftCardTransactionType['PURCHASE'],
  amount: 35836,
  balanceAfter: 17232,
  transactionDate: dayjs('2025-09-09T22:48'),
};

export const sampleWithPartialData: IGiftCardTransaction = {
  id: 3616,
  transactionType: GiftCardTransactionType['PURCHASE'],
  amount: 37757,
  balanceAfter: 40441,
  transactionDate: dayjs('2025-09-10T02:47'),
  referenceNumber: 'International',
  notes: 'copying',
  isReversed: false,
  reversedAt: dayjs('2025-09-10T12:27'),
  authorizationCode: 'Mongolia',
};

export const sampleWithFullData: IGiftCardTransaction = {
  id: 18739,
  transactionType: GiftCardTransactionType['REFUND'],
  amount: 51889,
  balanceAfter: 82632,
  transactionDate: dayjs('2025-09-10T13:22'),
  description: 'ROI',
  referenceNumber: 'Multi-lateral',
  notes: 'JBOD',
  reversalReason: 'bypass mobile asynchronous',
  isReversed: true,
  reversedAt: dayjs('2025-09-09T20:08'),
  authorizationCode: 'convergence',
  merchantReference: 'Handmade value-added SQL',
};

export const sampleWithNewData: NewGiftCardTransaction = {
  transactionType: GiftCardTransactionType['REDEMPTION'],
  amount: 85728,
  balanceAfter: 12581,
  transactionDate: dayjs('2025-09-10T02:32'),
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
