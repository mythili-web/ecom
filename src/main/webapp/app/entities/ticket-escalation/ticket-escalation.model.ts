import dayjs from 'dayjs/esm';
import { IUser } from 'app/entities/user/user.model';
import { ISupportTicket } from 'app/entities/support-ticket/support-ticket.model';
import { EscalationReason } from 'app/entities/enumerations/escalation-reason.model';
import { TicketPriority } from 'app/entities/enumerations/ticket-priority.model';

export interface ITicketEscalation {
  id: number;
  escalationReason?: EscalationReason | null;
  escalationLevel?: number | null;
  description?: string | null;
  priority?: TicketPriority | null;
  escalatedDate?: dayjs.Dayjs | null;
  acknowledgedDate?: dayjs.Dayjs | null;
  resolvedDate?: dayjs.Dayjs | null;
  notes?: string | null;
  isActive?: boolean | null;
  createdBy?: Pick<IUser, 'id'> | null;
  modifiedBy?: Pick<IUser, 'id'> | null;
  escalatedByUser?: Pick<IUser, 'id'> | null;
  acknowledgedByUser?: Pick<IUser, 'id'> | null;
  ticket?: Pick<ISupportTicket, 'id'> | null;
}

export type NewTicketEscalation = Omit<ITicketEscalation, 'id'> & { id: null };
