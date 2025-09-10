import dayjs from 'dayjs/esm';
import { IUser } from 'app/entities/user/user.model';
import { AuthMethod } from 'app/entities/enumerations/auth-method.model';

export interface ICountry {
  id: number;
  name?: string | null;
  code?: string | null;
  phoneCode?: string | null;
  currency?: string | null;
  timezone?: string | null;
  dateFormat?: string | null;
  isActive?: boolean | null;
  supportedPaymentGateways?: string | null;
  supportedLanguages?: string | null;
  taxRate?: number | null;
  primaryAuthMethod?: AuthMethod | null;
  secondaryAuthMethod?: AuthMethod | null;
  phoneNumberFormat?: string | null;
  requirePhoneVerification?: boolean | null;
  requireEmailVerification?: boolean | null;
  allowSocialLogin?: boolean | null;
  supportedSocialProviders?: string | null;
  otpLength?: number | null;
  otpExpiryMinutes?: number | null;
  createdDate?: dayjs.Dayjs | null;
  modifiedDate?: dayjs.Dayjs | null;
  createdBy?: Pick<IUser, 'id'> | null;
  modifiedBy?: Pick<IUser, 'id'> | null;
}

export type NewCountry = Omit<ICountry, 'id'> & { id: null };
