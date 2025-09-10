import dayjs from 'dayjs/esm';
import { IGiftCard } from 'app/entities/gift-card/gift-card.model';
import { GiftCardCategory } from 'app/entities/enumerations/gift-card-category.model';

export interface IGiftCardDesign {
  id: number;
  name?: string | null;
  description?: string | null;
  imageUrl?: string | null;
  thumbnailUrl?: string | null;
  category?: GiftCardCategory | null;
  isActive?: boolean | null;
  isDefault?: boolean | null;
  sortOrder?: number | null;
  occasionTags?: string | null;
  colorScheme?: string | null;
  designTemplate?: string | null;
  createdAt?: dayjs.Dayjs | null;
  giftCard?: Pick<IGiftCard, 'id'> | null;
}

export type NewGiftCardDesign = Omit<IGiftCardDesign, 'id'> & { id: null };
