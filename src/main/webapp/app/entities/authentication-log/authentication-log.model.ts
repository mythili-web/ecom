import dayjs from 'dayjs/esm';
import { ICountry } from 'app/entities/country/country.model';
import { IUser } from 'app/entities/user/user.model';
import { IUserProfile } from 'app/entities/user-profile/user-profile.model';
import { AuthMethod } from 'app/entities/enumerations/auth-method.model';
import { AuthStatus } from 'app/entities/enumerations/auth-status.model';

export interface IAuthenticationLog {
  id: number;
  username?: string | null;
  authMethod?: AuthMethod | null;
  provider?: string | null;
  status?: AuthStatus | null;
  ipAddress?: string | null;
  userAgent?: string | null;
  location?: string | null;
  deviceInfo?: string | null;
  failureReason?: string | null;
  sessionId?: string | null;
  attemptedAt?: dayjs.Dayjs | null;
  completedAt?: dayjs.Dayjs | null;
  isSuccessful?: boolean | null;
  twoFactorUsed?: boolean | null;
  riskScore?: number | null;
  createdDate?: dayjs.Dayjs | null;
  modifiedDate?: dayjs.Dayjs | null;
  country?: Pick<ICountry, 'id'> | null;
  createdBy?: Pick<IUser, 'id'> | null;
  modifiedBy?: Pick<IUser, 'id'> | null;
  user?: Pick<IUserProfile, 'id'> | null;
}

export type NewAuthenticationLog = Omit<IAuthenticationLog, 'id'> & { id: null };
