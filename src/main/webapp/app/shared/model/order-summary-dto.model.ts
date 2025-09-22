import { OrderStatus } from 'app/entities/enumerations/order-status.model';
import { PaymentStatus } from 'app/entities/enumerations/payment-status.model';

export interface IOrderItemSummary {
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
  createdDate?: string | null;
  modifiedDate?: string | null;
}

export interface IOrderAddressSummary {
  id: number;
  type?: string | null;
  userAddress?: {
    id: number;
    addressType?: string | null;
    addressLine1?: string | null;
    addressLine2?: string | null;
    cityStr?: string | null;
    stateStr?: string | null;
    pincodeStr?: string | null;
    countryStr?: string | null;
    phoneNumberStr?: string | null;
    name?: string | null;
  } | null;
}

export interface IPaymentSummary {
  id: number;
  amount?: number | null;
  currency?: string | null;
  paymentMethod?: string | null;
  transactionId?: string | null;
  status?: string | null;
  paymentDate?: string | null;
}

export interface IOrderSummaryDTO {
  id: number;
  orderNumber?: string | null;
  orderDate?: string | null;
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
  estimatedDelivery?: string | null;
  actualDelivery?: string | null;
  isGift?: boolean | null;
  giftMessage?: string | null;
  couponCode?: string | null;
  items?: IOrderItemSummary[] | null;
  addresses?: IOrderAddressSummary[] | null;
  payments?: IPaymentSummary[] | null;
  createdDate?: string | null;
  modifiedDate?: string | null;
}
