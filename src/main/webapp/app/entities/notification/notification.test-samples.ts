import dayjs from 'dayjs/esm';

import { NotificationType } from 'app/entities/enumerations/notification-type.model';
import { NotificationChannel } from 'app/entities/enumerations/notification-channel.model';
import { RecipientType } from 'app/entities/enumerations/recipient-type.model';
import { NotificationStatus } from 'app/entities/enumerations/notification-status.model';

import { INotification, NewNotification } from './notification.model';

export const sampleWithRequiredData: INotification = {
  id: 30621,
  type: NotificationType['ORDER_CONFIRMATION'],
  channel: NotificationChannel['SMS'],
  recipientType: RecipientType['ADMIN'],
  title: 'bluetooth Practical',
  message: '../fake-data/blob/hipster.txt',
  status: NotificationStatus['READ'],
};

export const sampleWithPartialData: INotification = {
  id: 36914,
  type: NotificationType['SYSTEM_ALERT'],
  channel: NotificationChannel['PUSH'],
  recipientType: RecipientType['USER'],
  title: 'Swedish',
  message: '../fake-data/blob/hipster.txt',
  status: NotificationStatus['PENDING'],
  sentAt: dayjs('2025-09-10T11:01'),
};

export const sampleWithFullData: INotification = {
  id: 41614,
  type: NotificationType['PROMOTIONAL'],
  channel: NotificationChannel['IN_APP'],
  recipientType: RecipientType['ADMIN'],
  title: 'Buckinghamshire',
  message: '../fake-data/blob/hipster.txt',
  data: 'Web next-generation Oro',
  status: NotificationStatus['READ'],
  scheduledAt: dayjs('2025-09-10T15:01'),
  sentAt: dayjs('2025-09-10T14:12'),
  readAt: dayjs('2025-09-10T06:57'),
  retryCount: 18987,
  errorMessage: 'Gorgeous Savings',
};

export const sampleWithNewData: NewNotification = {
  type: NotificationType['DELIVERY_CONFIRMATION'],
  channel: NotificationChannel['WHATSAPP'],
  recipientType: RecipientType['SYSTEM'],
  title: 'cyan',
  message: '../fake-data/blob/hipster.txt',
  status: NotificationStatus['DELIVERED'],
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
