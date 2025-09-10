import dayjs from 'dayjs/esm';
import { IUser } from 'app/entities/user/user.model';
import { IOrder } from 'app/entities/order/order.model';
import { IUserProfile } from 'app/entities/user-profile/user-profile.model';
import { ReturnReason } from 'app/entities/enumerations/return-reason.model';
import { ReturnStatus } from 'app/entities/enumerations/return-status.model';
import { RefundMethod } from 'app/entities/enumerations/refund-method.model';

export interface IReturnOrder {
  id: number;
  returnNumber?: string | null;
  returnDate?: dayjs.Dayjs | null;
  reason?: ReturnReason | null;
  status?: ReturnStatus | null;
  returnAmount?: number | null;
  refundAmount?: number | null;
  refundMethod?: RefundMethod | null;
  refundDate?: dayjs.Dayjs | null;
  isPickupRequired?: boolean | null;
  pickupDate?: dayjs.Dayjs | null;
  notes?: string | null;
  images?: string | null;
  adminNotes?: string | null;
  processedDate?: dayjs.Dayjs | null;
  createdDate?: dayjs.Dayjs | null;
  modifiedDate?: dayjs.Dayjs | null;
  createdBy?: Pick<IUser, 'id'> | null;
  modifiedBy?: Pick<IUser, 'id'> | null;
  order?: Pick<IOrder, 'id'> | null;
  processedByUser?: Pick<IUserProfile, 'id'> | null;
}

export type NewReturnOrder = Omit<IReturnOrder, 'id'> & { id: null };
