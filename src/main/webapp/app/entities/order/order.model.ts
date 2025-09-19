import dayjs from 'dayjs/esm';
import { IUserProfile } from 'app/entities/user-profile/user-profile.model';
import { OrderStatus } from 'app/entities/enumerations/order-status.model';
import { PaymentStatus } from 'app/entities/enumerations/payment-status.model';
import { CustomerType } from 'app/entities/enumerations/customer-type.model';
import { OrderSource } from 'app/entities/enumerations/order-source.model';
import { DeviceType } from 'app/entities/enumerations/device-type.model';

export interface IOrderItem {
  id: number;
  quantity?: number | null;
  unitPrice?: number | null;
  totalPrice?: number | null;
  discountAmount?: number | null;
  taxAmount?: number | null;
  productName?: string | null;
  productSku?: string | null;
  productMainImage?: string | null;
  productThumbnail?: string | null;
  variantInfo?: string | null;
  status?: string | null;
  createdDate?: dayjs.Dayjs | null;
  modifiedDate?: dayjs.Dayjs | null;
  product?: any | null;
  variant?: any | null;
  order?: Pick<IOrder, 'id'> | null;
}

export interface IOrder {
  id: number;
  orderNumber?: string | null;
  orderDate?: dayjs.Dayjs | null;
  status?: OrderStatus | null;
  totalAmount?: number | null;
  discountAmount?: number | null;
  taxAmount?: number | null;
  shippingAmount?: number | null;
  finalAmount?: number | null;
  currency?: string | null;
  paymentStatus?: PaymentStatus | null;
  shippingMethod?: string | null;
  trackingNumber?: string | null;
  estimatedDelivery?: dayjs.Dayjs | null;
  actualDelivery?: dayjs.Dayjs | null;
  notes?: string | null;
  customerType?: CustomerType | null;
  isGift?: boolean | null;
  giftMessage?: string | null;
  couponCode?: string | null;
  source?: OrderSource | null;
  deviceType?: DeviceType | null;
  ipAddress?: string | null;
  customer?: Pick<IUserProfile, 'id'> | null;
  items?: IOrderItem[] | null;
  createdDate?: dayjs.Dayjs | null;
  modifiedDate?: dayjs.Dayjs | null;
}

export type NewOrder = Omit<IOrder, 'id'> & { id: null };
