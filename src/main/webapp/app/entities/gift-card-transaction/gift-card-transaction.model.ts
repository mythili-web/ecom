import dayjs from 'dayjs/esm';
import { IOrder } from 'app/entities/order/order.model';
import { IUserProfile } from 'app/entities/user-profile/user-profile.model';
import { IUser } from 'app/entities/user/user.model';
import { IGiftCard } from 'app/entities/gift-card/gift-card.model';
import { GiftCardTransactionType } from 'app/entities/enumerations/gift-card-transaction-type.model';

export interface IGiftCardTransaction {
  id: number;
  transactionType?: GiftCardTransactionType | null;
  amount?: number | null;
  balanceAfter?: number | null;
  transactionDate?: dayjs.Dayjs | null;
  description?: string | null;
  referenceNumber?: string | null;
  notes?: string | null;
  reversalReason?: string | null;
  isReversed?: boolean | null;
  reversedAt?: dayjs.Dayjs | null;
  authorizationCode?: string | null;
  merchantReference?: string | null;
  order?: Pick<IOrder, 'id'> | null;
  user?: Pick<IUserProfile, 'id'> | null;
  reversedBy?: Pick<IUser, 'id'> | null;
  giftCard?: Pick<IGiftCard, 'id'> | null;
}

export type NewGiftCardTransaction = Omit<IGiftCardTransaction, 'id'> & { id: null };
