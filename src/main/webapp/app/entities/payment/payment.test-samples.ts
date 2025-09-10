import dayjs from 'dayjs/esm';

import { PaymentStatus } from 'app/entities/enumerations/payment-status.model';

import { IPayment, NewPayment } from './payment.model';

export const sampleWithRequiredData: IPayment = {
  id: 47537,
  gatewayTransactionId: 'connect RSS eco-centric',
  amount: 63797,
  currency: 'Hum',
  status: PaymentStatus['PENDING'],
  paymentDate: dayjs('2025-09-10T07:54'),
  createdDate: dayjs('2025-09-10T15:08'),
};

export const sampleWithPartialData: IPayment = {
  id: 59959,
  gatewayTransactionId: 'Myanmar Dynamic Tunnel',
  amount: 64978,
  currency: 'Lek',
  status: PaymentStatus['REFUNDED'],
  paymentDate: dayjs('2025-09-09T20:34'),
  gatewayResponse: '../fake-data/blob/hipster.txt',
  failureReason: 'synthesizing',
  refundDate: dayjs('2025-09-10T12:33'),
  regionCode: 'payment Ta',
  deviceType: 'hack',
  paymentMetadata: 'Sleek',
  riskScore: 9,
  fraudFlags: 'Shoes',
  createdDate: dayjs('2025-09-10T11:32'),
  modifiedDate: dayjs('2025-09-09T23:12'),
};

export const sampleWithFullData: IPayment = {
  id: 21479,
  gatewayTransactionId: 'Communications deposit',
  amount: 72191,
  currency: 'Chi',
  status: PaymentStatus['FAILED'],
  paymentDate: dayjs('2025-09-10T06:20'),
  gatewayResponse: '../fake-data/blob/hipster.txt',
  failureReason: 'Fundamental mindshare Synergized',
  refundAmount: 38201,
  refundDate: dayjs('2025-09-10T10:59'),
  processingFee: 97254,
  netAmount: 68023,
  regionCode: 'Dollar azu',
  customerIpAddress: 'FTP Market foreground',
  deviceType: 'clicks-and-mortar',
  paymentMetadata: 'loyalty 5th markets',
  riskScore: 66,
  fraudFlags: 'Franc bandwidth',
  verificationLevel: 'Pants Estate',
  createdDate: dayjs('2025-09-10T16:36'),
  modifiedDate: dayjs('2025-09-09T20:10'),
};

export const sampleWithNewData: NewPayment = {
  gatewayTransactionId: 'generate systems',
  amount: 2422,
  currency: 'opt',
  status: PaymentStatus['REFUNDED'],
  paymentDate: dayjs('2025-09-10T08:59'),
  createdDate: dayjs('2025-09-10T01:15'),
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
