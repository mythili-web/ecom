import dayjs from 'dayjs/esm';

import { ResponderType } from 'app/entities/enumerations/responder-type.model';

import { IReviewResponse, NewReviewResponse } from './review-response.model';

export const sampleWithRequiredData: IReviewResponse = {
  id: 21319,
  response: '../fake-data/blob/hipster.txt',
  responseDate: dayjs('2025-09-09T19:15'),
  responderType: ResponderType['CUSTOMER_SERVICE'],
};

export const sampleWithPartialData: IReviewResponse = {
  id: 36484,
  response: '../fake-data/blob/hipster.txt',
  responseDate: dayjs('2025-09-10T00:42'),
  responderType: ResponderType['CUSTOMER_SERVICE'],
  isPublic: true,
};

export const sampleWithFullData: IReviewResponse = {
  id: 52253,
  response: '../fake-data/blob/hipster.txt',
  responseDate: dayjs('2025-09-10T00:09'),
  responderType: ResponderType['VENDOR'],
  isPublic: true,
};

export const sampleWithNewData: NewReviewResponse = {
  response: '../fake-data/blob/hipster.txt',
  responseDate: dayjs('2025-09-09T21:17'),
  responderType: ResponderType['CUSTOMER_SERVICE'],
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
