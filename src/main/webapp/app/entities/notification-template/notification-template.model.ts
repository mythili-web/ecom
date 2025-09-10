import { NotificationType } from 'app/entities/enumerations/notification-type.model';
import { NotificationChannel } from 'app/entities/enumerations/notification-channel.model';

export interface INotificationTemplate {
  id: number;
  name?: string | null;
  type?: NotificationType | null;
  channel?: NotificationChannel | null;
  subject?: string | null;
  content?: string | null;
  variables?: string | null;
  isActive?: boolean | null;
  language?: string | null;
}

export type NewNotificationTemplate = Omit<INotificationTemplate, 'id'> & { id: null };
