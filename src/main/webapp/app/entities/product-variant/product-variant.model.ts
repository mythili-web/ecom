import dayjs from 'dayjs/esm';
import { IUser } from 'app/entities/user/user.model';
import { IProduct } from 'app/entities/product/product.model';
import { IRegionalInventory } from 'app/entities/regional-inventory/regional-inventory.model';

export interface IProductVariant {
  id: number;
  sku?: string | null;
  price?: number | null;
  discountPrice?: number | null;
  stockQuantity?: number | null;
  isActive?: boolean | null;
  variantValues?: string | null;
  createdDate?: dayjs.Dayjs | null;
  modifiedDate?: dayjs.Dayjs | null;
  createdBy?: Pick<IUser, 'id'> | null;
  modifiedBy?: Pick<IUser, 'id'> | null;
  product?: Pick<IProduct, 'id'> | null;
  regionalInventories?: Pick<IRegionalInventory, 'id'>[] | null;
}

export type NewProductVariant = Omit<IProductVariant, 'id'> & { id: null };
