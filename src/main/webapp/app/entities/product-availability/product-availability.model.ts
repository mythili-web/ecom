import dayjs from 'dayjs/esm';
import { IProductVariant } from 'app/entities/product-variant/product-variant.model';
import { IUser } from 'app/entities/user/user.model';
import { IProduct } from 'app/entities/product/product.model';
import { ICountry } from 'app/entities/country/country.model';
import { IState } from 'app/entities/state/state.model';
import { ICity } from 'app/entities/city/city.model';
import { IRegionalInventory } from 'app/entities/regional-inventory/regional-inventory.model';

export interface IProductAvailability {
  id: number;
  isAvailable?: boolean | null;
  availableFromDate?: dayjs.Dayjs | null;
  availableToDate?: dayjs.Dayjs | null;
  isShippingAllowed?: boolean | null;
  isCodAllowed?: boolean | null;
  deliveryTime?: number | null;
  shippingCost?: number | null;
  freeShippingThreshold?: number | null;
  taxRate?: number | null;
  customDuty?: number | null;
  importRestrictions?: string | null;
  createdDate?: dayjs.Dayjs | null;
  modifiedDate?: dayjs.Dayjs | null;
  variant?: Pick<IProductVariant, 'id'> | null;
  createdBy?: Pick<IUser, 'id'> | null;
  modifiedBy?: Pick<IUser, 'id'> | null;
  product?: Pick<IProduct, 'id'> | null;
  country?: Pick<ICountry, 'id'> | null;
  state?: Pick<IState, 'id'> | null;
  city?: Pick<ICity, 'id'> | null;
  regionalInventory?: Pick<IRegionalInventory, 'id'> | null;
}

export type NewProductAvailability = Omit<IProductAvailability, 'id'> & { id: null };
