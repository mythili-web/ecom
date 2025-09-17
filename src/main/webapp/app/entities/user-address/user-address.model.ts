import dayjs from 'dayjs/esm';
import { ICity } from 'app/entities/city/city.model';
import { IState } from 'app/entities/state/state.model';
import { ICountry } from 'app/entities/country/country.model';
import { IPincode } from 'app/entities/pincode/pincode.model';
import { IUser } from 'app/entities/user/user.model';
import { IUserProfile } from 'app/entities/user-profile/user-profile.model';
import { AddressType } from 'app/entities/enumerations/address-type.model';

export interface IUserAddress {
  id: number;
  addressType?: AddressType | null;
  addressLine1?: string | null;
  addressLine2?: string | null;
  landmark?: string | null;
  name?: string | null;
  latitude?: number | null;
  longitude?: number | null;
  isDefault?: boolean | null;
  isActive?: boolean | null;
  createdDate?: dayjs.Dayjs | null;
  modifiedDate?: dayjs.Dayjs | null;
  city?: Pick<ICity, 'id'> | null;
  state?: Pick<IState, 'id'> | null;
  country?: Pick<ICountry, 'id'> | null;
  pincode?: Pick<IPincode, 'id'> | null;
  createdBy?: Pick<IUser, 'id'> | null;
  modifiedBy?: Pick<IUser, 'id'> | null;
  user?: Pick<IUserProfile, 'id'> | null;
}

export type NewUserAddress = Omit<IUserAddress, 'id'> & { id: null };
