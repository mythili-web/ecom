import { Injectable } from '@angular/core';
import { FormGroup, FormControl, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';
import { DATE_TIME_FORMAT } from 'app/config/input.constants';
import { IPayment, NewPayment } from '../payment.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IPayment for edit and NewPaymentFormGroupInput for create.
 */
type PaymentFormGroupInput = IPayment | PartialWithRequiredKeyOf<NewPayment>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends IPayment | NewPayment> = Omit<T, 'paymentDate' | 'refundDate' | 'createdDate' | 'modifiedDate'> & {
  paymentDate?: string | null;
  refundDate?: string | null;
  createdDate?: string | null;
  modifiedDate?: string | null;
};

type PaymentFormRawValue = FormValueOf<IPayment>;

type NewPaymentFormRawValue = FormValueOf<NewPayment>;

type PaymentFormDefaults = Pick<NewPayment, 'id' | 'paymentDate' | 'refundDate' | 'createdDate' | 'modifiedDate'>;

type PaymentFormGroupContent = {
  id: FormControl<PaymentFormRawValue['id'] | NewPayment['id']>;
  gatewayTransactionId: FormControl<PaymentFormRawValue['gatewayTransactionId']>;
  amount: FormControl<PaymentFormRawValue['amount']>;
  currency: FormControl<PaymentFormRawValue['currency']>;
  status: FormControl<PaymentFormRawValue['status']>;
  paymentDate: FormControl<PaymentFormRawValue['paymentDate']>;
  gatewayResponse: FormControl<PaymentFormRawValue['gatewayResponse']>;
  failureReason: FormControl<PaymentFormRawValue['failureReason']>;
  refundAmount: FormControl<PaymentFormRawValue['refundAmount']>;
  refundDate: FormControl<PaymentFormRawValue['refundDate']>;
  processingFee: FormControl<PaymentFormRawValue['processingFee']>;
  netAmount: FormControl<PaymentFormRawValue['netAmount']>;
  regionCode: FormControl<PaymentFormRawValue['regionCode']>;
  customerIpAddress: FormControl<PaymentFormRawValue['customerIpAddress']>;
  deviceType: FormControl<PaymentFormRawValue['deviceType']>;
  paymentMetadata: FormControl<PaymentFormRawValue['paymentMetadata']>;
  riskScore: FormControl<PaymentFormRawValue['riskScore']>;
  fraudFlags: FormControl<PaymentFormRawValue['fraudFlags']>;
  verificationLevel: FormControl<PaymentFormRawValue['verificationLevel']>;
  createdDate: FormControl<PaymentFormRawValue['createdDate']>;
  modifiedDate: FormControl<PaymentFormRawValue['modifiedDate']>;
  createdBy: FormControl<PaymentFormRawValue['createdBy']>;
  modifiedBy: FormControl<PaymentFormRawValue['modifiedBy']>;
  order: FormControl<PaymentFormRawValue['order']>;
  gateway: FormControl<PaymentFormRawValue['gateway']>;
  paymentMethodType: FormControl<PaymentFormRawValue['paymentMethodType']>;
};

export type PaymentFormGroup = FormGroup<PaymentFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class PaymentFormService {
  createPaymentFormGroup(payment: PaymentFormGroupInput = { id: null }): PaymentFormGroup {
    const paymentRawValue = this.convertPaymentToPaymentRawValue({
      ...this.getFormDefaults(),
      ...payment,
    });
    return new FormGroup<PaymentFormGroupContent>({
      id: new FormControl(
        { value: paymentRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        }
      ),
      gatewayTransactionId: new FormControl(paymentRawValue.gatewayTransactionId, {
        validators: [Validators.required, Validators.maxLength(200)],
      }),
      amount: new FormControl(paymentRawValue.amount, {
        validators: [Validators.required, Validators.min(0)],
      }),
      currency: new FormControl(paymentRawValue.currency, {
        validators: [Validators.required, Validators.maxLength(3)],
      }),
      status: new FormControl(paymentRawValue.status, {
        validators: [Validators.required],
      }),
      paymentDate: new FormControl(paymentRawValue.paymentDate, {
        validators: [Validators.required],
      }),
      gatewayResponse: new FormControl(paymentRawValue.gatewayResponse),
      failureReason: new FormControl(paymentRawValue.failureReason, {
        validators: [Validators.maxLength(500)],
      }),
      refundAmount: new FormControl(paymentRawValue.refundAmount, {
        validators: [Validators.min(0)],
      }),
      refundDate: new FormControl(paymentRawValue.refundDate),
      processingFee: new FormControl(paymentRawValue.processingFee, {
        validators: [Validators.min(0)],
      }),
      netAmount: new FormControl(paymentRawValue.netAmount, {
        validators: [Validators.min(0)],
      }),
      regionCode: new FormControl(paymentRawValue.regionCode, {
        validators: [Validators.maxLength(10)],
      }),
      customerIpAddress: new FormControl(paymentRawValue.customerIpAddress, {
        validators: [Validators.maxLength(45)],
      }),
      deviceType: new FormControl(paymentRawValue.deviceType, {
        validators: [Validators.maxLength(50)],
      }),
      paymentMetadata: new FormControl(paymentRawValue.paymentMetadata),
      riskScore: new FormControl(paymentRawValue.riskScore, {
        validators: [Validators.min(0), Validators.max(100)],
      }),
      fraudFlags: new FormControl(paymentRawValue.fraudFlags),
      verificationLevel: new FormControl(paymentRawValue.verificationLevel, {
        validators: [Validators.maxLength(50)],
      }),
      createdDate: new FormControl(paymentRawValue.createdDate, {
        validators: [Validators.required],
      }),
      modifiedDate: new FormControl(paymentRawValue.modifiedDate),
      createdBy: new FormControl(paymentRawValue.createdBy, {
        validators: [Validators.required],
      }),
      modifiedBy: new FormControl(paymentRawValue.modifiedBy),
      order: new FormControl(paymentRawValue.order),
      gateway: new FormControl(paymentRawValue.gateway),
      paymentMethodType: new FormControl(paymentRawValue.paymentMethodType),
    });
  }

  getPayment(form: PaymentFormGroup): IPayment | NewPayment {
    return this.convertPaymentRawValueToPayment(form.getRawValue() as PaymentFormRawValue | NewPaymentFormRawValue);
  }

  resetForm(form: PaymentFormGroup, payment: PaymentFormGroupInput): void {
    const paymentRawValue = this.convertPaymentToPaymentRawValue({ ...this.getFormDefaults(), ...payment });
    form.reset(
      {
        ...paymentRawValue,
        id: { value: paymentRawValue.id, disabled: true },
      } as any /* cast to workaround https://github.com/angular/angular/issues/46458 */
    );
  }

  private getFormDefaults(): PaymentFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      paymentDate: currentTime,
      refundDate: currentTime,
      createdDate: currentTime,
      modifiedDate: currentTime,
    };
  }

  private convertPaymentRawValueToPayment(rawPayment: PaymentFormRawValue | NewPaymentFormRawValue): IPayment | NewPayment {
    return {
      ...rawPayment,
      paymentDate: dayjs(rawPayment.paymentDate, DATE_TIME_FORMAT),
      refundDate: dayjs(rawPayment.refundDate, DATE_TIME_FORMAT),
      createdDate: dayjs(rawPayment.createdDate, DATE_TIME_FORMAT),
      modifiedDate: dayjs(rawPayment.modifiedDate, DATE_TIME_FORMAT),
    };
  }

  private convertPaymentToPaymentRawValue(
    payment: IPayment | (Partial<NewPayment> & PaymentFormDefaults)
  ): PaymentFormRawValue | PartialWithRequiredKeyOf<NewPaymentFormRawValue> {
    return {
      ...payment,
      paymentDate: payment.paymentDate ? payment.paymentDate.format(DATE_TIME_FORMAT) : undefined,
      refundDate: payment.refundDate ? payment.refundDate.format(DATE_TIME_FORMAT) : undefined,
      createdDate: payment.createdDate ? payment.createdDate.format(DATE_TIME_FORMAT) : undefined,
      modifiedDate: payment.modifiedDate ? payment.modifiedDate.format(DATE_TIME_FORMAT) : undefined,
    };
  }
}
