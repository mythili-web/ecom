import dayjs from 'dayjs/esm';
import { IUser } from 'app/entities/user/user.model';
import { ConfigDataType } from 'app/entities/enumerations/config-data-type.model';

export interface IAppConfiguration {
  id: number;
  key?: string | null;
  value?: string | null;
  description?: string | null;
  category?: string | null;
  isPublic?: boolean | null;
  dataType?: ConfigDataType | null;
  validation?: string | null;
  defaultValue?: string | null;
  createdDate?: dayjs.Dayjs | null;
  modifiedDate?: dayjs.Dayjs | null;
  createdBy?: Pick<IUser, 'id'> | null;
  modifiedBy?: Pick<IUser, 'id'> | null;
}

export type NewAppConfiguration = Omit<IAppConfiguration, 'id'> & { id: null };
