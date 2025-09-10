import { Injectable } from '@angular/core';
import { FormGroup, FormControl, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';
import { DATE_TIME_FORMAT } from 'app/config/input.constants';
import { IPaymentMethodType, NewPaymentMethodType } from '../payment-method-type.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IPaymentMethodType for edit and NewPaymentMethodTypeFormGroupInput for create.
 */
type PaymentMethodTypeFormGroupInput = IPaymentMethodType | PartialWithRequiredKeyOf<NewPaymentMethodType>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends IPaymentMethodType | NewPaymentMethodType> = Omit<T, 'createdAt' | 'updatedAt'> & {
  createdAt?: string | null;
  updatedAt?: string | null;
};

type PaymentMethodTypeFormRawValue = FormValueOf<IPaymentMethodType>;

type NewPaymentMethodTypeFormRawValue = FormValueOf<NewPaymentMethodType>;

type PaymentMethodTypeFormDefaults = Pick<
  NewPaymentMethodType,
  'id' | 'isDigital' | 'requiresKyc' | 'isInstant' | 'isActive' | 'createdAt' | 'updatedAt'
>;

type PaymentMethodTypeFormGroupContent = {
  id: FormControl<PaymentMethodTypeFormRawValue['id'] | NewPaymentMethodType['id']>;
  code: FormControl<PaymentMethodTypeFormRawValue['code']>;
  name: FormControl<PaymentMethodTypeFormRawValue['name']>;
  displayName: FormControl<PaymentMethodTypeFormRawValue['displayName']>;
  description: FormControl<PaymentMethodTypeFormRawValue['description']>;
  isDigital: FormControl<PaymentMethodTypeFormRawValue['isDigital']>;
  requiresKyc: FormControl<PaymentMethodTypeFormRawValue['requiresKyc']>;
  isInstant: FormControl<PaymentMethodTypeFormRawValue['isInstant']>;
  logoUrl: FormControl<PaymentMethodTypeFormRawValue['logoUrl']>;
  iconUrl: FormControl<PaymentMethodTypeFormRawValue['iconUrl']>;
  isActive: FormControl<PaymentMethodTypeFormRawValue['isActive']>;
  supportedCurrencies: FormControl<PaymentMethodTypeFormRawValue['supportedCurrencies']>;
  minimumAmount: FormControl<PaymentMethodTypeFormRawValue['minimumAmount']>;
  maximumAmount: FormControl<PaymentMethodTypeFormRawValue['maximumAmount']>;
  processingTime: FormControl<PaymentMethodTypeFormRawValue['processingTime']>;
  fees: FormControl<PaymentMethodTypeFormRawValue['fees']>;
  popularity: FormControl<PaymentMethodTypeFormRawValue['popularity']>;
  ageRestriction: FormControl<PaymentMethodTypeFormRawValue['ageRestriction']>;
  sortOrder: FormControl<PaymentMethodTypeFormRawValue['sortOrder']>;
  createdAt: FormControl<PaymentMethodTypeFormRawValue['createdAt']>;
  updatedAt: FormControl<PaymentMethodTypeFormRawValue['updatedAt']>;
  createdBy: FormControl<PaymentMethodTypeFormRawValue['createdBy']>;
  modifiedBy: FormControl<PaymentMethodTypeFormRawValue['modifiedBy']>;
  category: FormControl<PaymentMethodTypeFormRawValue['category']>;
  securityLevel: FormControl<PaymentMethodTypeFormRawValue['securityLevel']>;
};

export type PaymentMethodTypeFormGroup = FormGroup<PaymentMethodTypeFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class PaymentMethodTypeFormService {
  createPaymentMethodTypeFormGroup(paymentMethodType: PaymentMethodTypeFormGroupInput = { id: null }): PaymentMethodTypeFormGroup {
    const paymentMethodTypeRawValue = this.convertPaymentMethodTypeToPaymentMethodTypeRawValue({
      ...this.getFormDefaults(),
      ...paymentMethodType,
    });
    return new FormGroup<PaymentMethodTypeFormGroupContent>({
      id: new FormControl(
        { value: paymentMethodTypeRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        }
      ),
      code: new FormControl(paymentMethodTypeRawValue.code, {
        validators: [Validators.required, Validators.maxLength(50)],
      }),
      name: new FormControl(paymentMethodTypeRawValue.name, {
        validators: [Validators.required, Validators.maxLength(100)],
      }),
      displayName: new FormControl(paymentMethodTypeRawValue.displayName, {
        validators: [Validators.required, Validators.maxLength(100)],
      }),
      description: new FormControl(paymentMethodTypeRawValue.description, {
        validators: [Validators.maxLength(500)],
      }),
      isDigital: new FormControl(paymentMethodTypeRawValue.isDigital, {
        validators: [Validators.required],
      }),
      requiresKyc: new FormControl(paymentMethodTypeRawValue.requiresKyc),
      isInstant: new FormControl(paymentMethodTypeRawValue.isInstant),
      logoUrl: new FormControl(paymentMethodTypeRawValue.logoUrl),
      iconUrl: new FormControl(paymentMethodTypeRawValue.iconUrl),
      isActive: new FormControl(paymentMethodTypeRawValue.isActive, {
        validators: [Validators.required],
      }),
      supportedCurrencies: new FormControl(paymentMethodTypeRawValue.supportedCurrencies),
      minimumAmount: new FormControl(paymentMethodTypeRawValue.minimumAmount, {
        validators: [Validators.min(0)],
      }),
      maximumAmount: new FormControl(paymentMethodTypeRawValue.maximumAmount, {
        validators: [Validators.min(0)],
      }),
      processingTime: new FormControl(paymentMethodTypeRawValue.processingTime, {
        validators: [Validators.maxLength(100)],
      }),
      fees: new FormControl(paymentMethodTypeRawValue.fees),
      popularity: new FormControl(paymentMethodTypeRawValue.popularity, {
        validators: [Validators.min(0), Validators.max(100)],
      }),
      ageRestriction: new FormControl(paymentMethodTypeRawValue.ageRestriction),
      sortOrder: new FormControl(paymentMethodTypeRawValue.sortOrder),
      createdAt: new FormControl(paymentMethodTypeRawValue.createdAt),
      updatedAt: new FormControl(paymentMethodTypeRawValue.updatedAt),
      createdBy: new FormControl(paymentMethodTypeRawValue.createdBy, {
        validators: [Validators.required],
      }),
      modifiedBy: new FormControl(paymentMethodTypeRawValue.modifiedBy),
      category: new FormControl(paymentMethodTypeRawValue.category),
      securityLevel: new FormControl(paymentMethodTypeRawValue.securityLevel),
    });
  }

  getPaymentMethodType(form: PaymentMethodTypeFormGroup): IPaymentMethodType | NewPaymentMethodType {
    return this.convertPaymentMethodTypeRawValueToPaymentMethodType(
      form.getRawValue() as PaymentMethodTypeFormRawValue | NewPaymentMethodTypeFormRawValue
    );
  }

  resetForm(form: PaymentMethodTypeFormGroup, paymentMethodType: PaymentMethodTypeFormGroupInput): void {
    const paymentMethodTypeRawValue = this.convertPaymentMethodTypeToPaymentMethodTypeRawValue({
      ...this.getFormDefaults(),
      ...paymentMethodType,
    });
    form.reset(
      {
        ...paymentMethodTypeRawValue,
        id: { value: paymentMethodTypeRawValue.id, disabled: true },
      } as any /* cast to workaround https://github.com/angular/angular/issues/46458 */
    );
  }

  private getFormDefaults(): PaymentMethodTypeFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      isDigital: false,
      requiresKyc: false,
      isInstant: false,
      isActive: false,
      createdAt: currentTime,
      updatedAt: currentTime,
    };
  }

  private convertPaymentMethodTypeRawValueToPaymentMethodType(
    rawPaymentMethodType: PaymentMethodTypeFormRawValue | NewPaymentMethodTypeFormRawValue
  ): IPaymentMethodType | NewPaymentMethodType {
    return {
      ...rawPaymentMethodType,
      createdAt: dayjs(rawPaymentMethodType.createdAt, DATE_TIME_FORMAT),
      updatedAt: dayjs(rawPaymentMethodType.updatedAt, DATE_TIME_FORMAT),
    };
  }

  private convertPaymentMethodTypeToPaymentMethodTypeRawValue(
    paymentMethodType: IPaymentMethodType | (Partial<NewPaymentMethodType> & PaymentMethodTypeFormDefaults)
  ): PaymentMethodTypeFormRawValue | PartialWithRequiredKeyOf<NewPaymentMethodTypeFormRawValue> {
    return {
      ...paymentMethodType,
      createdAt: paymentMethodType.createdAt ? paymentMethodType.createdAt.format(DATE_TIME_FORMAT) : undefined,
      updatedAt: paymentMethodType.updatedAt ? paymentMethodType.updatedAt.format(DATE_TIME_FORMAT) : undefined,
    };
  }
}
