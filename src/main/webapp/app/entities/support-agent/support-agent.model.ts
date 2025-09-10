import dayjs from 'dayjs/esm';
import { IUser } from 'app/entities/user/user.model';
import { ISupportTeam } from 'app/entities/support-team/support-team.model';
import { AgentStatus } from 'app/entities/enumerations/agent-status.model';
import { ShiftType } from 'app/entities/enumerations/shift-type.model';

export interface ISupportAgent {
  id: number;
  firstName?: string | null;
  lastName?: string | null;
  email?: string | null;
  phone?: string | null;
  skills?: string | null;
  languages?: string | null;
  specializations?: string | null;
  maxConcurrentTickets?: number | null;
  currentTicketCount?: number | null;
  status?: AgentStatus | null;
  shift?: ShiftType | null;
  timezone?: string | null;
  averageResolutionTime?: number | null;
  customerSatisfactionRating?: number | null;
  totalTicketsResolved?: number | null;
  escalationRate?: number | null;
  hireDate?: dayjs.Dayjs | null;
  lastLoginDate?: dayjs.Dayjs | null;
  isOnline?: boolean | null;
  isActive?: boolean | null;
  createdDate?: dayjs.Dayjs | null;
  updatedDate?: dayjs.Dayjs | null;
  geoLocationIds?: string | null;
  user?: Pick<IUser, 'id' | 'login'> | null;
  createdBy?: Pick<IUser, 'id'> | null;
  modifiedBy?: Pick<IUser, 'id'> | null;
  team?: Pick<ISupportTeam, 'id'> | null;
}

export type NewSupportAgent = Omit<ISupportAgent, 'id'> & { id: null };
