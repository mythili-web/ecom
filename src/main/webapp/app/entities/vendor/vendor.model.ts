import dayjs from 'dayjs/esm';
import { BusinessType } from 'app/entities/enumerations/business-type.model';

export interface IVendor {
  id: number;
  name?: string | null;
  companyName?: string | null;
  email?: string | null;
  phone?: string | null;
  website?: string | null;
  description?: string | null;
  logo?: string | null;
  rating?: number | null;
  isActive?: boolean | null;
  isVerified?: boolean | null;
  verificationDate?: dayjs.Dayjs | null;
  commissionRate?: number | null;
  businessType?: BusinessType | null;
  taxNumber?: string | null;
  businessLicense?: string | null;
  bankAccountDetails?: string | null;
  joinedDate?: dayjs.Dayjs | null;
  lastActiveDate?: dayjs.Dayjs | null;
}

export type NewVendor = Omit<IVendor, 'id'> & { id: null };
