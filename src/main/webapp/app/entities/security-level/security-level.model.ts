import dayjs from 'dayjs/esm';

export interface ISecurityLevel {
  id: number;
  code?: string | null;
  name?: string | null;
  description?: string | null;
  requirementsList?: string | null;
  riskScore?: number | null;
  isActive?: boolean | null;
  sortOrder?: number | null;
  createdAt?: dayjs.Dayjs | null;
  updatedAt?: dayjs.Dayjs | null;
}

export type NewSecurityLevel = Omit<ISecurityLevel, 'id'> & { id: null };
