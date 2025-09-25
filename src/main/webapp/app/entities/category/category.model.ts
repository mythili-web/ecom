import dayjs from 'dayjs/esm';
import { IUser } from 'app/entities/user/user.model';
import { CategoryType } from 'app/entities/enumerations/category-type.model';
import { StatusType } from 'app/entities/enumerations/status-type.model';

export interface ICategory {
  id: number;
  name?: string | null;
  description?: string | null;
  slug?: string | null;
  image?: string | null;
  icon?: string | null;
  isActive?: boolean | null;
  sortOrder?: number | null;
  metaTitle?: string | null;
  metaDescription?: string | null;
  metaKeywords?: string | null;
  level?: number | null;
  path?: string | null;
  categoryType?: CategoryType | null;
  status?: StatusType | null;
  createdDate?: dayjs.Dayjs | null;
  modifiedDate?: dayjs.Dayjs | null;
  createdBy?: Pick<IUser, 'id' | 'login'> | null;
  modifiedBy?: Pick<IUser, 'id' | 'login'> | null;
  parent?: Pick<ICategory, 'id' | 'name'> | null;
}

export type NewCategory = Omit<ICategory, 'id'> & { id: null };
