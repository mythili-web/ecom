import dayjs from 'dayjs/esm';
import { IUser } from 'app/entities/user/user.model';
import { IProduct } from 'app/entities/product/product.model';

export interface IInventory {
  id: number;
  sku?: string | null;
  quantity?: number | null;
  reservedQuantity?: number | null;
  availableQuantity?: number | null;
  reorderLevel?: number | null;
  maxStockLevel?: number | null;
  lastRestockedAt?: dayjs.Dayjs | null;
  lastSoldAt?: dayjs.Dayjs | null;
  location?: string | null;
  batchNumber?: string | null;
  expiryDate?: dayjs.Dayjs | null;
  costPrice?: number | null;
  createdDate?: dayjs.Dayjs | null;
  modifiedDate?: dayjs.Dayjs | null;
  createdBy?: Pick<IUser, 'id'> | null;
  modifiedBy?: Pick<IUser, 'id'> | null;
  product?: Pick<IProduct, 'id'> | null;
}

export type NewInventory = Omit<IInventory, 'id'> & { id: null };
