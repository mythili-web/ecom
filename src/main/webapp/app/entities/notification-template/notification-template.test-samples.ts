import { NotificationType } from 'app/entities/enumerations/notification-type.model';
import { NotificationChannel } from 'app/entities/enumerations/notification-channel.model';

import { INotificationTemplate, NewNotificationTemplate } from './notification-template.model';

export const sampleWithRequiredData: INotificationTemplate = {
  id: 95866,
  name: 'Directives Loan',
  type: NotificationType['SYSTEM_ALERT'],
  channel: NotificationChannel['SMS'],
  content: '../fake-data/blob/hipster.txt',
  isActive: true,
};

export const sampleWithPartialData: INotificationTemplate = {
  id: 2283,
  name: 'Strategist Stand-alone Table',
  type: NotificationType['SHIPPING_UPDATE'],
  channel: NotificationChannel['IN_APP'],
  content: '../fake-data/blob/hipster.txt',
  variables: 'calculate',
  isActive: false,
};

export const sampleWithFullData: INotificationTemplate = {
  id: 52837,
  name: 'Brooks Flat Regional',
  type: NotificationType['SHIPPING_UPDATE'],
  channel: NotificationChannel['EMAIL'],
  subject: 'Congolese hacking',
  content: '../fake-data/blob/hipster.txt',
  variables: 'haptic Home',
  isActive: false,
  language: 'JBOD ',
};

export const sampleWithNewData: NewNotificationTemplate = {
  name: 'brand Handcrafted',
  type: NotificationType['PAYMENT_SUCCESS'],
  channel: NotificationChannel['EMAIL'],
  content: '../fake-data/blob/hipster.txt',
  isActive: false,
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
