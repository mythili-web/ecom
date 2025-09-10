export interface IFAQ {
  id: number;
  question?: string | null;
  answer?: string | null;
  category?: string | null;
  tags?: string | null;
  isActive?: boolean | null;
  viewCount?: number | null;
  helpfulCount?: number | null;
  sortOrder?: number | null;
  language?: string | null;
}

export type NewFAQ = Omit<IFAQ, 'id'> & { id: null };
