import { ICity } from 'app/entities/city/city.model';
import { IState } from 'app/entities/state/state.model';
import { ICountry } from 'app/entities/country/country.model';
import { IPincode } from 'app/entities/pincode/pincode.model';
import { IOrder } from 'app/entities/order/order.model';
import { AddressType } from 'app/entities/enumerations/address-type.model';

export interface IOrderAddress {
  id: number;
  type?: AddressType | null;
  firstName?: string | null;
  lastName?: string | null;
  email?: string | null;
  phone?: string | null;
  addressLine1?: string | null;
  addressLine2?: string | null;
  landmark?: string | null;
  city?: Pick<ICity, 'id'> | null;
  state?: Pick<IState, 'id'> | null;
  country?: Pick<ICountry, 'id'> | null;
  pincode?: Pick<IPincode, 'id'> | null;
  order?: Pick<IOrder, 'id'> | null;
}

export type NewOrderAddress = Omit<IOrderAddress, 'id'> & { id: null };
