import dayjs from 'dayjs/esm';
import { IProductVariant } from 'app/entities/product-variant/product-variant.model';
import { IProduct } from 'app/entities/product/product.model';
import { ICart } from 'app/entities/cart/cart.model';

export interface ICartItem {
  id: number;
  quantity?: number | null;
  unitPrice?: number | null;
  totalPrice?: number | null;
  addedAt?: dayjs.Dayjs | null;
  variantInfo?: string | null;
  variant?: Pick<IProductVariant, 'id'> | null;
  product?: Pick<IProduct, 'id'> | null;
  cart?: Pick<ICart, 'id'> | null;
}

export type NewCartItem = Omit<ICartItem, 'id'> & { id: null };
