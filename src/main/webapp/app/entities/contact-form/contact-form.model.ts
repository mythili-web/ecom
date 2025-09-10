import dayjs from 'dayjs/esm';
import { IUser } from 'app/entities/user/user.model';
import { IUserProfile } from 'app/entities/user-profile/user-profile.model';
import { ContactType } from 'app/entities/enumerations/contact-type.model';
import { ContactStatus } from 'app/entities/enumerations/contact-status.model';
import { Priority } from 'app/entities/enumerations/priority.model';

export interface IContactForm {
  id: number;
  name?: string | null;
  email?: string | null;
  phone?: string | null;
  subject?: string | null;
  message?: string | null;
  type?: ContactType | null;
  status?: ContactStatus | null;
  priority?: Priority | null;
  submittedAt?: dayjs.Dayjs | null;
  respondedAt?: dayjs.Dayjs | null;
  response?: string | null;
  ipAddress?: string | null;
  userAgent?: string | null;
  source?: string | null;
  createdDate?: dayjs.Dayjs | null;
  modifiedDate?: dayjs.Dayjs | null;
  createdBy?: Pick<IUser, 'id'> | null;
  modifiedBy?: Pick<IUser, 'id'> | null;
  user?: Pick<IUserProfile, 'id'> | null;
  assignedToUser?: Pick<IUserProfile, 'id'> | null;
}

export type NewContactForm = Omit<IContactForm, 'id'> & { id: null };
