import dayjs from 'dayjs/esm';
import { DiscountType } from 'app/entities/enumerations/discount-type.model';
import { CustomerType } from 'app/entities/enumerations/customer-type.model';

export interface ICoupon {
  id: number;
  code?: string | null;
  name?: string | null;
  description?: string | null;
  discountType?: DiscountType | null;
  discountValue?: number | null;
  minimumAmount?: number | null;
  maximumDiscount?: number | null;
  usageLimit?: number | null;
  usageCount?: number | null;
  userUsageLimit?: number | null;
  startDate?: dayjs.Dayjs | null;
  endDate?: dayjs.Dayjs | null;
  isActive?: boolean | null;
  applicableProducts?: string | null;
  applicableCategories?: string | null;
  excludedProducts?: string | null;
  customerType?: CustomerType | null;
  firstTimeOnly?: boolean | null;
  stackable?: boolean | null;
}

export type NewCoupon = Omit<ICoupon, 'id'> & { id: null };
