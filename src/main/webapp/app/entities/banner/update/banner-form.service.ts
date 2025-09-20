import { Injectable } from '@angular/core';
import { FormGroup, FormControl, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';
import { DATE_TIME_FORMAT } from 'app/config/input.constants';
import { IBanner, NewBanner } from '../banner.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IBanner for edit and NewBannerFormGroupInput for create.
 */
type BannerFormGroupInput = IBanner | PartialWithRequiredKeyOf<NewBanner>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends IBanner | NewBanner> = Omit<T, 'startDate' | 'endDate'> & {
  startDate?: string | null;
  endDate?: string | null;
};

type BannerFormRawValue = FormValueOf<IBanner>;

type NewBannerFormRawValue = FormValueOf<NewBanner>;

type BannerFormDefaults = Pick<NewBanner, 'id' | 'startDate' | 'endDate' | 'isActive'>;

type BannerFormGroupContent = {
  id: FormControl<BannerFormRawValue['id'] | NewBanner['id']>;
  title: FormControl<BannerFormRawValue['title']>;
  description: FormControl<BannerFormRawValue['description']>;
  imageUrl: FormControl<BannerFormRawValue['imageUrl']>;
  mobileImageUrl: FormControl<BannerFormRawValue['mobileImageUrl']>;
  linkUrl: FormControl<BannerFormRawValue['linkUrl']>;
  linkType: FormControl<BannerFormRawValue['linkType']>;
  position: FormControl<BannerFormRawValue['position']>;
  startDate: FormControl<BannerFormRawValue['startDate']>;
  endDate: FormControl<BannerFormRawValue['endDate']>;
  isActive: FormControl<BannerFormRawValue['isActive']>;
  priority: FormControl<BannerFormRawValue['priority']>;
  clickCount: FormControl<BannerFormRawValue['clickCount']>;
  impressionCount: FormControl<BannerFormRawValue['impressionCount']>;
  targetAudience: FormControl<BannerFormRawValue['targetAudience']>;
  deviceType: FormControl<BannerFormRawValue['deviceType']>;
  category: FormControl<BannerFormRawValue['category']>;
};

export type BannerFormGroup = FormGroup<BannerFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class BannerFormService {
  createBannerFormGroup(banner: BannerFormGroupInput = { id: null }): BannerFormGroup {
    const bannerRawValue = this.convertBannerToBannerRawValue({
      ...this.getFormDefaults(),
      ...banner,
    });
    return new FormGroup<BannerFormGroupContent>({
      id: new FormControl(
        { value: bannerRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        }
      ),
      title: new FormControl(bannerRawValue.title, {
        validators: [Validators.required, Validators.maxLength(200)],
      }),
      description: new FormControl(bannerRawValue.description, {
        validators: [Validators.maxLength(500)],
      }),
      imageUrl: new FormControl(bannerRawValue.imageUrl, {
        validators: [Validators.required],
      }),
      mobileImageUrl: new FormControl(bannerRawValue.mobileImageUrl),
      linkUrl: new FormControl(bannerRawValue.linkUrl),
      linkType: new FormControl(bannerRawValue.linkType),
      position: new FormControl(bannerRawValue.position, {
        validators: [Validators.required],
      }),
      startDate: new FormControl(bannerRawValue.startDate),
      endDate: new FormControl(bannerRawValue.endDate),
      isActive: new FormControl(bannerRawValue.isActive, {
        validators: [Validators.required],
      }),
      priority: new FormControl(bannerRawValue.priority),
      clickCount: new FormControl(bannerRawValue.clickCount, {
        validators: [Validators.min(0)],
      }),
      impressionCount: new FormControl(bannerRawValue.impressionCount, {
        validators: [Validators.min(0)],
      }),
      targetAudience: new FormControl(bannerRawValue.targetAudience),
      deviceType: new FormControl(bannerRawValue.deviceType),
      category: new FormControl(bannerRawValue.category),
    });
  }

  getBanner(form: BannerFormGroup): IBanner | NewBanner {
    return this.convertBannerRawValueToBanner(form.getRawValue() as BannerFormRawValue | NewBannerFormRawValue);
  }

  resetForm(form: BannerFormGroup, banner: BannerFormGroupInput): void {
    const bannerRawValue = this.convertBannerToBannerRawValue({ ...this.getFormDefaults(), ...banner });
    form.reset(
      {
        ...bannerRawValue,
        id: { value: bannerRawValue.id, disabled: true },
      } as any /* cast to workaround https://github.com/angular/angular/issues/46458 */
    );
  }

  private getFormDefaults(): BannerFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      startDate: currentTime,
      endDate: currentTime,
      isActive: false,
    };
  }

  private convertBannerRawValueToBanner(rawBanner: BannerFormRawValue | NewBannerFormRawValue): IBanner | NewBanner {
    return {
      ...rawBanner,
      startDate: dayjs(rawBanner.startDate, DATE_TIME_FORMAT),
      endDate: dayjs(rawBanner.endDate, DATE_TIME_FORMAT),
    };
  }

  private convertBannerToBannerRawValue(
    banner: IBanner | (Partial<NewBanner> & BannerFormDefaults)
  ): BannerFormRawValue | PartialWithRequiredKeyOf<NewBannerFormRawValue> {
    return {
      ...banner,
      startDate: banner.startDate ? banner.startDate.format(DATE_TIME_FORMAT) : undefined,
      endDate: banner.endDate ? banner.endDate.format(DATE_TIME_FORMAT) : undefined,
    };
  }
}
