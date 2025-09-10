import { Injectable } from '@angular/core';
import { FormGroup, FormControl, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';
import { DATE_TIME_FORMAT } from 'app/config/input.constants';
import { IGiftCard, NewGiftCard } from '../gift-card.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IGiftCard for edit and NewGiftCardFormGroupInput for create.
 */
type GiftCardFormGroupInput = IGiftCard | PartialWithRequiredKeyOf<NewGiftCard>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends IGiftCard | NewGiftCard> = Omit<
  T,
  'issuedDate' | 'activationDate' | 'deliveredAt' | 'lastUsedAt' | 'createdAt' | 'updatedAt'
> & {
  issuedDate?: string | null;
  activationDate?: string | null;
  deliveredAt?: string | null;
  lastUsedAt?: string | null;
  createdAt?: string | null;
  updatedAt?: string | null;
};

type GiftCardFormRawValue = FormValueOf<IGiftCard>;

type NewGiftCardFormRawValue = FormValueOf<NewGiftCard>;

type GiftCardFormDefaults = Pick<
  NewGiftCard,
  | 'id'
  | 'issuedDate'
  | 'activationDate'
  | 'isActive'
  | 'isDelivered'
  | 'deliveredAt'
  | 'lastUsedAt'
  | 'isRedeemable'
  | 'createdAt'
  | 'updatedAt'
>;

type GiftCardFormGroupContent = {
  id: FormControl<GiftCardFormRawValue['id'] | NewGiftCard['id']>;
  code: FormControl<GiftCardFormRawValue['code']>;
  balance: FormControl<GiftCardFormRawValue['balance']>;
  originalAmount: FormControl<GiftCardFormRawValue['originalAmount']>;
  issuedDate: FormControl<GiftCardFormRawValue['issuedDate']>;
  activationDate: FormControl<GiftCardFormRawValue['activationDate']>;
  expiryDate: FormControl<GiftCardFormRawValue['expiryDate']>;
  isActive: FormControl<GiftCardFormRawValue['isActive']>;
  recipientEmail: FormControl<GiftCardFormRawValue['recipientEmail']>;
  recipientName: FormControl<GiftCardFormRawValue['recipientName']>;
  recipientPhone: FormControl<GiftCardFormRawValue['recipientPhone']>;
  message: FormControl<GiftCardFormRawValue['message']>;
  purchaserEmail: FormControl<GiftCardFormRawValue['purchaserEmail']>;
  purchaserName: FormControl<GiftCardFormRawValue['purchaserName']>;
  purchaserPhone: FormControl<GiftCardFormRawValue['purchaserPhone']>;
  deliveryMethod: FormControl<GiftCardFormRawValue['deliveryMethod']>;
  scheduledDeliveryDate: FormControl<GiftCardFormRawValue['scheduledDeliveryDate']>;
  isDelivered: FormControl<GiftCardFormRawValue['isDelivered']>;
  deliveredAt: FormControl<GiftCardFormRawValue['deliveredAt']>;
  lastUsedAt: FormControl<GiftCardFormRawValue['lastUsedAt']>;
  usageCount: FormControl<GiftCardFormRawValue['usageCount']>;
  pin: FormControl<GiftCardFormRawValue['pin']>;
  isRedeemable: FormControl<GiftCardFormRawValue['isRedeemable']>;
  restrictedCategories: FormControl<GiftCardFormRawValue['restrictedCategories']>;
  minimumOrderValue: FormControl<GiftCardFormRawValue['minimumOrderValue']>;
  createdAt: FormControl<GiftCardFormRawValue['createdAt']>;
  updatedAt: FormControl<GiftCardFormRawValue['updatedAt']>;
  purchaser: FormControl<GiftCardFormRawValue['purchaser']>;
};

export type GiftCardFormGroup = FormGroup<GiftCardFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class GiftCardFormService {
  createGiftCardFormGroup(giftCard: GiftCardFormGroupInput = { id: null }): GiftCardFormGroup {
    const giftCardRawValue = this.convertGiftCardToGiftCardRawValue({
      ...this.getFormDefaults(),
      ...giftCard,
    });
    return new FormGroup<GiftCardFormGroupContent>({
      id: new FormControl(
        { value: giftCardRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        }
      ),
      code: new FormControl(giftCardRawValue.code, {
        validators: [Validators.required, Validators.maxLength(50)],
      }),
      balance: new FormControl(giftCardRawValue.balance, {
        validators: [Validators.required, Validators.min(0)],
      }),
      originalAmount: new FormControl(giftCardRawValue.originalAmount, {
        validators: [Validators.required, Validators.min(0)],
      }),
      issuedDate: new FormControl(giftCardRawValue.issuedDate, {
        validators: [Validators.required],
      }),
      activationDate: new FormControl(giftCardRawValue.activationDate),
      expiryDate: new FormControl(giftCardRawValue.expiryDate),
      isActive: new FormControl(giftCardRawValue.isActive, {
        validators: [Validators.required],
      }),
      recipientEmail: new FormControl(giftCardRawValue.recipientEmail, {
        validators: [Validators.maxLength(255)],
      }),
      recipientName: new FormControl(giftCardRawValue.recipientName, {
        validators: [Validators.maxLength(200)],
      }),
      recipientPhone: new FormControl(giftCardRawValue.recipientPhone, {
        validators: [Validators.maxLength(20)],
      }),
      message: new FormControl(giftCardRawValue.message, {
        validators: [Validators.maxLength(1000)],
      }),
      purchaserEmail: new FormControl(giftCardRawValue.purchaserEmail, {
        validators: [Validators.maxLength(255)],
      }),
      purchaserName: new FormControl(giftCardRawValue.purchaserName, {
        validators: [Validators.maxLength(200)],
      }),
      purchaserPhone: new FormControl(giftCardRawValue.purchaserPhone, {
        validators: [Validators.maxLength(20)],
      }),
      deliveryMethod: new FormControl(giftCardRawValue.deliveryMethod, {
        validators: [Validators.required],
      }),
      scheduledDeliveryDate: new FormControl(giftCardRawValue.scheduledDeliveryDate),
      isDelivered: new FormControl(giftCardRawValue.isDelivered),
      deliveredAt: new FormControl(giftCardRawValue.deliveredAt),
      lastUsedAt: new FormControl(giftCardRawValue.lastUsedAt),
      usageCount: new FormControl(giftCardRawValue.usageCount, {
        validators: [Validators.min(0)],
      }),
      pin: new FormControl(giftCardRawValue.pin, {
        validators: [Validators.maxLength(10)],
      }),
      isRedeemable: new FormControl(giftCardRawValue.isRedeemable),
      restrictedCategories: new FormControl(giftCardRawValue.restrictedCategories),
      minimumOrderValue: new FormControl(giftCardRawValue.minimumOrderValue, {
        validators: [Validators.min(0)],
      }),
      createdAt: new FormControl(giftCardRawValue.createdAt),
      updatedAt: new FormControl(giftCardRawValue.updatedAt),
      purchaser: new FormControl(giftCardRawValue.purchaser),
    });
  }

  getGiftCard(form: GiftCardFormGroup): IGiftCard | NewGiftCard {
    return this.convertGiftCardRawValueToGiftCard(form.getRawValue() as GiftCardFormRawValue | NewGiftCardFormRawValue);
  }

  resetForm(form: GiftCardFormGroup, giftCard: GiftCardFormGroupInput): void {
    const giftCardRawValue = this.convertGiftCardToGiftCardRawValue({ ...this.getFormDefaults(), ...giftCard });
    form.reset(
      {
        ...giftCardRawValue,
        id: { value: giftCardRawValue.id, disabled: true },
      } as any /* cast to workaround https://github.com/angular/angular/issues/46458 */
    );
  }

  private getFormDefaults(): GiftCardFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      issuedDate: currentTime,
      activationDate: currentTime,
      isActive: false,
      isDelivered: false,
      deliveredAt: currentTime,
      lastUsedAt: currentTime,
      isRedeemable: false,
      createdAt: currentTime,
      updatedAt: currentTime,
    };
  }

  private convertGiftCardRawValueToGiftCard(rawGiftCard: GiftCardFormRawValue | NewGiftCardFormRawValue): IGiftCard | NewGiftCard {
    return {
      ...rawGiftCard,
      issuedDate: dayjs(rawGiftCard.issuedDate, DATE_TIME_FORMAT),
      activationDate: dayjs(rawGiftCard.activationDate, DATE_TIME_FORMAT),
      deliveredAt: dayjs(rawGiftCard.deliveredAt, DATE_TIME_FORMAT),
      lastUsedAt: dayjs(rawGiftCard.lastUsedAt, DATE_TIME_FORMAT),
      createdAt: dayjs(rawGiftCard.createdAt, DATE_TIME_FORMAT),
      updatedAt: dayjs(rawGiftCard.updatedAt, DATE_TIME_FORMAT),
    };
  }

  private convertGiftCardToGiftCardRawValue(
    giftCard: IGiftCard | (Partial<NewGiftCard> & GiftCardFormDefaults)
  ): GiftCardFormRawValue | PartialWithRequiredKeyOf<NewGiftCardFormRawValue> {
    return {
      ...giftCard,
      issuedDate: giftCard.issuedDate ? giftCard.issuedDate.format(DATE_TIME_FORMAT) : undefined,
      activationDate: giftCard.activationDate ? giftCard.activationDate.format(DATE_TIME_FORMAT) : undefined,
      deliveredAt: giftCard.deliveredAt ? giftCard.deliveredAt.format(DATE_TIME_FORMAT) : undefined,
      lastUsedAt: giftCard.lastUsedAt ? giftCard.lastUsedAt.format(DATE_TIME_FORMAT) : undefined,
      createdAt: giftCard.createdAt ? giftCard.createdAt.format(DATE_TIME_FORMAT) : undefined,
      updatedAt: giftCard.updatedAt ? giftCard.updatedAt.format(DATE_TIME_FORMAT) : undefined,
    };
  }
}
