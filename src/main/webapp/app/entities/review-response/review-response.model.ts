import dayjs from 'dayjs/esm';
import { IUserProfile } from 'app/entities/user-profile/user-profile.model';
import { IReview } from 'app/entities/review/review.model';
import { ResponderType } from 'app/entities/enumerations/responder-type.model';

export interface IReviewResponse {
  id: number;
  response?: string | null;
  responseDate?: dayjs.Dayjs | null;
  responderType?: ResponderType | null;
  isPublic?: boolean | null;
  user?: Pick<IUserProfile, 'id'> | null;
  review?: Pick<IReview, 'id'> | null;
}

export type NewReviewResponse = Omit<IReviewResponse, 'id'> & { id: null };
