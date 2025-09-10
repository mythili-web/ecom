import dayjs from 'dayjs/esm';
import { IShippingMethod } from 'app/entities/shipping-method/shipping-method.model';
import { IOrder } from 'app/entities/order/order.model';
import { ShipmentStatus } from 'app/entities/enumerations/shipment-status.model';

export interface IShipment {
  id: number;
  trackingNumber?: string | null;
  carrier?: string | null;
  carrierService?: string | null;
  status?: ShipmentStatus | null;
  shippedDate?: dayjs.Dayjs | null;
  estimatedDeliveryDate?: dayjs.Dayjs | null;
  actualDeliveryDate?: dayjs.Dayjs | null;
  weight?: number | null;
  dimensions?: string | null;
  packageCount?: number | null;
  shippingCost?: number | null;
  insuranceValue?: number | null;
  codAmount?: number | null;
  deliveryInstructions?: string | null;
  pickupLocation?: string | null;
  deliveryLocation?: string | null;
  deliveredTo?: string | null;
  deliverySignature?: string | null;
  failureReason?: string | null;
  returnToSender?: boolean | null;
  notes?: string | null;
  createdAt?: dayjs.Dayjs | null;
  updatedAt?: dayjs.Dayjs | null;
  shippingMethod?: Pick<IShippingMethod, 'id'> | null;
  order?: Pick<IOrder, 'id'> | null;
}

export type NewShipment = Omit<IShipment, 'id'> & { id: null };
