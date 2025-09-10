import { ICity } from 'app/entities/city/city.model';
import { IState } from 'app/entities/state/state.model';
import { ICountry } from 'app/entities/country/country.model';
import { IPincode } from 'app/entities/pincode/pincode.model';
import { IVendor } from 'app/entities/vendor/vendor.model';
import { AddressType } from 'app/entities/enumerations/address-type.model';

export interface IVendorAddress {
  id: number;
  addressType?: AddressType | null;
  addressLine1?: string | null;
  addressLine2?: string | null;
  isDefault?: boolean | null;
  city?: Pick<ICity, 'id'> | null;
  state?: Pick<IState, 'id'> | null;
  country?: Pick<ICountry, 'id'> | null;
  pincode?: Pick<IPincode, 'id'> | null;
  vendor?: Pick<IVendor, 'id'> | null;
}

export type NewVendorAddress = Omit<IVendorAddress, 'id'> & { id: null };
