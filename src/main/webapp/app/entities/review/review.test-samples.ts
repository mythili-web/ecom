import dayjs from 'dayjs/esm';

import { IReview, NewReview } from './review.model';

export const sampleWithRequiredData: IReview = {
  id: 33078,
  rating: 3,
  reviewDate: dayjs('2025-09-10T03:50'),
};

export const sampleWithPartialData: IReview = {
  id: 78773,
  rating: 5,
  title: 'Intelligent panel Cordoba',
  comment: '../fake-data/blob/hipster.txt',
  reviewDate: dayjs('2025-09-10T12:00'),
  isVerified: false,
  helpfulCount: 31002,
  pros: 'Supervisor feed',
  cons: 'migration SAS',
  recommendation: 'RSS SQL services',
};

export const sampleWithFullData: IReview = {
  id: 57922,
  rating: 2,
  title: 'synthesize',
  comment: '../fake-data/blob/hipster.txt',
  reviewDate: dayjs('2025-09-10T06:02'),
  isVerified: false,
  isApproved: false,
  helpfulCount: 96124,
  images: 'auxiliary parsing',
  pros: 'paradigms mint',
  cons: 'Keyboard Buckinghamshire mint',
  recommendation: 'synthesize',
};

export const sampleWithNewData: NewReview = {
  rating: 1,
  reviewDate: dayjs('2025-09-10T15:00'),
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
