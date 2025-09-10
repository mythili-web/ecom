import { Injectable } from '@angular/core';
import { FormGroup, FormControl, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';
import { DATE_TIME_FORMAT } from 'app/config/input.constants';
import { IPaymentCategory, NewPaymentCategory } from '../payment-category.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IPaymentCategory for edit and NewPaymentCategoryFormGroupInput for create.
 */
type PaymentCategoryFormGroupInput = IPaymentCategory | PartialWithRequiredKeyOf<NewPaymentCategory>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends IPaymentCategory | NewPaymentCategory> = Omit<T, 'createdAt' | 'updatedAt'> & {
  createdAt?: string | null;
  updatedAt?: string | null;
};

type PaymentCategoryFormRawValue = FormValueOf<IPaymentCategory>;

type NewPaymentCategoryFormRawValue = FormValueOf<NewPaymentCategory>;

type PaymentCategoryFormDefaults = Pick<NewPaymentCategory, 'id' | 'isActive' | 'isPopular' | 'regionSpecific' | 'createdAt' | 'updatedAt'>;

type PaymentCategoryFormGroupContent = {
  id: FormControl<PaymentCategoryFormRawValue['id'] | NewPaymentCategory['id']>;
  code: FormControl<PaymentCategoryFormRawValue['code']>;
  name: FormControl<PaymentCategoryFormRawValue['name']>;
  displayName: FormControl<PaymentCategoryFormRawValue['displayName']>;
  description: FormControl<PaymentCategoryFormRawValue['description']>;
  icon: FormControl<PaymentCategoryFormRawValue['icon']>;
  color: FormControl<PaymentCategoryFormRawValue['color']>;
  isActive: FormControl<PaymentCategoryFormRawValue['isActive']>;
  sortOrder: FormControl<PaymentCategoryFormRawValue['sortOrder']>;
  isPopular: FormControl<PaymentCategoryFormRawValue['isPopular']>;
  regionSpecific: FormControl<PaymentCategoryFormRawValue['regionSpecific']>;
  supportedRegions: FormControl<PaymentCategoryFormRawValue['supportedRegions']>;
  createdAt: FormControl<PaymentCategoryFormRawValue['createdAt']>;
  updatedAt: FormControl<PaymentCategoryFormRawValue['updatedAt']>;
  createdBy: FormControl<PaymentCategoryFormRawValue['createdBy']>;
  modifiedBy: FormControl<PaymentCategoryFormRawValue['modifiedBy']>;
  parent: FormControl<PaymentCategoryFormRawValue['parent']>;
};

export type PaymentCategoryFormGroup = FormGroup<PaymentCategoryFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class PaymentCategoryFormService {
  createPaymentCategoryFormGroup(paymentCategory: PaymentCategoryFormGroupInput = { id: null }): PaymentCategoryFormGroup {
    const paymentCategoryRawValue = this.convertPaymentCategoryToPaymentCategoryRawValue({
      ...this.getFormDefaults(),
      ...paymentCategory,
    });
    return new FormGroup<PaymentCategoryFormGroupContent>({
      id: new FormControl(
        { value: paymentCategoryRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        }
      ),
      code: new FormControl(paymentCategoryRawValue.code, {
        validators: [Validators.required, Validators.maxLength(50)],
      }),
      name: new FormControl(paymentCategoryRawValue.name, {
        validators: [Validators.required, Validators.maxLength(100)],
      }),
      displayName: new FormControl(paymentCategoryRawValue.displayName, {
        validators: [Validators.required, Validators.maxLength(100)],
      }),
      description: new FormControl(paymentCategoryRawValue.description, {
        validators: [Validators.maxLength(500)],
      }),
      icon: new FormControl(paymentCategoryRawValue.icon),
      color: new FormControl(paymentCategoryRawValue.color, {
        validators: [Validators.maxLength(20)],
      }),
      isActive: new FormControl(paymentCategoryRawValue.isActive, {
        validators: [Validators.required],
      }),
      sortOrder: new FormControl(paymentCategoryRawValue.sortOrder),
      isPopular: new FormControl(paymentCategoryRawValue.isPopular),
      regionSpecific: new FormControl(paymentCategoryRawValue.regionSpecific),
      supportedRegions: new FormControl(paymentCategoryRawValue.supportedRegions),
      createdAt: new FormControl(paymentCategoryRawValue.createdAt),
      updatedAt: new FormControl(paymentCategoryRawValue.updatedAt),
      createdBy: new FormControl(paymentCategoryRawValue.createdBy, {
        validators: [Validators.required],
      }),
      modifiedBy: new FormControl(paymentCategoryRawValue.modifiedBy),
      parent: new FormControl(paymentCategoryRawValue.parent),
    });
  }

  getPaymentCategory(form: PaymentCategoryFormGroup): IPaymentCategory | NewPaymentCategory {
    return this.convertPaymentCategoryRawValueToPaymentCategory(
      form.getRawValue() as PaymentCategoryFormRawValue | NewPaymentCategoryFormRawValue
    );
  }

  resetForm(form: PaymentCategoryFormGroup, paymentCategory: PaymentCategoryFormGroupInput): void {
    const paymentCategoryRawValue = this.convertPaymentCategoryToPaymentCategoryRawValue({ ...this.getFormDefaults(), ...paymentCategory });
    form.reset(
      {
        ...paymentCategoryRawValue,
        id: { value: paymentCategoryRawValue.id, disabled: true },
      } as any /* cast to workaround https://github.com/angular/angular/issues/46458 */
    );
  }

  private getFormDefaults(): PaymentCategoryFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      isActive: false,
      isPopular: false,
      regionSpecific: false,
      createdAt: currentTime,
      updatedAt: currentTime,
    };
  }

  private convertPaymentCategoryRawValueToPaymentCategory(
    rawPaymentCategory: PaymentCategoryFormRawValue | NewPaymentCategoryFormRawValue
  ): IPaymentCategory | NewPaymentCategory {
    return {
      ...rawPaymentCategory,
      createdAt: dayjs(rawPaymentCategory.createdAt, DATE_TIME_FORMAT),
      updatedAt: dayjs(rawPaymentCategory.updatedAt, DATE_TIME_FORMAT),
    };
  }

  private convertPaymentCategoryToPaymentCategoryRawValue(
    paymentCategory: IPaymentCategory | (Partial<NewPaymentCategory> & PaymentCategoryFormDefaults)
  ): PaymentCategoryFormRawValue | PartialWithRequiredKeyOf<NewPaymentCategoryFormRawValue> {
    return {
      ...paymentCategory,
      createdAt: paymentCategory.createdAt ? paymentCategory.createdAt.format(DATE_TIME_FORMAT) : undefined,
      updatedAt: paymentCategory.updatedAt ? paymentCategory.updatedAt.format(DATE_TIME_FORMAT) : undefined,
    };
  }
}
