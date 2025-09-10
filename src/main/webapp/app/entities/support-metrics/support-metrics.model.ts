import dayjs from 'dayjs/esm';
import { IUser } from 'app/entities/user/user.model';
import { ISupportAgent } from 'app/entities/support-agent/support-agent.model';
import { ISupportTeam } from 'app/entities/support-team/support-team.model';

export interface ISupportMetrics {
  id: number;
  metricDate?: dayjs.Dayjs | null;
  totalTickets?: number | null;
  resolvedTickets?: number | null;
  pendingTickets?: number | null;
  escalatedTickets?: number | null;
  averageResolutionTime?: number | null;
  averageResponseTime?: number | null;
  firstContactResolutionRate?: number | null;
  customerSatisfactionScore?: number | null;
  chatSessions?: number | null;
  averageChatDuration?: number | null;
  chatAbandonmentRate?: number | null;
  kbArticleViews?: number | null;
  kbArticleRating?: number | null;
  createdDate?: dayjs.Dayjs | null;
  isActive?: boolean | null;
  createdBy?: Pick<IUser, 'id'> | null;
  modifiedBy?: Pick<IUser, 'id'> | null;
  agent?: Pick<ISupportAgent, 'id'> | null;
  team?: Pick<ISupportTeam, 'id'> | null;
}

export type NewSupportMetrics = Omit<ISupportMetrics, 'id'> & { id: null };
