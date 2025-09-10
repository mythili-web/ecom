import dayjs from 'dayjs/esm';
import { IUser } from 'app/entities/user/user.model';
import { ICategory } from 'app/entities/category/category.model';
import { IVendor } from 'app/entities/vendor/vendor.model';
import { StockStatus } from 'app/entities/enumerations/stock-status.model';
import { ProductVisibility } from 'app/entities/enumerations/product-visibility.model';

export interface IProduct {
  id: number;
  name?: string | null;
  description?: string | null;
  shortDescription?: string | null;
  sku?: string | null;
  barcode?: string | null;
  price?: number | null;
  discountPrice?: number | null;
  weight?: number | null;
  dimensions?: string | null;
  isActive?: boolean | null;
  isFeatured?: boolean | null;
  isDigital?: boolean | null;
  isVirtual?: boolean | null;
  allowBackorder?: boolean | null;
  trackQuantity?: boolean | null;
  minimumQuantity?: number | null;
  maximumQuantity?: number | null;
  stockStatus?: StockStatus | null;
  visibility?: ProductVisibility | null;
  metaTitle?: string | null;
  metaDescription?: string | null;
  metaKeywords?: string | null;
  tags?: string | null;
  averageRating?: number | null;
  totalReviews?: number | null;
  totalSales?: number | null;
  createdDate?: dayjs.Dayjs | null;
  modifiedDate?: dayjs.Dayjs | null;
  createdBy?: Pick<IUser, 'id'> | null;
  modifiedBy?: Pick<IUser, 'id'> | null;
  category?: Pick<ICategory, 'id'> | null;
  vendor?: Pick<IVendor, 'id'> | null;
}

export type NewProduct = Omit<IProduct, 'id'> & { id: null };
