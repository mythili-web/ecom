import { IOrderItem } from 'app/entities/order-item/order-item.model';
import { IReturnOrder } from 'app/entities/return-order/return-order.model';
import { ItemCondition } from 'app/entities/enumerations/item-condition.model';

export interface IReturnOrderItem {
  id: number;
  quantity?: number | null;
  unitPrice?: number | null;
  totalPrice?: number | null;
  condition?: ItemCondition | null;
  reason?: string | null;
  images?: string | null;
  orderItem?: Pick<IOrderItem, 'id'> | null;
  returnOrder?: Pick<IReturnOrder, 'id'> | null;
}

export type NewReturnOrderItem = Omit<IReturnOrderItem, 'id'> & { id: null };
