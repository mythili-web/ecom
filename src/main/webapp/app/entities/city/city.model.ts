import dayjs from 'dayjs/esm';
import { IUser } from 'app/entities/user/user.model';
import { IState } from 'app/entities/state/state.model';

export interface ICity {
  id: number;
  name?: string | null;
  code?: string | null;
  isActive?: boolean | null;
  deliveryAvailable?: boolean | null;
  codAvailable?: boolean | null;
  createdDate?: dayjs.Dayjs | null;
  modifiedDate?: dayjs.Dayjs | null;
  createdBy?: Pick<IUser, 'id'> | null;
  modifiedBy?: Pick<IUser, 'id'> | null;
  state?: Pick<IState, 'id'> | null;
}

export type NewCity = Omit<ICity, 'id'> & { id: null };
