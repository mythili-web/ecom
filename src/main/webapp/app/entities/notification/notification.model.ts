import dayjs from 'dayjs/esm';
import { IUserProfile } from 'app/entities/user-profile/user-profile.model';
import { IVendor } from 'app/entities/vendor/vendor.model';
import { NotificationType } from 'app/entities/enumerations/notification-type.model';
import { NotificationChannel } from 'app/entities/enumerations/notification-channel.model';
import { RecipientType } from 'app/entities/enumerations/recipient-type.model';
import { NotificationStatus } from 'app/entities/enumerations/notification-status.model';

export interface INotification {
  id: number;
  type?: NotificationType | null;
  channel?: NotificationChannel | null;
  recipientType?: RecipientType | null;
  title?: string | null;
  message?: string | null;
  data?: string | null;
  status?: NotificationStatus | null;
  scheduledAt?: dayjs.Dayjs | null;
  sentAt?: dayjs.Dayjs | null;
  readAt?: dayjs.Dayjs | null;
  retryCount?: number | null;
  errorMessage?: string | null;
  user?: Pick<IUserProfile, 'id'> | null;
  vendor?: Pick<IVendor, 'id'> | null;
}

export type NewNotification = Omit<INotification, 'id'> & { id: null };
