import dayjs from 'dayjs/esm';

import { TicketPriority } from 'app/entities/enumerations/ticket-priority.model';
import { TicketStatus } from 'app/entities/enumerations/ticket-status.model';
import { SupportCategory } from 'app/entities/enumerations/support-category.model';
import { TicketSource } from 'app/entities/enumerations/ticket-source.model';

import { ISupportTicket, NewSupportTicket } from './support-ticket.model';

export const sampleWithRequiredData: ISupportTicket = {
  id: 96780,
  ticketNumber: 'PNG',
  subject: 'morph',
  description: 'Morocco feed',
  priority: TicketPriority['CRITICAL'],
  status: TicketStatus['ON_HOLD'],
  category: SupportCategory['BUG_REPORT'],
  source: TicketSource['API'],
  isEscalated: false,
  createdDate: dayjs('2025-09-10T17:03'),
  isActive: false,
};

export const sampleWithPartialData: ISupportTicket = {
  id: 82676,
  ticketNumber: 'Implemented Sausages',
  subject: 'PNG deposit',
  description: 'architectures',
  priority: TicketPriority['CRITICAL'],
  status: TicketStatus['OPEN'],
  category: SupportCategory['TECHNICAL_SUPPORT'],
  subCategory: 'Car Metrics hack',
  source: TicketSource['PHONE'],
  customerSatisfactionRating: 3,
  customerFeedback: 'Tasty',
  tags: 'hardware Bedfordshire lime',
  attachments: 'indigo Libyan',
  isEscalated: true,
  createdDate: dayjs('2025-09-10T00:31'),
  updatedDate: dayjs('2025-09-10T04:33'),
  resolvedDate: dayjs('2025-09-10T05:55'),
  closedDate: dayjs('2025-09-10T09:29'),
  isActive: true,
};

export const sampleWithFullData: ISupportTicket = {
  id: 43803,
  ticketNumber: 'adapter New',
  subject: 'Table transmitting Berkshire',
  description: 'Afghani hard',
  priority: TicketPriority['LOW'],
  status: TicketStatus['ESCALATED'],
  category: SupportCategory['BUG_REPORT'],
  subCategory: 'silver Marketing Account',
  source: TicketSource['WALK_IN'],
  estimatedResolutionTime: dayjs('2025-09-10T04:40'),
  actualResolutionTime: dayjs('2025-09-10T10:35'),
  customerSatisfactionRating: 1,
  customerFeedback: 'California',
  internalNotes: 'Cotton transmitter Hryvnia',
  tags: 'Strategist solid',
  attachments: 'support Polarised orchid',
  escalationLevel: 3,
  isEscalated: true,
  lastActivity: dayjs('2025-09-10T19:00'),
  createdDate: dayjs('2025-09-09T23:25'),
  updatedDate: dayjs('2025-09-10T18:31'),
  resolvedDate: dayjs('2025-09-10T18:12'),
  closedDate: dayjs('2025-09-10T18:42'),
  isActive: false,
  geoLocationId: 27221,
};

export const sampleWithNewData: NewSupportTicket = {
  ticketNumber: 'Borders deposit',
  subject: 'actuating azure vortals',
  description: 'synthesizing',
  priority: TicketPriority['HIGH'],
  status: TicketStatus['PENDING_INTERNAL'],
  category: SupportCategory['PAYMENT_PROBLEM'],
  source: TicketSource['PARTNER_PORTAL'],
  isEscalated: false,
  createdDate: dayjs('2025-09-10T06:43'),
  isActive: false,
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
