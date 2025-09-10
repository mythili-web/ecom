import dayjs from 'dayjs/esm';
import { IUserProfile } from 'app/entities/user-profile/user-profile.model';

export interface IWishlist {
  id: number;
  name?: string | null;
  isDefault?: boolean | null;
  isPublic?: boolean | null;
  createdAt?: dayjs.Dayjs | null;
  updatedAt?: dayjs.Dayjs | null;
  user?: Pick<IUserProfile, 'id'> | null;
}

export type NewWishlist = Omit<IWishlist, 'id'> & { id: null };
