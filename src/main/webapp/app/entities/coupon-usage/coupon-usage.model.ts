import dayjs from 'dayjs/esm';
import { IUserProfile } from 'app/entities/user-profile/user-profile.model';
import { IOrder } from 'app/entities/order/order.model';
import { ICoupon } from 'app/entities/coupon/coupon.model';

export interface ICouponUsage {
  id: number;
  usageDate?: dayjs.Dayjs | null;
  discountAmount?: number | null;
  orderAmount?: number | null;
  user?: Pick<IUserProfile, 'id'> | null;
  order?: Pick<IOrder, 'id'> | null;
  coupon?: Pick<ICoupon, 'id'> | null;
}

export type NewCouponUsage = Omit<ICouponUsage, 'id'> & { id: null };
