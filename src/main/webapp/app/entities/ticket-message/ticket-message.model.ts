import dayjs from 'dayjs/esm';
import { IUser } from 'app/entities/user/user.model';
import { ISupportTicket } from 'app/entities/support-ticket/support-ticket.model';
import { MessageType } from 'app/entities/enumerations/message-type.model';
import { SenderType } from 'app/entities/enumerations/sender-type.model';

export interface ITicketMessage {
  id: number;
  messageText?: string | null;
  messageType?: MessageType | null;
  senderType?: SenderType | null;
  senderName?: string | null;
  isInternal?: boolean | null;
  attachments?: string | null;
  readByCustomer?: boolean | null;
  readByAgent?: boolean | null;
  readDate?: dayjs.Dayjs | null;
  isEdited?: boolean | null;
  editedDate?: dayjs.Dayjs | null;
  createdDate?: dayjs.Dayjs | null;
  isActive?: boolean | null;
  createdBy?: Pick<IUser, 'id'> | null;
  modifiedBy?: Pick<IUser, 'id'> | null;
  sender?: Pick<IUser, 'id'> | null;
  editedByUser?: Pick<IUser, 'id'> | null;
  ticket?: Pick<ISupportTicket, 'id'> | null;
}

export type NewTicketMessage = Omit<ITicketMessage, 'id'> & { id: null };
