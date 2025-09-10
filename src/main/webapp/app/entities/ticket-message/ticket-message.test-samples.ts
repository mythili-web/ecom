import dayjs from 'dayjs/esm';

import { MessageType } from 'app/entities/enumerations/message-type.model';
import { SenderType } from 'app/entities/enumerations/sender-type.model';

import { ITicketMessage, NewTicketMessage } from './ticket-message.model';

export const sampleWithRequiredData: ITicketMessage = {
  id: 61206,
  messageText: 'invoice Hollow Tasty',
  messageType: MessageType['RESOLUTION_NOTE'],
  senderType: SenderType['AGENT'],
  isInternal: false,
  readByCustomer: true,
  readByAgent: true,
  isEdited: true,
  createdDate: dayjs('2025-09-10T09:16'),
  isActive: true,
};

export const sampleWithPartialData: ITicketMessage = {
  id: 31247,
  messageText: 'synthesizing Buckinghamshire Riyal',
  messageType: MessageType['RESOLUTION_NOTE'],
  senderType: SenderType['SYSTEM'],
  isInternal: false,
  readByCustomer: false,
  readByAgent: false,
  isEdited: true,
  createdDate: dayjs('2025-09-09T19:10'),
  isActive: true,
};

export const sampleWithFullData: ITicketMessage = {
  id: 68408,
  messageText: 'facilitate engage collaborative',
  messageType: MessageType['ATTACHMENT'],
  senderType: SenderType['SYSTEM'],
  senderName: 'Fantastic user-centric next',
  isInternal: false,
  attachments: 'Alabama Towels digital',
  readByCustomer: true,
  readByAgent: false,
  readDate: dayjs('2025-09-10T15:22'),
  isEdited: true,
  editedDate: dayjs('2025-09-10T12:45'),
  createdDate: dayjs('2025-09-10T11:14'),
  isActive: false,
};

export const sampleWithNewData: NewTicketMessage = {
  messageText: 'quantify grey virtual',
  messageType: MessageType['RESOLUTION_NOTE'],
  senderType: SenderType['SYSTEM'],
  isInternal: true,
  readByCustomer: false,
  readByAgent: false,
  isEdited: true,
  createdDate: dayjs('2025-09-10T10:15'),
  isActive: true,
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
