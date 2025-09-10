import dayjs from 'dayjs/esm';
import { IProductVariant } from 'app/entities/product-variant/product-variant.model';
import { IProduct } from 'app/entities/product/product.model';
import { IWishlist } from 'app/entities/wishlist/wishlist.model';

export interface IWishlistItem {
  id: number;
  addedAt?: dayjs.Dayjs | null;
  priority?: number | null;
  notes?: string | null;
  variant?: Pick<IProductVariant, 'id'> | null;
  product?: Pick<IProduct, 'id'> | null;
  wishlist?: Pick<IWishlist, 'id'> | null;
}

export type NewWishlistItem = Omit<IWishlistItem, 'id'> & { id: null };
