import dayjs from 'dayjs/esm';
import { ICountry } from 'app/entities/country/country.model';
import { IUser } from 'app/entities/user/user.model';
import { IUserProfile } from 'app/entities/user-profile/user-profile.model';
import { OtpType } from 'app/entities/enumerations/otp-type.model';
import { OtpPurpose } from 'app/entities/enumerations/otp-purpose.model';

export interface IOtpVerification {
  id: number;
  identifier?: string | null;
  otp?: string | null;
  otpType?: OtpType | null;
  purpose?: OtpPurpose | null;
  isUsed?: boolean | null;
  attemptsCount?: number | null;
  maxAttempts?: number | null;
  generatedAt?: dayjs.Dayjs | null;
  expiresAt?: dayjs.Dayjs | null;
  verifiedAt?: dayjs.Dayjs | null;
  ipAddress?: string | null;
  userAgent?: string | null;
  deviceFingerprint?: string | null;
  createdDate?: dayjs.Dayjs | null;
  modifiedDate?: dayjs.Dayjs | null;
  country?: Pick<ICountry, 'id'> | null;
  createdBy?: Pick<IUser, 'id'> | null;
  modifiedBy?: Pick<IUser, 'id'> | null;
  user?: Pick<IUserProfile, 'id'> | null;
}

export type NewOtpVerification = Omit<IOtpVerification, 'id'> & { id: null };
