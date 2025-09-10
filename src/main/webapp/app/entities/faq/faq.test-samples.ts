import { IFAQ, NewFAQ } from './faq.model';

export const sampleWithRequiredData: IFAQ = {
  id: 18843,
  question: 'quantify',
  answer: '../fake-data/blob/hipster.txt',
  isActive: false,
};

export const sampleWithPartialData: IFAQ = {
  id: 65924,
  question: 'back Plastic',
  answer: '../fake-data/blob/hipster.txt',
  isActive: false,
  helpfulCount: 3504,
};

export const sampleWithFullData: IFAQ = {
  id: 16060,
  question: 'connecting Shirt Incredible',
  answer: '../fake-data/blob/hipster.txt',
  category: 'Berkshire Syrian Connecticut',
  tags: 'up blue transmitting',
  isActive: true,
  viewCount: 84701,
  helpfulCount: 18870,
  sortOrder: 92389,
  language: 'discr',
};

export const sampleWithNewData: NewFAQ = {
  question: 'Serbia generate navigating',
  answer: '../fake-data/blob/hipster.txt',
  isActive: false,
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
