import dayjs from 'dayjs/esm';
import { IUser } from 'app/entities/user/user.model';
import { TemplateType } from 'app/entities/enumerations/template-type.model';
import { SupportCategory } from 'app/entities/enumerations/support-category.model';

export interface IResponseTemplate {
  id: number;
  templateName?: string | null;
  subject?: string | null;
  content?: string | null;
  templateType?: TemplateType | null;
  category?: SupportCategory | null;
  language?: string | null;
  isPublic?: boolean | null;
  usageCount?: number | null;
  lastUsedDate?: dayjs.Dayjs | null;
  tags?: string | null;
  variables?: string | null;
  isActive?: boolean | null;
  createdDate?: dayjs.Dayjs | null;
  updatedDate?: dayjs.Dayjs | null;
  createdBy?: Pick<IUser, 'id'> | null;
  modifiedBy?: Pick<IUser, 'id'> | null;
}

export type NewResponseTemplate = Omit<IResponseTemplate, 'id'> & { id: null };
