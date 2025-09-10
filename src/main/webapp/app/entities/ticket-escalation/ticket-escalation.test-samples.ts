import dayjs from 'dayjs/esm';

import { EscalationReason } from 'app/entities/enumerations/escalation-reason.model';
import { TicketPriority } from 'app/entities/enumerations/ticket-priority.model';

import { ITicketEscalation, NewTicketEscalation } from './ticket-escalation.model';

export const sampleWithRequiredData: ITicketEscalation = {
  id: 55686,
  escalationReason: EscalationReason['SPECIALIZED_KNOWLEDGE_REQUIRED'],
  priority: TicketPriority['MEDIUM'],
  escalatedDate: dayjs('2025-09-09T20:43'),
  isActive: true,
};

export const sampleWithPartialData: ITicketEscalation = {
  id: 40497,
  escalationReason: EscalationReason['CUSTOMER_REQUEST'],
  priority: TicketPriority['MEDIUM'],
  escalatedDate: dayjs('2025-09-10T17:25'),
  resolvedDate: dayjs('2025-09-10T04:36'),
  isActive: true,
};

export const sampleWithFullData: ITicketEscalation = {
  id: 12465,
  escalationReason: EscalationReason['CUSTOMER_REQUEST'],
  escalationLevel: 1,
  description: 'bandwidth',
  priority: TicketPriority['HIGH'],
  escalatedDate: dayjs('2025-09-10T10:34'),
  acknowledgedDate: dayjs('2025-09-10T10:38'),
  resolvedDate: dayjs('2025-09-10T03:37'),
  notes: 'PCI parse',
  isActive: true,
};

export const sampleWithNewData: NewTicketEscalation = {
  escalationReason: EscalationReason['MANAGEMENT_DECISION_NEEDED'],
  priority: TicketPriority['URGENT'],
  escalatedDate: dayjs('2025-09-10T02:37'),
  isActive: true,
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
