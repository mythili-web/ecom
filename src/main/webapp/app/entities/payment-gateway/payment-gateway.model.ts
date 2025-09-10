import dayjs from 'dayjs/esm';
import { IUser } from 'app/entities/user/user.model';
import { ICountry } from 'app/entities/country/country.model';

export interface IPaymentGateway {
  id: number;
  name?: string | null;
  code?: string | null;
  description?: string | null;
  isActive?: boolean | null;
  supportedCurrencies?: string | null;
  supportedCountries?: string | null;
  logoUrl?: string | null;
  websiteUrl?: string | null;
  apiVersion?: string | null;
  testMode?: boolean | null;
  configuration?: string | null;
  processingTime?: string | null;
  sortOrder?: number | null;
  globalFees?: string | null;
  requiresSsl?: boolean | null;
  webhookUrl?: string | null;
  supportEmail?: string | null;
  supportPhone?: string | null;
  createdDate?: dayjs.Dayjs | null;
  modifiedDate?: dayjs.Dayjs | null;
  createdBy?: Pick<IUser, 'id'> | null;
  modifiedBy?: Pick<IUser, 'id'> | null;
  country?: Pick<ICountry, 'id'> | null;
}

export type NewPaymentGateway = Omit<IPaymentGateway, 'id'> & { id: null };
