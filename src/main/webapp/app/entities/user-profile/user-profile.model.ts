import dayjs from 'dayjs/esm';
import { IUser } from 'app/entities/user/user.model';
import { ICountry } from 'app/entities/country/country.model';
import { Gender } from 'app/entities/enumerations/gender.model';
import { RegistrationSource } from 'app/entities/enumerations/registration-source.model';
import { AuthMethod } from 'app/entities/enumerations/auth-method.model';

export interface IUserProfile {
  id: number;
  phoneNumber?: string | null;
  alternateEmail?: string | null;
  dateOfBirth?: dayjs.Dayjs | null;
  gender?: Gender | null;
  profilePicture?: string | null;
  isEmailVerified?: boolean | null;
  isPhoneVerified?: boolean | null;
  preferredLanguage?: string | null;
  timezone?: string | null;
  lastLoginAt?: dayjs.Dayjs | null;
  isActive?: boolean | null;
  primaryRole?: string | null;
  registrationSource?: RegistrationSource | null;
  preferredAuthMethod?: AuthMethod | null;
  countryCode?: string | null;
  phoneCountryCode?: string | null;
  formattedPhoneNumber?: string | null;
  phoneVerifiedAt?: dayjs.Dayjs | null;
  emailVerifiedAt?: dayjs.Dayjs | null;
  lastLoginMethod?: AuthMethod | null;
  failedLoginAttempts?: number | null;
  accountLockedUntil?: dayjs.Dayjs | null;
  twoFactorEnabled?: boolean | null;
  twoFactorSecret?: string | null;
  backupCodes?: string | null;
  createdDate?: dayjs.Dayjs | null;
  modifiedDate?: dayjs.Dayjs | null;
  user?: Pick<IUser, 'id' | 'login'> | null;
  country?: Pick<ICountry, 'id'> | null;
  createdBy?: Pick<IUser, 'id'> | null;
  modifiedBy?: Pick<IUser, 'id'> | null;
}

export type NewUserProfile = Omit<IUserProfile, 'id'> & { id: null };
