import dayjs from 'dayjs/esm';
import { IUser } from 'app/entities/user/user.model';
import { IOrder } from 'app/entities/order/order.model';
import { OrderEventType } from 'app/entities/enumerations/order-event-type.model';
import { OrderStatus } from 'app/entities/enumerations/order-status.model';
import { EventSource } from 'app/entities/enumerations/event-source.model';

export interface IOrderHistory {
  id: number;
  eventType?: OrderEventType | null;
  previousStatus?: OrderStatus | null;
  newStatus?: OrderStatus | null;
  eventDate?: dayjs.Dayjs | null;
  eventSource?: EventSource | null;
  description?: string | null;
  notes?: string | null;
  metadata?: string | null;
  ipAddress?: string | null;
  userAgent?: string | null;
  location?: string | null;
  isSystemEvent?: boolean | null;
  isPublicVisible?: boolean | null;
  notificationSent?: boolean | null;
  referenceNumber?: string | null;
  amount?: number | null;
  currency?: string | null;
  attachments?: string | null;
  duration?: number | null;
  errorCode?: string | null;
  errorMessage?: string | null;
  retryCount?: number | null;
  isReversible?: boolean | null;
  reversedAt?: dayjs.Dayjs | null;
  reversalReason?: string | null;
  eventBy?: Pick<IUser, 'id'> | null;
  reversedBy?: Pick<IUser, 'id'> | null;
  order?: Pick<IOrder, 'id'> | null;
}

export type NewOrderHistory = Omit<IOrderHistory, 'id'> & { id: null };
