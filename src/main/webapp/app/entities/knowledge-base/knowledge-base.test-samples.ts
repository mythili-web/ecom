import dayjs from 'dayjs/esm';

import { KBCategory } from 'app/entities/enumerations/kb-category.model';
import { KBDifficulty } from 'app/entities/enumerations/kb-difficulty.model';
import { ReviewStatus } from 'app/entities/enumerations/review-status.model';

import { IKnowledgeBase, NewKnowledgeBase } from './knowledge-base.model';

export const sampleWithRequiredData: IKnowledgeBase = {
  id: 7141,
  title: 'Account',
  content: 'calculating Facilitator deposit',
  category: KBCategory['PROCEDURE'],
  difficulty: KBDifficulty['BEGINNER'],
  isPublic: true,
  isPinned: true,
  isFeatured: false,
  reviewStatus: ReviewStatus['ARCHIVED'],
  createdDate: dayjs('2025-09-10T15:11'),
  isActive: false,
};

export const sampleWithPartialData: IKnowledgeBase = {
  id: 4885,
  title: 'Grocery',
  content: 'Forward Unbranded Solutions',
  category: KBCategory['PRODUCT_GUIDE'],
  subCategory: 'Dollar AI',
  tags: 'Engineer Granite',
  difficulty: KBDifficulty['INTERMEDIATE'],
  viewCount: 82481,
  dislikeCount: 42438,
  isPublic: true,
  isPinned: false,
  isFeatured: false,
  attachments: 'Freeway Summit',
  reviewStatus: ReviewStatus['PENDING_REVIEW'],
  reviewNotes: 'Mexico Lilangeni redundant',
  publishDate: dayjs('2025-09-10T07:34'),
  createdDate: dayjs('2025-09-10T02:39'),
  isActive: false,
};

export const sampleWithFullData: IKnowledgeBase = {
  id: 92124,
  title: 'Virginia Maine',
  content: 'connect e-business',
  summary: 'leverage',
  category: KBCategory['PRODUCT_GUIDE'],
  subCategory: 'Utah Avon',
  tags: 'Account Borders',
  keywords: 'Green Chips transmit',
  difficulty: KBDifficulty['EXPERT'],
  viewCount: 86768,
  likeCount: 62940,
  dislikeCount: 40635,
  isPublic: true,
  isPinned: false,
  isFeatured: true,
  attachments: 'Consultant neural installation',
  relatedArticles: 'e-commerce parsing Gold',
  reviewStatus: ReviewStatus['PENDING_REVIEW'],
  reviewNotes: 'Strategist',
  lastReviewDate: dayjs('2025-09-10T08:09'),
  publishDate: dayjs('2025-09-10T11:13'),
  expiryDate: dayjs('2025-09-09T20:58'),
  version: 24071,
  language: 'supply-cha',
  geoRestrictions: 'architectures Dynamic',
  createdDate: dayjs('2025-09-10T04:46'),
  updatedDate: dayjs('2025-09-10T10:18'),
  isActive: false,
};

export const sampleWithNewData: NewKnowledgeBase = {
  title: 'copying open-source',
  content: 'Mouse',
  category: KBCategory['USER_MANUAL'],
  difficulty: KBDifficulty['BEGINNER'],
  isPublic: true,
  isPinned: true,
  isFeatured: true,
  reviewStatus: ReviewStatus['ARCHIVED'],
  createdDate: dayjs('2025-09-09T22:47'),
  isActive: false,
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
