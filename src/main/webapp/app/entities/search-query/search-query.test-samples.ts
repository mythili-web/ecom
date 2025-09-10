import dayjs from 'dayjs/esm';

import { ISearchQuery, NewSearchQuery } from './search-query.model';

export const sampleWithRequiredData: ISearchQuery = {
  id: 32153,
  query: 'Extended Romania Investment',
  searchDate: dayjs('2025-09-10T01:43'),
};

export const sampleWithPartialData: ISearchQuery = {
  id: 43584,
  query: 'Account optical quantifying',
  searchDate: dayjs('2025-09-09T19:52'),
  sessionId: 'bluetooth fresh-thinking parse',
  filters: 'Steel Fundamental transmitting',
  sortBy: 'SDR',
  pageNumber: 17580,
  userAgent: 'Facilitator',
};

export const sampleWithFullData: ISearchQuery = {
  id: 90160,
  query: 'Square visionary transmitting',
  results: 16931,
  clickthrough: 68845,
  searchDate: dayjs('2025-09-10T09:45'),
  sessionId: 'e-markets',
  filters: 'Small National 1080p',
  sortBy: 'Keyboard Plaza',
  pageNumber: 83561,
  ipAddress: 'content-based',
  userAgent: 'Awesome Savings',
};

export const sampleWithNewData: NewSearchQuery = {
  query: 'bus',
  searchDate: dayjs('2025-09-10T04:57'),
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
