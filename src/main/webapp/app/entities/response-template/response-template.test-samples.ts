import dayjs from 'dayjs/esm';

import { TemplateType } from 'app/entities/enumerations/template-type.model';
import { SupportCategory } from 'app/entities/enumerations/support-category.model';

import { IResponseTemplate, NewResponseTemplate } from './response-template.model';

export const sampleWithRequiredData: IResponseTemplate = {
  id: 69061,
  templateName: 'Generic',
  content: 'Borders multi-tasking',
  templateType: TemplateType['CHAT_RESPONSE'],
  category: SupportCategory['ORDER_ISSUE'],
  isPublic: true,
  isActive: false,
  createdDate: dayjs('2025-09-10T00:15'),
};

export const sampleWithPartialData: IResponseTemplate = {
  id: 96204,
  templateName: 'Shoes',
  content: 'Steel New Functionality',
  templateType: TemplateType['CLOSING_TEMPLATE'],
  category: SupportCategory['COMPLAINT'],
  language: 'dynamic Be',
  isPublic: false,
  lastUsedDate: dayjs('2025-09-09T21:59'),
  isActive: true,
  createdDate: dayjs('2025-09-10T01:01'),
};

export const sampleWithFullData: IResponseTemplate = {
  id: 20523,
  templateName: 'generation',
  subject: 'Investment',
  content: 'Soap',
  templateType: TemplateType['SMS_RESPONSE'],
  category: SupportCategory['PAYMENT_PROBLEM'],
  language: 'Serbia Hat',
  isPublic: true,
  usageCount: 30209,
  lastUsedDate: dayjs('2025-09-10T11:33'),
  tags: 'Kids models Automotive',
  variables: 'Vanuatu withdrawal',
  isActive: false,
  createdDate: dayjs('2025-09-10T02:24'),
  updatedDate: dayjs('2025-09-10T14:09'),
};

export const sampleWithNewData: NewResponseTemplate = {
  templateName: 'Generic USB XSS',
  content: 'Streamlined parsing Incredible',
  templateType: TemplateType['FOLLOW_UP_TEMPLATE'],
  category: SupportCategory['ORDER_ISSUE'],
  isPublic: false,
  isActive: false,
  createdDate: dayjs('2025-09-10T04:27'),
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
