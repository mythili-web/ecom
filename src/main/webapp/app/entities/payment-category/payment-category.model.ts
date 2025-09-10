import dayjs from 'dayjs/esm';
import { IUser } from 'app/entities/user/user.model';

export interface IPaymentCategory {
  id: number;
  code?: string | null;
  name?: string | null;
  displayName?: string | null;
  description?: string | null;
  icon?: string | null;
  color?: string | null;
  isActive?: boolean | null;
  sortOrder?: number | null;
  isPopular?: boolean | null;
  regionSpecific?: boolean | null;
  supportedRegions?: string | null;
  createdAt?: dayjs.Dayjs | null;
  updatedAt?: dayjs.Dayjs | null;
  createdBy?: Pick<IUser, 'id'> | null;
  modifiedBy?: Pick<IUser, 'id'> | null;
  parent?: Pick<IPaymentCategory, 'id'> | null;
}

export type NewPaymentCategory = Omit<IPaymentCategory, 'id'> & { id: null };
