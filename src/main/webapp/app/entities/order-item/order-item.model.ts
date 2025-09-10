import { IProduct } from 'app/entities/product/product.model';
import { IProductVariant } from 'app/entities/product-variant/product-variant.model';
import { IOrder } from 'app/entities/order/order.model';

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
  product?: Pick<IProduct, 'id'> | null;
  variant?: Pick<IProductVariant, 'id'> | null;
  order?: Pick<IOrder, 'id'> | null;
}

export type NewOrderItem = Omit<IOrderItem, 'id'> & { id: null };
