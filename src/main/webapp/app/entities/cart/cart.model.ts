import dayjs from 'dayjs/esm';
import { IUserProfile } from 'app/entities/user-profile/user-profile.model';
import { CartStatus } from 'app/entities/enumerations/cart-status.model';

export interface ICart {
  id: number;
  sessionId?: string | null;
  createdAt?: dayjs.Dayjs | null;
  updatedAt?: dayjs.Dayjs | null;
  expiresAt?: dayjs.Dayjs | null;
  totalItems?: number | null;
  totalAmount?: number | null;
  currency?: string | null;
  status?: CartStatus | null;
  user?: Pick<IUserProfile, 'id'> | null;
}

export type NewCart = Omit<ICart, 'id'> & { id: null };
