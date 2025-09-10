import dayjs from 'dayjs/esm';
import { IUser } from 'app/entities/user/user.model';
import { IOrderAdjustment } from 'app/entities/order-adjustment/order-adjustment.model';

export interface IOrderAdjustmentHistory {
  id: number;
  originalAmount?: number | null;
  adjustedAmount?: number | null;
  adjustmentValue?: number | null;
  calculationDetails?: string | null;
  appliedAt?: dayjs.Dayjs | null;
  reason?: string | null;
  isReversed?: boolean | null;
  reversedAt?: dayjs.Dayjs | null;
  reversalReason?: string | null;
  createdDate?: dayjs.Dayjs | null;
  modifiedDate?: dayjs.Dayjs | null;
  appliedBy?: Pick<IUser, 'id'> | null;
  reversedBy?: Pick<IUser, 'id'> | null;
  createdBy?: Pick<IUser, 'id'> | null;
  modifiedBy?: Pick<IUser, 'id'> | null;
  orderAdjustment?: Pick<IOrderAdjustment, 'id'> | null;
}

export type NewOrderAdjustmentHistory = Omit<IOrderAdjustmentHistory, 'id'> & { id: null };
