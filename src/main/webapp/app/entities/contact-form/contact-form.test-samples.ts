import dayjs from 'dayjs/esm';

import { ContactType } from 'app/entities/enumerations/contact-type.model';
import { ContactStatus } from 'app/entities/enumerations/contact-status.model';
import { Priority } from 'app/entities/enumerations/priority.model';

import { IContactForm, NewContactForm } from './contact-form.model';

export const sampleWithRequiredData: IContactForm = {
  id: 64125,
  name: 'Grenada Borders',
  email: 'Lilla60@hotmail.com',
  subject: 'Sleek Avon',
  message: '../fake-data/blob/hipster.txt',
  type: ContactType['TECHNICAL_SUPPORT'],
  status: ContactStatus['ESCALATED'],
  submittedAt: dayjs('2025-09-09T23:45'),
  createdDate: dayjs('2025-09-10T02:15'),
};

export const sampleWithPartialData: IContactForm = {
  id: 58808,
  name: 'B2C',
  email: 'Verna.Bauch@hotmail.com',
  phone: '633.793.0871 x21944',
  subject: 'mission-critical',
  message: '../fake-data/blob/hipster.txt',
  type: ContactType['COMPLAINT'],
  status: ContactStatus['IN_PROGRESS'],
  priority: Priority['HIGH'],
  submittedAt: dayjs('2025-09-10T01:51'),
  respondedAt: dayjs('2025-09-09T23:32'),
  response: '../fake-data/blob/hipster.txt',
  userAgent: 'redundant',
  createdDate: dayjs('2025-09-10T00:02'),
  modifiedDate: dayjs('2025-09-10T11:52'),
};

export const sampleWithFullData: IContactForm = {
  id: 12290,
  name: 'schemas',
  email: 'Orville_Fadel@yahoo.com',
  phone: '(848) 271-4066 x6843',
  subject: 'mesh',
  message: '../fake-data/blob/hipster.txt',
  type: ContactType['FEEDBACK'],
  status: ContactStatus['NEW'],
  priority: Priority['LOW'],
  submittedAt: dayjs('2025-09-10T09:29'),
  respondedAt: dayjs('2025-09-10T12:05'),
  response: '../fake-data/blob/hipster.txt',
  ipAddress: 'Berkshire',
  userAgent: 'Product Account Avon',
  source: 'Pennsylvania',
  createdDate: dayjs('2025-09-09T19:41'),
  modifiedDate: dayjs('2025-09-10T10:36'),
};

export const sampleWithNewData: NewContactForm = {
  name: 'leverage Handmade Auto',
  email: 'Leone.Mertz40@gmail.com',
  subject: 'Frozen concept Awesome',
  message: '../fake-data/blob/hipster.txt',
  type: ContactType['ORDER_SUPPORT'],
  status: ContactStatus['IN_PROGRESS'],
  submittedAt: dayjs('2025-09-10T04:47'),
  createdDate: dayjs('2025-09-10T16:50'),
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
