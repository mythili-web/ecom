import dayjs from 'dayjs/esm';
import { IUser } from 'app/entities/user/user.model';
import { ISupportAgent } from 'app/entities/support-agent/support-agent.model';
import { ISupportTeam } from 'app/entities/support-team/support-team.model';
import { IUserProfile } from 'app/entities/user-profile/user-profile.model';
import { IProduct } from 'app/entities/product/product.model';
import { IOrder } from 'app/entities/order/order.model';
import { TicketPriority } from 'app/entities/enumerations/ticket-priority.model';
import { TicketStatus } from 'app/entities/enumerations/ticket-status.model';
import { SupportCategory } from 'app/entities/enumerations/support-category.model';
import { TicketSource } from 'app/entities/enumerations/ticket-source.model';

export interface ISupportTicket {
  id: number;
  ticketNumber?: string | null;
  subject?: string | null;
  description?: string | null;
  priority?: TicketPriority | null;
  status?: TicketStatus | null;
  category?: SupportCategory | null;
  subCategory?: string | null;
  source?: TicketSource | null;
  estimatedResolutionTime?: dayjs.Dayjs | null;
  actualResolutionTime?: dayjs.Dayjs | null;
  customerSatisfactionRating?: number | null;
  customerFeedback?: string | null;
  internalNotes?: string | null;
  tags?: string | null;
  attachments?: string | null;
  escalationLevel?: number | null;
  isEscalated?: boolean | null;
  lastActivity?: dayjs.Dayjs | null;
  createdDate?: dayjs.Dayjs | null;
  updatedDate?: dayjs.Dayjs | null;
  resolvedDate?: dayjs.Dayjs | null;
  closedDate?: dayjs.Dayjs | null;
  isActive?: boolean | null;
  geoLocationId?: number | null;
  createdBy?: Pick<IUser, 'id'> | null;
  assignedAgent?: Pick<ISupportAgent, 'id'> | null;
  assignedTeam?: Pick<ISupportTeam, 'id'> | null;
  customer?: Pick<IUserProfile, 'id'> | null;
  product?: Pick<IProduct, 'id'> | null;
  order?: Pick<IOrder, 'id'> | null;
}

export type NewSupportTicket = Omit<ISupportTicket, 'id'> & { id: null };
