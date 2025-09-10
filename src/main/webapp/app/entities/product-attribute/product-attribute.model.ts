import dayjs from 'dayjs/esm';
import { IUser } from 'app/entities/user/user.model';
import { IProduct } from 'app/entities/product/product.model';
import { AttributeType } from 'app/entities/enumerations/attribute-type.model';

export interface IProductAttribute {
  id: number;
  name?: string | null;
  value?: string | null;
  type?: AttributeType | null;
  isSearchable?: boolean | null;
  isFilterable?: boolean | null;
  sortOrder?: number | null;
  createdDate?: dayjs.Dayjs | null;
  modifiedDate?: dayjs.Dayjs | null;
  createdBy?: Pick<IUser, 'id'> | null;
  modifiedBy?: Pick<IUser, 'id'> | null;
  product?: Pick<IProduct, 'id'> | null;
}

export type NewProductAttribute = Omit<IProductAttribute, 'id'> & { id: null };
