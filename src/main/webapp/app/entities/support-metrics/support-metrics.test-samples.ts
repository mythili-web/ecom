import dayjs from 'dayjs/esm';

import { ISupportMetrics, NewSupportMetrics } from './support-metrics.model';

export const sampleWithRequiredData: ISupportMetrics = {
  id: 32632,
  metricDate: dayjs('2025-09-10'),
  createdDate: dayjs('2025-09-09T20:15'),
  isActive: true,
};

export const sampleWithPartialData: ISupportMetrics = {
  id: 62120,
  metricDate: dayjs('2025-09-10'),
  resolvedTickets: 5788,
  averageResolutionTime: 95543,
  averageResponseTime: 99022,
  firstContactResolutionRate: 72,
  customerSatisfactionScore: 2,
  chatSessions: 1843,
  averageChatDuration: 43087,
  createdDate: dayjs('2025-09-09T19:57'),
  isActive: false,
};

export const sampleWithFullData: ISupportMetrics = {
  id: 32768,
  metricDate: dayjs('2025-09-09'),
  totalTickets: 84047,
  resolvedTickets: 55493,
  pendingTickets: 89717,
  escalatedTickets: 23569,
  averageResolutionTime: 46743,
  averageResponseTime: 34552,
  firstContactResolutionRate: 59,
  customerSatisfactionScore: 4,
  chatSessions: 73039,
  averageChatDuration: 19699,
  chatAbandonmentRate: 52,
  kbArticleViews: 66174,
  kbArticleRating: 4,
  createdDate: dayjs('2025-09-10T00:33'),
  isActive: false,
};

export const sampleWithNewData: NewSupportMetrics = {
  metricDate: dayjs('2025-09-10'),
  createdDate: dayjs('2025-09-10T05:20'),
  isActive: true,
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
