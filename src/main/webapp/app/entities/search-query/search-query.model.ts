import dayjs from 'dayjs/esm';
import { IUserProfile } from 'app/entities/user-profile/user-profile.model';

export interface ISearchQuery {
  id: number;
  query?: string | null;
  results?: number | null;
  clickthrough?: number | null;
  searchDate?: dayjs.Dayjs | null;
  sessionId?: string | null;
  filters?: string | null;
  sortBy?: string | null;
  pageNumber?: number | null;
  ipAddress?: string | null;
  userAgent?: string | null;
  user?: Pick<IUserProfile, 'id'> | null;
}

export type NewSearchQuery = Omit<ISearchQuery, 'id'> & { id: null };
