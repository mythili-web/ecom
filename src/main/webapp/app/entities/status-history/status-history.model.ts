import dayjs from 'dayjs/esm';
import { IUser } from 'app/entities/user/user.model';
import { IOrder } from 'app/entities/order/order.model';
import { IProduct } from 'app/entities/product/product.model';
import { IUserProfile } from 'app/entities/user-profile/user-profile.model';
import { IVendor } from 'app/entities/vendor/vendor.model';
import { IPayment } from 'app/entities/payment/payment.model';
import { IReturnOrder } from 'app/entities/return-order/return-order.model';
import { ICategory } from 'app/entities/category/category.model';
import { IInventory } from 'app/entities/inventory/inventory.model';
import { ICart } from 'app/entities/cart/cart.model';
import { IWishlist } from 'app/entities/wishlist/wishlist.model';
import { EntityType } from 'app/entities/enumerations/entity-type.model';

export interface IStatusHistory {
  id: number;
  entityType?: EntityType | null;
  previousStatus?: string | null;
  newStatus?: string | null;
  changedAt?: dayjs.Dayjs | null;
  reason?: string | null;
  notes?: string | null;
  createdDate?: dayjs.Dayjs | null;
  modifiedDate?: dayjs.Dayjs | null;
  createdBy?: Pick<IUser, 'id'> | null;
  modifiedBy?: Pick<IUser, 'id'> | null;
  order?: Pick<IOrder, 'id'> | null;
  product?: Pick<IProduct, 'id'> | null;
  user?: Pick<IUserProfile, 'id'> | null;
  vendor?: Pick<IVendor, 'id'> | null;
  payment?: Pick<IPayment, 'id'> | null;
  returnOrder?: Pick<IReturnOrder, 'id'> | null;
  category?: Pick<ICategory, 'id'> | null;
  inventory?: Pick<IInventory, 'id'> | null;
  cart?: Pick<ICart, 'id'> | null;
  wishlist?: Pick<IWishlist, 'id'> | null;
  changedBy?: Pick<IUser, 'id'> | null;
}

export type NewStatusHistory = Omit<IStatusHistory, 'id'> & { id: null };
