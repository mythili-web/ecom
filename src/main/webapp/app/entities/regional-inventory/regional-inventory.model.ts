import dayjs from 'dayjs/esm';
import { IProductVariant } from 'app/entities/product-variant/product-variant.model';
import { IProduct } from 'app/entities/product/product.model';
import { IState } from 'app/entities/state/state.model';
import { ICity } from 'app/entities/city/city.model';

export interface IRegionalInventory {
  id: number;
  sku?: string | null;
  quantity?: number | null;
  reservedQuantity?: number | null;
  availableQuantity?: number | null;
  inTransitQuantity?: number | null;
  reorderLevel?: number | null;
  maxStockLevel?: number | null;
  safetyStock?: number | null;
  leadTime?: number | null;
  lastRestockedAt?: dayjs.Dayjs | null;
  lastSoldAt?: dayjs.Dayjs | null;
  warehouseCode?: string | null;
  binLocation?: string | null;
  batchNumber?: string | null;
  expiryDate?: dayjs.Dayjs | null;
  costPrice?: number | null;
  supplierLeadTime?: number | null;
  isActive?: boolean | null;
  variant?: Pick<IProductVariant, 'id'> | null;
  product?: Pick<IProduct, 'id'> | null;
  state?: Pick<IState, 'id'> | null;
  city?: Pick<ICity, 'id'> | null;
}

export type NewRegionalInventory = Omit<IRegionalInventory, 'id'> & { id: null };
