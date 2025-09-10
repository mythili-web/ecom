import dayjs from 'dayjs/esm';
import { IProductVariant } from 'app/entities/product-variant/product-variant.model';
import { IUser } from 'app/entities/user/user.model';
import { IProduct } from 'app/entities/product/product.model';
import { ICountry } from 'app/entities/country/country.model';
import { IState } from 'app/entities/state/state.model';
import { PriceType } from 'app/entities/enumerations/price-type.model';

export interface IProductPrice {
  id: number;
  basePrice?: number | null;
  salePrice?: number | null;
  currency?: string | null;
  isActive?: boolean | null;
  startDate?: dayjs.Dayjs | null;
  endDate?: dayjs.Dayjs | null;
  priceType?: PriceType | null;
  minimumQuantity?: number | null;
  maximumQuantity?: number | null;
  createdDate?: dayjs.Dayjs | null;
  modifiedDate?: dayjs.Dayjs | null;
  variant?: Pick<IProductVariant, 'id'> | null;
  createdBy?: Pick<IUser, 'id'> | null;
  modifiedBy?: Pick<IUser, 'id'> | null;
  product?: Pick<IProduct, 'id'> | null;
  country?: Pick<ICountry, 'id'> | null;
  state?: Pick<IState, 'id'> | null;
}

export type NewProductPrice = Omit<IProductPrice, 'id'> & { id: null };
