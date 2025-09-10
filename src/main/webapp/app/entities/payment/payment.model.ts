import dayjs from 'dayjs/esm';
import { IUser } from 'app/entities/user/user.model';
import { IOrder } from 'app/entities/order/order.model';
import { IPaymentGateway } from 'app/entities/payment-gateway/payment-gateway.model';
import { IPaymentMethodType } from 'app/entities/payment-method-type/payment-method-type.model';
import { PaymentStatus } from 'app/entities/enumerations/payment-status.model';

export interface IPayment {
  id: number;
  gatewayTransactionId?: string | null;
  amount?: number | null;
  currency?: string | null;
  status?: PaymentStatus | null;
  paymentDate?: dayjs.Dayjs | null;
  gatewayResponse?: string | null;
  failureReason?: string | null;
  refundAmount?: number | null;
  refundDate?: dayjs.Dayjs | null;
  processingFee?: number | null;
  netAmount?: number | null;
  regionCode?: string | null;
  customerIpAddress?: string | null;
  deviceType?: string | null;
  paymentMetadata?: string | null;
  riskScore?: number | null;
  fraudFlags?: string | null;
  verificationLevel?: string | null;
  createdDate?: dayjs.Dayjs | null;
  modifiedDate?: dayjs.Dayjs | null;
  createdBy?: Pick<IUser, 'id'> | null;
  modifiedBy?: Pick<IUser, 'id'> | null;
  order?: Pick<IOrder, 'id'> | null;
  gateway?: Pick<IPaymentGateway, 'id'> | null;
  paymentMethodType?: Pick<IPaymentMethodType, 'id'> | null;
}

export type NewPayment = Omit<IPayment, 'id'> & { id: null };
