import dayjs from 'dayjs/esm';
import { IUser } from 'app/entities/user/user.model';
import { IUserProfile } from 'app/entities/user-profile/user-profile.model';
import { ISupportAgent } from 'app/entities/support-agent/support-agent.model';
import { ChatStatus } from 'app/entities/enumerations/chat-status.model';
import { ChatSource } from 'app/entities/enumerations/chat-source.model';

export interface IChatSession {
  id: number;
  sessionId?: string | null;
  sessionStatus?: ChatStatus | null;
  startTime?: dayjs.Dayjs | null;
  endTime?: dayjs.Dayjs | null;
  waitTime?: number | null;
  responseTime?: number | null;
  customerSatisfactionRating?: number | null;
  chatTranscript?: string | null;
  tags?: string | null;
  transferCount?: number | null;
  transferReason?: string | null;
  isProactive?: boolean | null;
  source?: ChatSource | null;
  ipAddress?: string | null;
  userAgent?: string | null;
  referrerUrl?: string | null;
  geoLocationId?: number | null;
  language?: string | null;
  isActive?: boolean | null;
  createdDate?: dayjs.Dayjs | null;
  updatedDate?: dayjs.Dayjs | null;
  createdBy?: Pick<IUser, 'id'> | null;
  modifiedBy?: Pick<IUser, 'id'> | null;
  customer?: Pick<IUserProfile, 'id'> | null;
  agent?: Pick<ISupportAgent, 'id'> | null;
}

export type NewChatSession = Omit<IChatSession, 'id'> & { id: null };
