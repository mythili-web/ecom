import dayjs from 'dayjs/esm';
import { LinkType } from 'app/entities/enumerations/link-type.model';
import { BannerPosition } from 'app/entities/enumerations/banner-position.model';
import { ICategory } from 'app/entities/category/category.model';

export interface IBanner {
  id: number;
  title?: string | null;
  description?: string | null;
  imageUrl?: string | null;
  mobileImageUrl?: string | null;
  linkUrl?: string | null;
  linkType?: LinkType | null;
  position?: BannerPosition | null;
  startDate?: dayjs.Dayjs | null;
  endDate?: dayjs.Dayjs | null;
  isActive?: boolean | null;
  priority?: number | null;
  clickCount?: number | null;
  impressionCount?: number | null;
  targetAudience?: string | null;
  deviceType?: string | null;
  category?: ICategory | null;
}

export type NewBanner = Omit<IBanner, 'id'> & { id: null };
