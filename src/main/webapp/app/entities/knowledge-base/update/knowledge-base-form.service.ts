import { Injectable } from '@angular/core';
import { FormGroup, FormControl, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';
import { DATE_TIME_FORMAT } from 'app/config/input.constants';
import { IKnowledgeBase, NewKnowledgeBase } from '../knowledge-base.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IKnowledgeBase for edit and NewKnowledgeBaseFormGroupInput for create.
 */
type KnowledgeBaseFormGroupInput = IKnowledgeBase | PartialWithRequiredKeyOf<NewKnowledgeBase>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends IKnowledgeBase | NewKnowledgeBase> = Omit<
  T,
  'lastReviewDate' | 'publishDate' | 'expiryDate' | 'createdDate' | 'updatedDate'
> & {
  lastReviewDate?: string | null;
  publishDate?: string | null;
  expiryDate?: string | null;
  createdDate?: string | null;
  updatedDate?: string | null;
};

type KnowledgeBaseFormRawValue = FormValueOf<IKnowledgeBase>;

type NewKnowledgeBaseFormRawValue = FormValueOf<NewKnowledgeBase>;

type KnowledgeBaseFormDefaults = Pick<
  NewKnowledgeBase,
  | 'id'
  | 'isPublic'
  | 'isPinned'
  | 'isFeatured'
  | 'lastReviewDate'
  | 'publishDate'
  | 'expiryDate'
  | 'createdDate'
  | 'updatedDate'
  | 'isActive'
>;

type KnowledgeBaseFormGroupContent = {
  id: FormControl<KnowledgeBaseFormRawValue['id'] | NewKnowledgeBase['id']>;
  title: FormControl<KnowledgeBaseFormRawValue['title']>;
  content: FormControl<KnowledgeBaseFormRawValue['content']>;
  summary: FormControl<KnowledgeBaseFormRawValue['summary']>;
  category: FormControl<KnowledgeBaseFormRawValue['category']>;
  subCategory: FormControl<KnowledgeBaseFormRawValue['subCategory']>;
  tags: FormControl<KnowledgeBaseFormRawValue['tags']>;
  keywords: FormControl<KnowledgeBaseFormRawValue['keywords']>;
  difficulty: FormControl<KnowledgeBaseFormRawValue['difficulty']>;
  viewCount: FormControl<KnowledgeBaseFormRawValue['viewCount']>;
  likeCount: FormControl<KnowledgeBaseFormRawValue['likeCount']>;
  dislikeCount: FormControl<KnowledgeBaseFormRawValue['dislikeCount']>;
  isPublic: FormControl<KnowledgeBaseFormRawValue['isPublic']>;
  isPinned: FormControl<KnowledgeBaseFormRawValue['isPinned']>;
  isFeatured: FormControl<KnowledgeBaseFormRawValue['isFeatured']>;
  attachments: FormControl<KnowledgeBaseFormRawValue['attachments']>;
  relatedArticles: FormControl<KnowledgeBaseFormRawValue['relatedArticles']>;
  reviewStatus: FormControl<KnowledgeBaseFormRawValue['reviewStatus']>;
  reviewNotes: FormControl<KnowledgeBaseFormRawValue['reviewNotes']>;
  lastReviewDate: FormControl<KnowledgeBaseFormRawValue['lastReviewDate']>;
  publishDate: FormControl<KnowledgeBaseFormRawValue['publishDate']>;
  expiryDate: FormControl<KnowledgeBaseFormRawValue['expiryDate']>;
  version: FormControl<KnowledgeBaseFormRawValue['version']>;
  language: FormControl<KnowledgeBaseFormRawValue['language']>;
  geoRestrictions: FormControl<KnowledgeBaseFormRawValue['geoRestrictions']>;
  createdDate: FormControl<KnowledgeBaseFormRawValue['createdDate']>;
  updatedDate: FormControl<KnowledgeBaseFormRawValue['updatedDate']>;
  isActive: FormControl<KnowledgeBaseFormRawValue['isActive']>;
  createdBy: FormControl<KnowledgeBaseFormRawValue['createdBy']>;
  author: FormControl<KnowledgeBaseFormRawValue['author']>;
  reviewer: FormControl<KnowledgeBaseFormRawValue['reviewer']>;
};

export type KnowledgeBaseFormGroup = FormGroup<KnowledgeBaseFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class KnowledgeBaseFormService {
  createKnowledgeBaseFormGroup(knowledgeBase: KnowledgeBaseFormGroupInput = { id: null }): KnowledgeBaseFormGroup {
    const knowledgeBaseRawValue = this.convertKnowledgeBaseToKnowledgeBaseRawValue({
      ...this.getFormDefaults(),
      ...knowledgeBase,
    });
    return new FormGroup<KnowledgeBaseFormGroupContent>({
      id: new FormControl(
        { value: knowledgeBaseRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        }
      ),
      title: new FormControl(knowledgeBaseRawValue.title, {
        validators: [Validators.required, Validators.maxLength(255)],
      }),
      content: new FormControl(knowledgeBaseRawValue.content, {
        validators: [Validators.required, Validators.maxLength(10000)],
      }),
      summary: new FormControl(knowledgeBaseRawValue.summary, {
        validators: [Validators.maxLength(500)],
      }),
      category: new FormControl(knowledgeBaseRawValue.category, {
        validators: [Validators.required],
      }),
      subCategory: new FormControl(knowledgeBaseRawValue.subCategory, {
        validators: [Validators.maxLength(100)],
      }),
      tags: new FormControl(knowledgeBaseRawValue.tags),
      keywords: new FormControl(knowledgeBaseRawValue.keywords),
      difficulty: new FormControl(knowledgeBaseRawValue.difficulty, {
        validators: [Validators.required],
      }),
      viewCount: new FormControl(knowledgeBaseRawValue.viewCount, {
        validators: [Validators.min(0)],
      }),
      likeCount: new FormControl(knowledgeBaseRawValue.likeCount, {
        validators: [Validators.min(0)],
      }),
      dislikeCount: new FormControl(knowledgeBaseRawValue.dislikeCount, {
        validators: [Validators.min(0)],
      }),
      isPublic: new FormControl(knowledgeBaseRawValue.isPublic, {
        validators: [Validators.required],
      }),
      isPinned: new FormControl(knowledgeBaseRawValue.isPinned, {
        validators: [Validators.required],
      }),
      isFeatured: new FormControl(knowledgeBaseRawValue.isFeatured, {
        validators: [Validators.required],
      }),
      attachments: new FormControl(knowledgeBaseRawValue.attachments),
      relatedArticles: new FormControl(knowledgeBaseRawValue.relatedArticles),
      reviewStatus: new FormControl(knowledgeBaseRawValue.reviewStatus, {
        validators: [Validators.required],
      }),
      reviewNotes: new FormControl(knowledgeBaseRawValue.reviewNotes, {
        validators: [Validators.maxLength(1000)],
      }),
      lastReviewDate: new FormControl(knowledgeBaseRawValue.lastReviewDate),
      publishDate: new FormControl(knowledgeBaseRawValue.publishDate),
      expiryDate: new FormControl(knowledgeBaseRawValue.expiryDate),
      version: new FormControl(knowledgeBaseRawValue.version, {
        validators: [Validators.min(1)],
      }),
      language: new FormControl(knowledgeBaseRawValue.language, {
        validators: [Validators.maxLength(10)],
      }),
      geoRestrictions: new FormControl(knowledgeBaseRawValue.geoRestrictions),
      createdDate: new FormControl(knowledgeBaseRawValue.createdDate, {
        validators: [Validators.required],
      }),
      updatedDate: new FormControl(knowledgeBaseRawValue.updatedDate),
      isActive: new FormControl(knowledgeBaseRawValue.isActive, {
        validators: [Validators.required],
      }),
      createdBy: new FormControl(knowledgeBaseRawValue.createdBy, {
        validators: [Validators.required],
      }),
      author: new FormControl(knowledgeBaseRawValue.author),
      reviewer: new FormControl(knowledgeBaseRawValue.reviewer),
    });
  }

  getKnowledgeBase(form: KnowledgeBaseFormGroup): IKnowledgeBase | NewKnowledgeBase {
    return this.convertKnowledgeBaseRawValueToKnowledgeBase(form.getRawValue() as KnowledgeBaseFormRawValue | NewKnowledgeBaseFormRawValue);
  }

  resetForm(form: KnowledgeBaseFormGroup, knowledgeBase: KnowledgeBaseFormGroupInput): void {
    const knowledgeBaseRawValue = this.convertKnowledgeBaseToKnowledgeBaseRawValue({ ...this.getFormDefaults(), ...knowledgeBase });
    form.reset(
      {
        ...knowledgeBaseRawValue,
        id: { value: knowledgeBaseRawValue.id, disabled: true },
      } as any /* cast to workaround https://github.com/angular/angular/issues/46458 */
    );
  }

  private getFormDefaults(): KnowledgeBaseFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      isPublic: false,
      isPinned: false,
      isFeatured: false,
      lastReviewDate: currentTime,
      publishDate: currentTime,
      expiryDate: currentTime,
      createdDate: currentTime,
      updatedDate: currentTime,
      isActive: false,
    };
  }

  private convertKnowledgeBaseRawValueToKnowledgeBase(
    rawKnowledgeBase: KnowledgeBaseFormRawValue | NewKnowledgeBaseFormRawValue
  ): IKnowledgeBase | NewKnowledgeBase {
    return {
      ...rawKnowledgeBase,
      lastReviewDate: dayjs(rawKnowledgeBase.lastReviewDate, DATE_TIME_FORMAT),
      publishDate: dayjs(rawKnowledgeBase.publishDate, DATE_TIME_FORMAT),
      expiryDate: dayjs(rawKnowledgeBase.expiryDate, DATE_TIME_FORMAT),
      createdDate: dayjs(rawKnowledgeBase.createdDate, DATE_TIME_FORMAT),
      updatedDate: dayjs(rawKnowledgeBase.updatedDate, DATE_TIME_FORMAT),
    };
  }

  private convertKnowledgeBaseToKnowledgeBaseRawValue(
    knowledgeBase: IKnowledgeBase | (Partial<NewKnowledgeBase> & KnowledgeBaseFormDefaults)
  ): KnowledgeBaseFormRawValue | PartialWithRequiredKeyOf<NewKnowledgeBaseFormRawValue> {
    return {
      ...knowledgeBase,
      lastReviewDate: knowledgeBase.lastReviewDate ? knowledgeBase.lastReviewDate.format(DATE_TIME_FORMAT) : undefined,
      publishDate: knowledgeBase.publishDate ? knowledgeBase.publishDate.format(DATE_TIME_FORMAT) : undefined,
      expiryDate: knowledgeBase.expiryDate ? knowledgeBase.expiryDate.format(DATE_TIME_FORMAT) : undefined,
      createdDate: knowledgeBase.createdDate ? knowledgeBase.createdDate.format(DATE_TIME_FORMAT) : undefined,
      updatedDate: knowledgeBase.updatedDate ? knowledgeBase.updatedDate.format(DATE_TIME_FORMAT) : undefined,
    };
  }
}
