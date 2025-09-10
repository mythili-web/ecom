import dayjs from 'dayjs/esm';
import { IUserProfile } from 'app/entities/user-profile/user-profile.model';
import { IOrder } from 'app/entities/order/order.model';
import { IProduct } from 'app/entities/product/product.model';

export interface IReview {
  id: number;
  rating?: number | null;
  title?: string | null;
  comment?: string | null;
  reviewDate?: dayjs.Dayjs | null;
  isVerified?: boolean | null;
  isApproved?: boolean | null;
  helpfulCount?: number | null;
  images?: string | null;
  pros?: string | null;
  cons?: string | null;
  recommendation?: string | null;
  user?: Pick<IUserProfile, 'id'> | null;
  order?: Pick<IOrder, 'id'> | null;
  product?: Pick<IProduct, 'id'> | null;
}

export type NewReview = Omit<IReview, 'id'> & { id: null };
