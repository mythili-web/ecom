import dayjs from 'dayjs/esm';
import { IUser } from 'app/entities/user/user.model';
import { IOrder } from 'app/entities/order/order.model';
import { AdjustmentType } from 'app/entities/enumerations/adjustment-type.model';
import { AdjustmentScope } from 'app/entities/enumerations/adjustment-scope.model';

export interface IOrderAdjustment {
  id: number;
  adjustmentType?: AdjustmentType | null;
  name?: string | null;
  description?: string | null;
  amount?: number | null;
  percentage?: number | null;
  isPercentage?: boolean | null;
  adjustmentScope?: AdjustmentScope | null;
  priority?: number | null;
  isActive?: boolean | null;
  isAutoApplied?: boolean | null;
  conditions?: string | null;
  maxUsageCount?: number | null;
  currentUsageCount?: number | null;
  applicableUserTypes?: string | null;
  minimumOrderValue?: number | null;
  maximumDiscountAmount?: number | null;
  startDate?: dayjs.Dayjs | null;
  endDate?: dayjs.Dayjs | null;
  approvedAt?: dayjs.Dayjs | null;
  createdDate?: dayjs.Dayjs | null;
  modifiedDate?: dayjs.Dayjs | null;
  createdBy?: Pick<IUser, 'id'> | null;
  approvedBy?: Pick<IUser, 'id'> | null;
  order?: Pick<IOrder, 'id'> | null;
}

export type NewOrderAdjustment = Omit<IOrderAdjustment, 'id'> & { id: null };
