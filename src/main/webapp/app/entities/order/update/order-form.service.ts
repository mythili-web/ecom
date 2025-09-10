import { Injectable } from '@angular/core';
import { FormGroup, FormControl, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';
import { DATE_TIME_FORMAT } from 'app/config/input.constants';
import { IOrder, NewOrder } from '../order.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IOrder for edit and NewOrderFormGroupInput for create.
 */
type OrderFormGroupInput = IOrder | PartialWithRequiredKeyOf<NewOrder>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends IOrder | NewOrder> = Omit<T, 'orderDate'> & {
  orderDate?: string | null;
};

type OrderFormRawValue = FormValueOf<IOrder>;

type NewOrderFormRawValue = FormValueOf<NewOrder>;

type OrderFormDefaults = Pick<NewOrder, 'id' | 'orderDate' | 'isGift'>;

type OrderFormGroupContent = {
  id: FormControl<OrderFormRawValue['id'] | NewOrder['id']>;
  orderNumber: FormControl<OrderFormRawValue['orderNumber']>;
  orderDate: FormControl<OrderFormRawValue['orderDate']>;
  status: FormControl<OrderFormRawValue['status']>;
  totalAmount: FormControl<OrderFormRawValue['totalAmount']>;
  discountAmount: FormControl<OrderFormRawValue['discountAmount']>;
  taxAmount: FormControl<OrderFormRawValue['taxAmount']>;
  shippingAmount: FormControl<OrderFormRawValue['shippingAmount']>;
  finalAmount: FormControl<OrderFormRawValue['finalAmount']>;
  currency: FormControl<OrderFormRawValue['currency']>;
  paymentStatus: FormControl<OrderFormRawValue['paymentStatus']>;
  shippingMethod: FormControl<OrderFormRawValue['shippingMethod']>;
  trackingNumber: FormControl<OrderFormRawValue['trackingNumber']>;
  estimatedDelivery: FormControl<OrderFormRawValue['estimatedDelivery']>;
  actualDelivery: FormControl<OrderFormRawValue['actualDelivery']>;
  notes: FormControl<OrderFormRawValue['notes']>;
  customerType: FormControl<OrderFormRawValue['customerType']>;
  isGift: FormControl<OrderFormRawValue['isGift']>;
  giftMessage: FormControl<OrderFormRawValue['giftMessage']>;
  couponCode: FormControl<OrderFormRawValue['couponCode']>;
  source: FormControl<OrderFormRawValue['source']>;
  deviceType: FormControl<OrderFormRawValue['deviceType']>;
  ipAddress: FormControl<OrderFormRawValue['ipAddress']>;
  customer: FormControl<OrderFormRawValue['customer']>;
};

export type OrderFormGroup = FormGroup<OrderFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class OrderFormService {
  createOrderFormGroup(order: OrderFormGroupInput = { id: null }): OrderFormGroup {
    const orderRawValue = this.convertOrderToOrderRawValue({
      ...this.getFormDefaults(),
      ...order,
    });
    return new FormGroup<OrderFormGroupContent>({
      id: new FormControl(
        { value: orderRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        }
      ),
      orderNumber: new FormControl(orderRawValue.orderNumber, {
        validators: [Validators.required, Validators.maxLength(50)],
      }),
      orderDate: new FormControl(orderRawValue.orderDate, {
        validators: [Validators.required],
      }),
      status: new FormControl(orderRawValue.status, {
        validators: [Validators.required],
      }),
      totalAmount: new FormControl(orderRawValue.totalAmount, {
        validators: [Validators.required, Validators.min(0)],
      }),
      discountAmount: new FormControl(orderRawValue.discountAmount, {
        validators: [Validators.min(0)],
      }),
      taxAmount: new FormControl(orderRawValue.taxAmount, {
        validators: [Validators.min(0)],
      }),
      shippingAmount: new FormControl(orderRawValue.shippingAmount, {
        validators: [Validators.min(0)],
      }),
      finalAmount: new FormControl(orderRawValue.finalAmount, {
        validators: [Validators.required, Validators.min(0)],
      }),
      currency: new FormControl(orderRawValue.currency, {
        validators: [Validators.required, Validators.maxLength(3)],
      }),
      paymentStatus: new FormControl(orderRawValue.paymentStatus, {
        validators: [Validators.required],
      }),
      shippingMethod: new FormControl(orderRawValue.shippingMethod, {
        validators: [Validators.maxLength(100)],
      }),
      trackingNumber: new FormControl(orderRawValue.trackingNumber, {
        validators: [Validators.maxLength(100)],
      }),
      estimatedDelivery: new FormControl(orderRawValue.estimatedDelivery),
      actualDelivery: new FormControl(orderRawValue.actualDelivery),
      notes: new FormControl(orderRawValue.notes),
      customerType: new FormControl(orderRawValue.customerType, {
        validators: [Validators.required],
      }),
      isGift: new FormControl(orderRawValue.isGift),
      giftMessage: new FormControl(orderRawValue.giftMessage, {
        validators: [Validators.maxLength(500)],
      }),
      couponCode: new FormControl(orderRawValue.couponCode, {
        validators: [Validators.maxLength(50)],
      }),
      source: new FormControl(orderRawValue.source),
      deviceType: new FormControl(orderRawValue.deviceType),
      ipAddress: new FormControl(orderRawValue.ipAddress, {
        validators: [Validators.maxLength(45)],
      }),
      customer: new FormControl(orderRawValue.customer),
    });
  }

  getOrder(form: OrderFormGroup): IOrder | NewOrder {
    return this.convertOrderRawValueToOrder(form.getRawValue() as OrderFormRawValue | NewOrderFormRawValue);
  }

  resetForm(form: OrderFormGroup, order: OrderFormGroupInput): void {
    const orderRawValue = this.convertOrderToOrderRawValue({ ...this.getFormDefaults(), ...order });
    form.reset(
      {
        ...orderRawValue,
        id: { value: orderRawValue.id, disabled: true },
      } as any /* cast to workaround https://github.com/angular/angular/issues/46458 */
    );
  }

  private getFormDefaults(): OrderFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      orderDate: currentTime,
      isGift: false,
    };
  }

  private convertOrderRawValueToOrder(rawOrder: OrderFormRawValue | NewOrderFormRawValue): IOrder | NewOrder {
    return {
      ...rawOrder,
      orderDate: dayjs(rawOrder.orderDate, DATE_TIME_FORMAT),
    };
  }

  private convertOrderToOrderRawValue(
    order: IOrder | (Partial<NewOrder> & OrderFormDefaults)
  ): OrderFormRawValue | PartialWithRequiredKeyOf<NewOrderFormRawValue> {
    return {
      ...order,
      orderDate: order.orderDate ? order.orderDate.format(DATE_TIME_FORMAT) : undefined,
    };
  }
}
