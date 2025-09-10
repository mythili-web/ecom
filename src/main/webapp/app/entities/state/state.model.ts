import dayjs from 'dayjs/esm';
import { IUser } from 'app/entities/user/user.model';
import { ICountry } from 'app/entities/country/country.model';

export interface IState {
  id: number;
  name?: string | null;
  code?: string | null;
  isActive?: boolean | null;
  createdDate?: dayjs.Dayjs | null;
  modifiedDate?: dayjs.Dayjs | null;
  createdBy?: Pick<IUser, 'id'> | null;
  modifiedBy?: Pick<IUser, 'id'> | null;
  country?: Pick<ICountry, 'id'> | null;
}

export type NewState = Omit<IState, 'id'> & { id: null };
