import dayjs from 'dayjs/esm';
import { IUser } from 'app/entities/user/user.model';
import { TeamType } from 'app/entities/enumerations/team-type.model';

export interface ISupportTeam {
  id: number;
  teamName?: string | null;
  description?: string | null;
  teamType?: TeamType | null;
  maxMembers?: number | null;
  currentMemberCount?: number | null;
  managerIds?: string | null;
  skills?: string | null;
  categories?: string | null;
  operatingHours?: string | null;
  averageResolutionTime?: number | null;
  customerSatisfactionRating?: number | null;
  isActive?: boolean | null;
  createdDate?: dayjs.Dayjs | null;
  updatedDate?: dayjs.Dayjs | null;
  geoLocationIds?: string | null;
  createdBy?: Pick<IUser, 'id'> | null;
  modifiedBy?: Pick<IUser, 'id'> | null;
}

export type NewSupportTeam = Omit<ISupportTeam, 'id'> & { id: null };
