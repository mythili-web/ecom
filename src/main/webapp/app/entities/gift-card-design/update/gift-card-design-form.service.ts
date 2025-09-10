import { Injectable } from '@angular/core';
import { FormGroup, FormControl, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';
import { DATE_TIME_FORMAT } from 'app/config/input.constants';
import { IGiftCardDesign, NewGiftCardDesign } from '../gift-card-design.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IGiftCardDesign for edit and NewGiftCardDesignFormGroupInput for create.
 */
type GiftCardDesignFormGroupInput = IGiftCardDesign | PartialWithRequiredKeyOf<NewGiftCardDesign>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends IGiftCardDesign | NewGiftCardDesign> = Omit<T, 'createdAt'> & {
  createdAt?: string | null;
};

type GiftCardDesignFormRawValue = FormValueOf<IGiftCardDesign>;

type NewGiftCardDesignFormRawValue = FormValueOf<NewGiftCardDesign>;

type GiftCardDesignFormDefaults = Pick<NewGiftCardDesign, 'id' | 'isActive' | 'isDefault' | 'createdAt'>;

type GiftCardDesignFormGroupContent = {
  id: FormControl<GiftCardDesignFormRawValue['id'] | NewGiftCardDesign['id']>;
  name: FormControl<GiftCardDesignFormRawValue['name']>;
  description: FormControl<GiftCardDesignFormRawValue['description']>;
  imageUrl: FormControl<GiftCardDesignFormRawValue['imageUrl']>;
  thumbnailUrl: FormControl<GiftCardDesignFormRawValue['thumbnailUrl']>;
  category: FormControl<GiftCardDesignFormRawValue['category']>;
  isActive: FormControl<GiftCardDesignFormRawValue['isActive']>;
  isDefault: FormControl<GiftCardDesignFormRawValue['isDefault']>;
  sortOrder: FormControl<GiftCardDesignFormRawValue['sortOrder']>;
  occasionTags: FormControl<GiftCardDesignFormRawValue['occasionTags']>;
  colorScheme: FormControl<GiftCardDesignFormRawValue['colorScheme']>;
  designTemplate: FormControl<GiftCardDesignFormRawValue['designTemplate']>;
  createdAt: FormControl<GiftCardDesignFormRawValue['createdAt']>;
  giftCard: FormControl<GiftCardDesignFormRawValue['giftCard']>;
};

export type GiftCardDesignFormGroup = FormGroup<GiftCardDesignFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class GiftCardDesignFormService {
  createGiftCardDesignFormGroup(giftCardDesign: GiftCardDesignFormGroupInput = { id: null }): GiftCardDesignFormGroup {
    const giftCardDesignRawValue = this.convertGiftCardDesignToGiftCardDesignRawValue({
      ...this.getFormDefaults(),
      ...giftCardDesign,
    });
    return new FormGroup<GiftCardDesignFormGroupContent>({
      id: new FormControl(
        { value: giftCardDesignRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        }
      ),
      name: new FormControl(giftCardDesignRawValue.name, {
        validators: [Validators.required, Validators.maxLength(100)],
      }),
      description: new FormControl(giftCardDesignRawValue.description, {
        validators: [Validators.maxLength(500)],
      }),
      imageUrl: new FormControl(giftCardDesignRawValue.imageUrl, {
        validators: [Validators.required],
      }),
      thumbnailUrl: new FormControl(giftCardDesignRawValue.thumbnailUrl),
      category: new FormControl(giftCardDesignRawValue.category, {
        validators: [Validators.required],
      }),
      isActive: new FormControl(giftCardDesignRawValue.isActive, {
        validators: [Validators.required],
      }),
      isDefault: new FormControl(giftCardDesignRawValue.isDefault),
      sortOrder: new FormControl(giftCardDesignRawValue.sortOrder),
      occasionTags: new FormControl(giftCardDesignRawValue.occasionTags),
      colorScheme: new FormControl(giftCardDesignRawValue.colorScheme, {
        validators: [Validators.maxLength(50)],
      }),
      designTemplate: new FormControl(giftCardDesignRawValue.designTemplate),
      createdAt: new FormControl(giftCardDesignRawValue.createdAt),
      giftCard: new FormControl(giftCardDesignRawValue.giftCard),
    });
  }

  getGiftCardDesign(form: GiftCardDesignFormGroup): IGiftCardDesign | NewGiftCardDesign {
    return this.convertGiftCardDesignRawValueToGiftCardDesign(
      form.getRawValue() as GiftCardDesignFormRawValue | NewGiftCardDesignFormRawValue
    );
  }

  resetForm(form: GiftCardDesignFormGroup, giftCardDesign: GiftCardDesignFormGroupInput): void {
    const giftCardDesignRawValue = this.convertGiftCardDesignToGiftCardDesignRawValue({ ...this.getFormDefaults(), ...giftCardDesign });
    form.reset(
      {
        ...giftCardDesignRawValue,
        id: { value: giftCardDesignRawValue.id, disabled: true },
      } as any /* cast to workaround https://github.com/angular/angular/issues/46458 */
    );
  }

  private getFormDefaults(): GiftCardDesignFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      isActive: false,
      isDefault: false,
      createdAt: currentTime,
    };
  }

  private convertGiftCardDesignRawValueToGiftCardDesign(
    rawGiftCardDesign: GiftCardDesignFormRawValue | NewGiftCardDesignFormRawValue
  ): IGiftCardDesign | NewGiftCardDesign {
    return {
      ...rawGiftCardDesign,
      createdAt: dayjs(rawGiftCardDesign.createdAt, DATE_TIME_FORMAT),
    };
  }

  private convertGiftCardDesignToGiftCardDesignRawValue(
    giftCardDesign: IGiftCardDesign | (Partial<NewGiftCardDesign> & GiftCardDesignFormDefaults)
  ): GiftCardDesignFormRawValue | PartialWithRequiredKeyOf<NewGiftCardDesignFormRawValue> {
    return {
      ...giftCardDesign,
      createdAt: giftCardDesign.createdAt ? giftCardDesign.createdAt.format(DATE_TIME_FORMAT) : undefined,
    };
  }
}
