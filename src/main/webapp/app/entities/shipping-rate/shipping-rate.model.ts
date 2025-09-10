import dayjs from 'dayjs/esm';
import { ICountry } from 'app/entities/country/country.model';
import { IState } from 'app/entities/state/state.model';
import { ICity } from 'app/entities/city/city.model';
import { IShippingMethod } from 'app/entities/shipping-method/shipping-method.model';

export interface IShippingRate {
  id: number;
  minWeight?: number | null;
  maxWeight?: number | null;
  minOrderValue?: number | null;
  maxOrderValue?: number | null;
  rate?: number | null;
  freeShippingThreshold?: number | null;
  additionalItemRate?: number | null;
  handlingFee?: number | null;
  fuelSurcharge?: number | null;
  isActive?: boolean | null;
  priority?: number | null;
  conditions?: string | null;
  validFrom?: dayjs.Dayjs | null;
  validUntil?: dayjs.Dayjs | null;
  createdAt?: dayjs.Dayjs | null;
  country?: Pick<ICountry, 'id'> | null;
  state?: Pick<IState, 'id'> | null;
  city?: Pick<ICity, 'id'> | null;
  shippingMethod?: Pick<IShippingMethod, 'id'> | null;
}

export type NewShippingRate = Omit<IShippingRate, 'id'> & { id: null };
