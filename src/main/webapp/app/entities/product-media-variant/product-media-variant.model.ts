import dayjs from 'dayjs/esm';
import { IUser } from 'app/entities/user/user.model';
import { IProductMedia } from 'app/entities/product-media/product-media.model';
import { IProductVariant } from 'app/entities/product-variant/product-variant.model';

export interface IProductMediaVariant {
  id: number;
  variantAttributeValues?: string | null;
  isMain?: boolean | null;
  sortOrder?: number | null;
  createdDate?: dayjs.Dayjs | null;
  modifiedDate?: dayjs.Dayjs | null;
  createdBy?: Pick<IUser, 'id'> | null;
  modifiedBy?: Pick<IUser, 'id'> | null;
  media?: Pick<IProductMedia, 'id'> | null;
  variant?: Pick<IProductVariant, 'id'> | null;
}

export type NewProductMediaVariant = Omit<IProductMediaVariant, 'id'> & { id: null };
