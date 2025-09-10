import { Injectable } from '@angular/core';
import { FormGroup, FormControl, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';
import { DATE_TIME_FORMAT } from 'app/config/input.constants';
import { IGiftCardTransaction, NewGiftCardTransaction } from '../gift-card-transaction.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IGiftCardTransaction for edit and NewGiftCardTransactionFormGroupInput for create.
 */
type GiftCardTransactionFormGroupInput = IGiftCardTransaction | PartialWithRequiredKeyOf<NewGiftCardTransaction>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends IGiftCardTransaction | NewGiftCardTransaction> = Omit<T, 'transactionDate' | 'reversedAt'> & {
  transactionDate?: string | null;
  reversedAt?: string | null;
};

type GiftCardTransactionFormRawValue = FormValueOf<IGiftCardTransaction>;

type NewGiftCardTransactionFormRawValue = FormValueOf<NewGiftCardTransaction>;

type GiftCardTransactionFormDefaults = Pick<NewGiftCardTransaction, 'id' | 'transactionDate' | 'isReversed' | 'reversedAt'>;

type GiftCardTransactionFormGroupContent = {
  id: FormControl<GiftCardTransactionFormRawValue['id'] | NewGiftCardTransaction['id']>;
  transactionType: FormControl<GiftCardTransactionFormRawValue['transactionType']>;
  amount: FormControl<GiftCardTransactionFormRawValue['amount']>;
  balanceAfter: FormControl<GiftCardTransactionFormRawValue['balanceAfter']>;
  transactionDate: FormControl<GiftCardTransactionFormRawValue['transactionDate']>;
  description: FormControl<GiftCardTransactionFormRawValue['description']>;
  referenceNumber: FormControl<GiftCardTransactionFormRawValue['referenceNumber']>;
  notes: FormControl<GiftCardTransactionFormRawValue['notes']>;
  reversalReason: FormControl<GiftCardTransactionFormRawValue['reversalReason']>;
  isReversed: FormControl<GiftCardTransactionFormRawValue['isReversed']>;
  reversedAt: FormControl<GiftCardTransactionFormRawValue['reversedAt']>;
  authorizationCode: FormControl<GiftCardTransactionFormRawValue['authorizationCode']>;
  merchantReference: FormControl<GiftCardTransactionFormRawValue['merchantReference']>;
  order: FormControl<GiftCardTransactionFormRawValue['order']>;
  user: FormControl<GiftCardTransactionFormRawValue['user']>;
  reversedBy: FormControl<GiftCardTransactionFormRawValue['reversedBy']>;
  giftCard: FormControl<GiftCardTransactionFormRawValue['giftCard']>;
};

export type GiftCardTransactionFormGroup = FormGroup<GiftCardTransactionFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class GiftCardTransactionFormService {
  createGiftCardTransactionFormGroup(giftCardTransaction: GiftCardTransactionFormGroupInput = { id: null }): GiftCardTransactionFormGroup {
    const giftCardTransactionRawValue = this.convertGiftCardTransactionToGiftCardTransactionRawValue({
      ...this.getFormDefaults(),
      ...giftCardTransaction,
    });
    return new FormGroup<GiftCardTransactionFormGroupContent>({
      id: new FormControl(
        { value: giftCardTransactionRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        }
      ),
      transactionType: new FormControl(giftCardTransactionRawValue.transactionType, {
        validators: [Validators.required],
      }),
      amount: new FormControl(giftCardTransactionRawValue.amount, {
        validators: [Validators.required, Validators.min(0)],
      }),
      balanceAfter: new FormControl(giftCardTransactionRawValue.balanceAfter, {
        validators: [Validators.required, Validators.min(0)],
      }),
      transactionDate: new FormControl(giftCardTransactionRawValue.transactionDate, {
        validators: [Validators.required],
      }),
      description: new FormControl(giftCardTransactionRawValue.description, {
        validators: [Validators.maxLength(500)],
      }),
      referenceNumber: new FormControl(giftCardTransactionRawValue.referenceNumber, {
        validators: [Validators.maxLength(100)],
      }),
      notes: new FormControl(giftCardTransactionRawValue.notes, {
        validators: [Validators.maxLength(1000)],
      }),
      reversalReason: new FormControl(giftCardTransactionRawValue.reversalReason, {
        validators: [Validators.maxLength(500)],
      }),
      isReversed: new FormControl(giftCardTransactionRawValue.isReversed),
      reversedAt: new FormControl(giftCardTransactionRawValue.reversedAt),
      authorizationCode: new FormControl(giftCardTransactionRawValue.authorizationCode, {
        validators: [Validators.maxLength(100)],
      }),
      merchantReference: new FormControl(giftCardTransactionRawValue.merchantReference, {
        validators: [Validators.maxLength(100)],
      }),
      order: new FormControl(giftCardTransactionRawValue.order),
      user: new FormControl(giftCardTransactionRawValue.user),
      reversedBy: new FormControl(giftCardTransactionRawValue.reversedBy),
      giftCard: new FormControl(giftCardTransactionRawValue.giftCard),
    });
  }

  getGiftCardTransaction(form: GiftCardTransactionFormGroup): IGiftCardTransaction | NewGiftCardTransaction {
    return this.convertGiftCardTransactionRawValueToGiftCardTransaction(
      form.getRawValue() as GiftCardTransactionFormRawValue | NewGiftCardTransactionFormRawValue
    );
  }

  resetForm(form: GiftCardTransactionFormGroup, giftCardTransaction: GiftCardTransactionFormGroupInput): void {
    const giftCardTransactionRawValue = this.convertGiftCardTransactionToGiftCardTransactionRawValue({
      ...this.getFormDefaults(),
      ...giftCardTransaction,
    });
    form.reset(
      {
        ...giftCardTransactionRawValue,
        id: { value: giftCardTransactionRawValue.id, disabled: true },
      } as any /* cast to workaround https://github.com/angular/angular/issues/46458 */
    );
  }

  private getFormDefaults(): GiftCardTransactionFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      transactionDate: currentTime,
      isReversed: false,
      reversedAt: currentTime,
    };
  }

  private convertGiftCardTransactionRawValueToGiftCardTransaction(
    rawGiftCardTransaction: GiftCardTransactionFormRawValue | NewGiftCardTransactionFormRawValue
  ): IGiftCardTransaction | NewGiftCardTransaction {
    return {
      ...rawGiftCardTransaction,
      transactionDate: dayjs(rawGiftCardTransaction.transactionDate, DATE_TIME_FORMAT),
      reversedAt: dayjs(rawGiftCardTransaction.reversedAt, DATE_TIME_FORMAT),
    };
  }

  private convertGiftCardTransactionToGiftCardTransactionRawValue(
    giftCardTransaction: IGiftCardTransaction | (Partial<NewGiftCardTransaction> & GiftCardTransactionFormDefaults)
  ): GiftCardTransactionFormRawValue | PartialWithRequiredKeyOf<NewGiftCardTransactionFormRawValue> {
    return {
      ...giftCardTransaction,
      transactionDate: giftCardTransaction.transactionDate ? giftCardTransaction.transactionDate.format(DATE_TIME_FORMAT) : undefined,
      reversedAt: giftCardTransaction.reversedAt ? giftCardTransaction.reversedAt.format(DATE_TIME_FORMAT) : undefined,
    };
  }
}
