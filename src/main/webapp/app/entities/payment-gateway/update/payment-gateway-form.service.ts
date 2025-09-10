import { Injectable } from '@angular/core';
import { FormGroup, FormControl, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';
import { DATE_TIME_FORMAT } from 'app/config/input.constants';
import { IPaymentGateway, NewPaymentGateway } from '../payment-gateway.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IPaymentGateway for edit and NewPaymentGatewayFormGroupInput for create.
 */
type PaymentGatewayFormGroupInput = IPaymentGateway | PartialWithRequiredKeyOf<NewPaymentGateway>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends IPaymentGateway | NewPaymentGateway> = Omit<T, 'createdDate' | 'modifiedDate'> & {
  createdDate?: string | null;
  modifiedDate?: string | null;
};

type PaymentGatewayFormRawValue = FormValueOf<IPaymentGateway>;

type NewPaymentGatewayFormRawValue = FormValueOf<NewPaymentGateway>;

type PaymentGatewayFormDefaults = Pick<NewPaymentGateway, 'id' | 'isActive' | 'testMode' | 'requiresSsl' | 'createdDate' | 'modifiedDate'>;

type PaymentGatewayFormGroupContent = {
  id: FormControl<PaymentGatewayFormRawValue['id'] | NewPaymentGateway['id']>;
  name: FormControl<PaymentGatewayFormRawValue['name']>;
  code: FormControl<PaymentGatewayFormRawValue['code']>;
  description: FormControl<PaymentGatewayFormRawValue['description']>;
  isActive: FormControl<PaymentGatewayFormRawValue['isActive']>;
  supportedCurrencies: FormControl<PaymentGatewayFormRawValue['supportedCurrencies']>;
  supportedCountries: FormControl<PaymentGatewayFormRawValue['supportedCountries']>;
  logoUrl: FormControl<PaymentGatewayFormRawValue['logoUrl']>;
  websiteUrl: FormControl<PaymentGatewayFormRawValue['websiteUrl']>;
  apiVersion: FormControl<PaymentGatewayFormRawValue['apiVersion']>;
  testMode: FormControl<PaymentGatewayFormRawValue['testMode']>;
  configuration: FormControl<PaymentGatewayFormRawValue['configuration']>;
  processingTime: FormControl<PaymentGatewayFormRawValue['processingTime']>;
  sortOrder: FormControl<PaymentGatewayFormRawValue['sortOrder']>;
  globalFees: FormControl<PaymentGatewayFormRawValue['globalFees']>;
  requiresSsl: FormControl<PaymentGatewayFormRawValue['requiresSsl']>;
  webhookUrl: FormControl<PaymentGatewayFormRawValue['webhookUrl']>;
  supportEmail: FormControl<PaymentGatewayFormRawValue['supportEmail']>;
  supportPhone: FormControl<PaymentGatewayFormRawValue['supportPhone']>;
  createdDate: FormControl<PaymentGatewayFormRawValue['createdDate']>;
  modifiedDate: FormControl<PaymentGatewayFormRawValue['modifiedDate']>;
  createdBy: FormControl<PaymentGatewayFormRawValue['createdBy']>;
  modifiedBy: FormControl<PaymentGatewayFormRawValue['modifiedBy']>;
  country: FormControl<PaymentGatewayFormRawValue['country']>;
};

export type PaymentGatewayFormGroup = FormGroup<PaymentGatewayFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class PaymentGatewayFormService {
  createPaymentGatewayFormGroup(paymentGateway: PaymentGatewayFormGroupInput = { id: null }): PaymentGatewayFormGroup {
    const paymentGatewayRawValue = this.convertPaymentGatewayToPaymentGatewayRawValue({
      ...this.getFormDefaults(),
      ...paymentGateway,
    });
    return new FormGroup<PaymentGatewayFormGroupContent>({
      id: new FormControl(
        { value: paymentGatewayRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        }
      ),
      name: new FormControl(paymentGatewayRawValue.name, {
        validators: [Validators.required, Validators.maxLength(100)],
      }),
      code: new FormControl(paymentGatewayRawValue.code, {
        validators: [Validators.required, Validators.maxLength(50)],
      }),
      description: new FormControl(paymentGatewayRawValue.description, {
        validators: [Validators.maxLength(500)],
      }),
      isActive: new FormControl(paymentGatewayRawValue.isActive, {
        validators: [Validators.required],
      }),
      supportedCurrencies: new FormControl(paymentGatewayRawValue.supportedCurrencies),
      supportedCountries: new FormControl(paymentGatewayRawValue.supportedCountries),
      logoUrl: new FormControl(paymentGatewayRawValue.logoUrl),
      websiteUrl: new FormControl(paymentGatewayRawValue.websiteUrl),
      apiVersion: new FormControl(paymentGatewayRawValue.apiVersion, {
        validators: [Validators.maxLength(20)],
      }),
      testMode: new FormControl(paymentGatewayRawValue.testMode),
      configuration: new FormControl(paymentGatewayRawValue.configuration),
      processingTime: new FormControl(paymentGatewayRawValue.processingTime, {
        validators: [Validators.maxLength(100)],
      }),
      sortOrder: new FormControl(paymentGatewayRawValue.sortOrder),
      globalFees: new FormControl(paymentGatewayRawValue.globalFees),
      requiresSsl: new FormControl(paymentGatewayRawValue.requiresSsl),
      webhookUrl: new FormControl(paymentGatewayRawValue.webhookUrl),
      supportEmail: new FormControl(paymentGatewayRawValue.supportEmail, {
        validators: [Validators.maxLength(255)],
      }),
      supportPhone: new FormControl(paymentGatewayRawValue.supportPhone, {
        validators: [Validators.maxLength(50)],
      }),
      createdDate: new FormControl(paymentGatewayRawValue.createdDate, {
        validators: [Validators.required],
      }),
      modifiedDate: new FormControl(paymentGatewayRawValue.modifiedDate),
      createdBy: new FormControl(paymentGatewayRawValue.createdBy, {
        validators: [Validators.required],
      }),
      modifiedBy: new FormControl(paymentGatewayRawValue.modifiedBy),
      country: new FormControl(paymentGatewayRawValue.country),
    });
  }

  getPaymentGateway(form: PaymentGatewayFormGroup): IPaymentGateway | NewPaymentGateway {
    return this.convertPaymentGatewayRawValueToPaymentGateway(
      form.getRawValue() as PaymentGatewayFormRawValue | NewPaymentGatewayFormRawValue
    );
  }

  resetForm(form: PaymentGatewayFormGroup, paymentGateway: PaymentGatewayFormGroupInput): void {
    const paymentGatewayRawValue = this.convertPaymentGatewayToPaymentGatewayRawValue({ ...this.getFormDefaults(), ...paymentGateway });
    form.reset(
      {
        ...paymentGatewayRawValue,
        id: { value: paymentGatewayRawValue.id, disabled: true },
      } as any /* cast to workaround https://github.com/angular/angular/issues/46458 */
    );
  }

  private getFormDefaults(): PaymentGatewayFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      isActive: false,
      testMode: false,
      requiresSsl: false,
      createdDate: currentTime,
      modifiedDate: currentTime,
    };
  }

  private convertPaymentGatewayRawValueToPaymentGateway(
    rawPaymentGateway: PaymentGatewayFormRawValue | NewPaymentGatewayFormRawValue
  ): IPaymentGateway | NewPaymentGateway {
    return {
      ...rawPaymentGateway,
      createdDate: dayjs(rawPaymentGateway.createdDate, DATE_TIME_FORMAT),
      modifiedDate: dayjs(rawPaymentGateway.modifiedDate, DATE_TIME_FORMAT),
    };
  }

  private convertPaymentGatewayToPaymentGatewayRawValue(
    paymentGateway: IPaymentGateway | (Partial<NewPaymentGateway> & PaymentGatewayFormDefaults)
  ): PaymentGatewayFormRawValue | PartialWithRequiredKeyOf<NewPaymentGatewayFormRawValue> {
    return {
      ...paymentGateway,
      createdDate: paymentGateway.createdDate ? paymentGateway.createdDate.format(DATE_TIME_FORMAT) : undefined,
      modifiedDate: paymentGateway.modifiedDate ? paymentGateway.modifiedDate.format(DATE_TIME_FORMAT) : undefined,
    };
  }
}
