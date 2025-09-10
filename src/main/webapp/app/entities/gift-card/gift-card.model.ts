import dayjs from 'dayjs/esm';
import { IUserProfile } from 'app/entities/user-profile/user-profile.model';
import { GiftCardDeliveryMethod } from 'app/entities/enumerations/gift-card-delivery-method.model';

export interface IGiftCard {
  id: number;
  code?: string | null;
  balance?: number | null;
  originalAmount?: number | null;
  issuedDate?: dayjs.Dayjs | null;
  activationDate?: dayjs.Dayjs | null;
  expiryDate?: dayjs.Dayjs | null;
  isActive?: boolean | null;
  recipientEmail?: string | null;
  recipientName?: string | null;
  recipientPhone?: string | null;
  message?: string | null;
  purchaserEmail?: string | null;
  purchaserName?: string | null;
  purchaserPhone?: string | null;
  deliveryMethod?: GiftCardDeliveryMethod | null;
  scheduledDeliveryDate?: dayjs.Dayjs | null;
  isDelivered?: boolean | null;
  deliveredAt?: dayjs.Dayjs | null;
  lastUsedAt?: dayjs.Dayjs | null;
  usageCount?: number | null;
  pin?: string | null;
  isRedeemable?: boolean | null;
  restrictedCategories?: string | null;
  minimumOrderValue?: number | null;
  createdAt?: dayjs.Dayjs | null;
  updatedAt?: dayjs.Dayjs | null;
  purchaser?: Pick<IUserProfile, 'id'> | null;
}

export type NewGiftCard = Omit<IGiftCard, 'id'> & { id: null };
