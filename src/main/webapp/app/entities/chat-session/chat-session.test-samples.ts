import dayjs from 'dayjs/esm';

import { ChatStatus } from 'app/entities/enumerations/chat-status.model';
import { ChatSource } from 'app/entities/enumerations/chat-source.model';

import { IChatSession, NewChatSession } from './chat-session.model';

export const sampleWithRequiredData: IChatSession = {
  id: 13793,
  sessionId: 'Mobility',
  sessionStatus: ChatStatus['QUEUED'],
  startTime: dayjs('2025-09-10T02:53'),
  isProactive: false,
  source: ChatSource['MOBILE_APP'],
  isActive: true,
  createdDate: dayjs('2025-09-10T19:01'),
};

export const sampleWithPartialData: IChatSession = {
  id: 21432,
  sessionId: 'cross-platform Forward turquoise',
  sessionStatus: ChatStatus['TIMEOUT'],
  startTime: dayjs('2025-09-10T18:36'),
  responseTime: 90533,
  customerSatisfactionRating: 2,
  tags: 'Cambridgeshire cross-platform action-items',
  transferCount: 84921,
  transferReason: 'Buckinghamshire',
  isProactive: true,
  source: ChatSource['SOCIAL_MEDIA'],
  ipAddress: 'enable navigating',
  userAgent: 'Developer front-end',
  language: 'District',
  isActive: true,
  createdDate: dayjs('2025-09-09T20:02'),
  updatedDate: dayjs('2025-09-09T23:44'),
};

export const sampleWithFullData: IChatSession = {
  id: 6210,
  sessionId: 'SSL Future bleeding-edge',
  sessionStatus: ChatStatus['TIMEOUT'],
  startTime: dayjs('2025-09-09T23:21'),
  endTime: dayjs('2025-09-09T22:21'),
  waitTime: 94126,
  responseTime: 57594,
  customerSatisfactionRating: 4,
  chatTranscript: 'Loan Light Salad',
  tags: 'Checking',
  transferCount: 47913,
  transferReason: 'Cambridgeshire blue Louisiana',
  isProactive: false,
  source: ChatSource['SOCIAL_MEDIA'],
  ipAddress: 'New e-markets North',
  userAgent: 'structure cutting-edge',
  referrerUrl: 'Intelligent',
  geoLocationId: 80556,
  language: 'workforce ',
  isActive: true,
  createdDate: dayjs('2025-09-10T04:14'),
  updatedDate: dayjs('2025-09-10T15:31'),
};

export const sampleWithNewData: NewChatSession = {
  sessionId: 'Coordinator Rubber Identity',
  sessionStatus: ChatStatus['ENDED'],
  startTime: dayjs('2025-09-10T18:53'),
  isProactive: false,
  source: ChatSource['MOBILE_APP'],
  isActive: false,
  createdDate: dayjs('2025-09-10T06:42'),
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
