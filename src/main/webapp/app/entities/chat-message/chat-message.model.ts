import dayjs from 'dayjs/esm';
import { IUser } from 'app/entities/user/user.model';
import { IChatSession } from 'app/entities/chat-session/chat-session.model';
import { SenderType } from 'app/entities/enumerations/sender-type.model';

export interface IChatMessage {
  id: number;
  messageText?: string | null;
  senderType?: SenderType | null;
  senderName?: string | null;
  messageTime?: dayjs.Dayjs | null;
  isRead?: boolean | null;
  readTime?: dayjs.Dayjs | null;
  attachments?: string | null;
  isSystemMessage?: boolean | null;
  messageSequence?: number | null;
  isActive?: boolean | null;
  createdBy?: Pick<IUser, 'id'> | null;
  modifiedBy?: Pick<IUser, 'id'> | null;
  sender?: Pick<IUser, 'id'> | null;
  session?: Pick<IChatSession, 'id'> | null;
}

export type NewChatMessage = Omit<IChatMessage, 'id'> & { id: null };
