import dayjs from 'dayjs/esm';
import { IUser } from 'app/entities/user/user.model';
import { IUserProfile } from 'app/entities/user-profile/user-profile.model';
import { IRole } from 'app/entities/role/role.model';
import { AssignmentSource } from 'app/entities/enumerations/assignment-source.model';

export interface IUserRole {
  id: number;
  assignedAt?: dayjs.Dayjs | null;
  isActive?: boolean | null;
  priority?: number | null;
  expiresAt?: dayjs.Dayjs | null;
  suspendedAt?: dayjs.Dayjs | null;
  suspensionReason?: string | null;
  notes?: string | null;
  source?: AssignmentSource | null;
  approvedAt?: dayjs.Dayjs | null;
  revokedAt?: dayjs.Dayjs | null;
  revocationReason?: string | null;
  metadata?: string | null;
  createdDate?: dayjs.Dayjs | null;
  modifiedDate?: dayjs.Dayjs | null;
  createdBy?: Pick<IUser, 'id'> | null;
  modifiedBy?: Pick<IUser, 'id'> | null;
  assignedBy?: Pick<IUser, 'id'> | null;
  suspendedBy?: Pick<IUser, 'id'> | null;
  approvedBy?: Pick<IUser, 'id'> | null;
  revokedBy?: Pick<IUser, 'id'> | null;
  user?: Pick<IUserProfile, 'id'> | null;
  role?: Pick<IRole, 'id'> | null;
}

export type NewUserRole = Omit<IUserRole, 'id'> & { id: null };
