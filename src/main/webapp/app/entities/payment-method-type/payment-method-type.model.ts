import dayjs from 'dayjs/esm';
import { IUser } from 'app/entities/user/user.model';
import { IPaymentCategory } from 'app/entities/payment-category/payment-category.model';
import { ISecurityLevel } from 'app/entities/security-level/security-level.model';

export interface IPaymentMethodType {
  id: number;
  code?: string | null;
  name?: string | null;
  displayName?: string | null;
  description?: string | null;
  isDigital?: boolean | null;
  requiresKyc?: boolean | null;
  isInstant?: boolean | null;
  logoUrl?: string | null;
  iconUrl?: string | null;
  isActive?: boolean | null;
  supportedCurrencies?: string | null;
  minimumAmount?: number | null;
  maximumAmount?: number | null;
  processingTime?: string | null;
  fees?: string | null;
  popularity?: number | null;
  ageRestriction?: number | null;
  sortOrder?: number | null;
  createdAt?: dayjs.Dayjs | null;
  updatedAt?: dayjs.Dayjs | null;
  createdBy?: Pick<IUser, 'id'> | null;
  modifiedBy?: Pick<IUser, 'id'> | null;
  category?: Pick<IPaymentCategory, 'id'> | null;
  securityLevel?: Pick<ISecurityLevel, 'id'> | null;
}

export type NewPaymentMethodType = Omit<IPaymentMethodType, 'id'> & { id: null };
