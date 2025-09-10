import dayjs from 'dayjs/esm';
import { IUser } from 'app/entities/user/user.model';
import { RoleCategory } from 'app/entities/enumerations/role-category.model';

export interface IRole {
  id: number;
  code?: string | null;
  name?: string | null;
  displayName?: string | null;
  description?: string | null;
  category?: RoleCategory | null;
  level?: number | null;
  isActive?: boolean | null;
  isDefault?: boolean | null;
  requiresApproval?: boolean | null;
  permissions?: string | null;
  restrictions?: string | null;
  validityPeriod?: number | null;
  maxUsers?: number | null;
  currentUsers?: number | null;
  canBeRevoked?: boolean | null;
  revokeReason?: string | null;
  createdDate?: dayjs.Dayjs | null;
  modifiedDate?: dayjs.Dayjs | null;
  createdBy?: Pick<IUser, 'id'> | null;
  modifiedBy?: Pick<IUser, 'id'> | null;
}

export type NewRole = Omit<IRole, 'id'> & { id: null };
