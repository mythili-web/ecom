import dayjs from 'dayjs/esm';
import { IUser } from 'app/entities/user/user.model';
import { IProduct } from 'app/entities/product/product.model';
import { MediaType } from 'app/entities/enumerations/media-type.model';

export interface IProductMedia {
  id: number;
  mediaUrl?: string | null;
  mediaType?: MediaType | null;
  altText?: string | null;
  title?: string | null;
  description?: string | null;
  isMain?: boolean | null;
  sortOrder?: number | null;
  fileSize?: number | null;
  mimeType?: string | null;
  width?: number | null;
  height?: number | null;
  duration?: number | null;
  thumbnailUrl?: string | null;
  isActive?: boolean | null;
  isVariantSpecific?: boolean | null;
  createdDate?: dayjs.Dayjs | null;
  modifiedDate?: dayjs.Dayjs | null;
  createdBy?: Pick<IUser, 'id'> | null;
  modifiedBy?: Pick<IUser, 'id'> | null;
  product?: Pick<IProduct, 'id'> | null;
}

export type NewProductMedia = Omit<IProductMedia, 'id'> & { id: null };
