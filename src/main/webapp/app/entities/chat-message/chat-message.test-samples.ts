import dayjs from 'dayjs/esm';

import { SenderType } from 'app/entities/enumerations/sender-type.model';

import { IChatMessage, NewChatMessage } from './chat-message.model';

export const sampleWithRequiredData: IChatMessage = {
  id: 16788,
  messageText: 'mobile',
  senderType: SenderType['CUSTOMER'],
  messageTime: dayjs('2025-09-10T02:54'),
  isRead: true,
  isSystemMessage: false,
  isActive: true,
};

export const sampleWithPartialData: IChatMessage = {
  id: 42929,
  messageText: 'payment synthesizing Pants',
  senderType: SenderType['AGENT'],
  senderName: 'Account disintermediate Fantastic',
  messageTime: dayjs('2025-09-10T02:02'),
  isRead: false,
  readTime: dayjs('2025-09-09T22:47'),
  isSystemMessage: false,
  isActive: true,
};

export const sampleWithFullData: IChatMessage = {
  id: 2958,
  messageText: 'International Account Data',
  senderType: SenderType['MANAGER'],
  senderName: 'e-services Lead',
  messageTime: dayjs('2025-09-09T20:40'),
  isRead: true,
  readTime: dayjs('2025-09-10T18:29'),
  attachments: 'bandwidth',
  isSystemMessage: true,
  messageSequence: 36569,
  isActive: true,
};

export const sampleWithNewData: NewChatMessage = {
  messageText: 'strategize wireless',
  senderType: SenderType['CUSTOMER'],
  messageTime: dayjs('2025-09-10T08:11'),
  isRead: false,
  isSystemMessage: true,
  isActive: true,
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
