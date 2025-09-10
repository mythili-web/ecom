import dayjs from 'dayjs/esm';
import { IUser } from 'app/entities/user/user.model';
import { IUserProfile } from 'app/entities/user-profile/user-profile.model';
import { KBCategory } from 'app/entities/enumerations/kb-category.model';
import { KBDifficulty } from 'app/entities/enumerations/kb-difficulty.model';
import { ReviewStatus } from 'app/entities/enumerations/review-status.model';

export interface IKnowledgeBase {
  id: number;
  title?: string | null;
  content?: string | null;
  summary?: string | null;
  category?: KBCategory | null;
  subCategory?: string | null;
  tags?: string | null;
  keywords?: string | null;
  difficulty?: KBDifficulty | null;
  viewCount?: number | null;
  likeCount?: number | null;
  dislikeCount?: number | null;
  isPublic?: boolean | null;
  isPinned?: boolean | null;
  isFeatured?: boolean | null;
  attachments?: string | null;
  relatedArticles?: string | null;
  reviewStatus?: ReviewStatus | null;
  reviewNotes?: string | null;
  lastReviewDate?: dayjs.Dayjs | null;
  publishDate?: dayjs.Dayjs | null;
  expiryDate?: dayjs.Dayjs | null;
  version?: number | null;
  language?: string | null;
  geoRestrictions?: string | null;
  createdDate?: dayjs.Dayjs | null;
  updatedDate?: dayjs.Dayjs | null;
  isActive?: boolean | null;
  createdBy?: Pick<IUser, 'id'> | null;
  author?: Pick<IUserProfile, 'id'> | null;
  reviewer?: Pick<IUserProfile, 'id'> | null;
}

export type NewKnowledgeBase = Omit<IKnowledgeBase, 'id'> & { id: null };
