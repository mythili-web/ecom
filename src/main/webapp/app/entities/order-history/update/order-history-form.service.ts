import { Injectable } from '@angular/core';
import { FormGroup, FormControl, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';
import { DATE_TIME_FORMAT } from 'app/config/input.constants';
import { IOrderHistory, NewOrderHistory } from '../order-history.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IOrderHistory for edit and NewOrderHistoryFormGroupInput for create.
 */
type OrderHistoryFormGroupInput = IOrderHistory | PartialWithRequiredKeyOf<NewOrderHistory>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends IOrderHistory | NewOrderHistory> = Omit<T, 'eventDate' | 'reversedAt'> & {
  eventDate?: string | null;
  reversedAt?: string | null;
};

type OrderHistoryFormRawValue = FormValueOf<IOrderHistory>;

type NewOrderHistoryFormRawValue = FormValueOf<NewOrderHistory>;

type OrderHistoryFormDefaults = Pick<
  NewOrderHistory,
  'id' | 'eventDate' | 'isSystemEvent' | 'isPublicVisible' | 'notificationSent' | 'isReversible' | 'reversedAt'
>;

type OrderHistoryFormGroupContent = {
  id: FormControl<OrderHistoryFormRawValue['id'] | NewOrderHistory['id']>;
  eventType: FormControl<OrderHistoryFormRawValue['eventType']>;
  previousStatus: FormControl<OrderHistoryFormRawValue['previousStatus']>;
  newStatus: FormControl<OrderHistoryFormRawValue['newStatus']>;
  eventDate: FormControl<OrderHistoryFormRawValue['eventDate']>;
  eventSource: FormControl<OrderHistoryFormRawValue['eventSource']>;
  description: FormControl<OrderHistoryFormRawValue['description']>;
  notes: FormControl<OrderHistoryFormRawValue['notes']>;
  metadata: FormControl<OrderHistoryFormRawValue['metadata']>;
  ipAddress: FormControl<OrderHistoryFormRawValue['ipAddress']>;
  userAgent: FormControl<OrderHistoryFormRawValue['userAgent']>;
  location: FormControl<OrderHistoryFormRawValue['location']>;
  isSystemEvent: FormControl<OrderHistoryFormRawValue['isSystemEvent']>;
  isPublicVisible: FormControl<OrderHistoryFormRawValue['isPublicVisible']>;
  notificationSent: FormControl<OrderHistoryFormRawValue['notificationSent']>;
  referenceNumber: FormControl<OrderHistoryFormRawValue['referenceNumber']>;
  amount: FormControl<OrderHistoryFormRawValue['amount']>;
  currency: FormControl<OrderHistoryFormRawValue['currency']>;
  attachments: FormControl<OrderHistoryFormRawValue['attachments']>;
  duration: FormControl<OrderHistoryFormRawValue['duration']>;
  errorCode: FormControl<OrderHistoryFormRawValue['errorCode']>;
  errorMessage: FormControl<OrderHistoryFormRawValue['errorMessage']>;
  retryCount: FormControl<OrderHistoryFormRawValue['retryCount']>;
  isReversible: FormControl<OrderHistoryFormRawValue['isReversible']>;
  reversedAt: FormControl<OrderHistoryFormRawValue['reversedAt']>;
  reversalReason: FormControl<OrderHistoryFormRawValue['reversalReason']>;
  eventBy: FormControl<OrderHistoryFormRawValue['eventBy']>;
  reversedBy: FormControl<OrderHistoryFormRawValue['reversedBy']>;
  order: FormControl<OrderHistoryFormRawValue['order']>;
};

export type OrderHistoryFormGroup = FormGroup<OrderHistoryFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class OrderHistoryFormService {
  createOrderHistoryFormGroup(orderHistory: OrderHistoryFormGroupInput = { id: null }): OrderHistoryFormGroup {
    const orderHistoryRawValue = this.convertOrderHistoryToOrderHistoryRawValue({
      ...this.getFormDefaults(),
      ...orderHistory,
    });
    return new FormGroup<OrderHistoryFormGroupContent>({
      id: new FormControl(
        { value: orderHistoryRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        }
      ),
      eventType: new FormControl(orderHistoryRawValue.eventType, {
        validators: [Validators.required],
      }),
      previousStatus: new FormControl(orderHistoryRawValue.previousStatus),
      newStatus: new FormControl(orderHistoryRawValue.newStatus),
      eventDate: new FormControl(orderHistoryRawValue.eventDate, {
        validators: [Validators.required],
      }),
      eventSource: new FormControl(orderHistoryRawValue.eventSource, {
        validators: [Validators.required],
      }),
      description: new FormControl(orderHistoryRawValue.description, {
        validators: [Validators.required, Validators.maxLength(500)],
      }),
      notes: new FormControl(orderHistoryRawValue.notes),
      metadata: new FormControl(orderHistoryRawValue.metadata),
      ipAddress: new FormControl(orderHistoryRawValue.ipAddress, {
        validators: [Validators.maxLength(45)],
      }),
      userAgent: new FormControl(orderHistoryRawValue.userAgent, {
        validators: [Validators.maxLength(500)],
      }),
      location: new FormControl(orderHistoryRawValue.location, {
        validators: [Validators.maxLength(200)],
      }),
      isSystemEvent: new FormControl(orderHistoryRawValue.isSystemEvent, {
        validators: [Validators.required],
      }),
      isPublicVisible: new FormControl(orderHistoryRawValue.isPublicVisible, {
        validators: [Validators.required],
      }),
      notificationSent: new FormControl(orderHistoryRawValue.notificationSent),
      referenceNumber: new FormControl(orderHistoryRawValue.referenceNumber, {
        validators: [Validators.maxLength(100)],
      }),
      amount: new FormControl(orderHistoryRawValue.amount),
      currency: new FormControl(orderHistoryRawValue.currency, {
        validators: [Validators.maxLength(3)],
      }),
      attachments: new FormControl(orderHistoryRawValue.attachments),
      duration: new FormControl(orderHistoryRawValue.duration),
      errorCode: new FormControl(orderHistoryRawValue.errorCode, {
        validators: [Validators.maxLength(50)],
      }),
      errorMessage: new FormControl(orderHistoryRawValue.errorMessage, {
        validators: [Validators.maxLength(500)],
      }),
      retryCount: new FormControl(orderHistoryRawValue.retryCount, {
        validators: [Validators.min(0)],
      }),
      isReversible: new FormControl(orderHistoryRawValue.isReversible),
      reversedAt: new FormControl(orderHistoryRawValue.reversedAt),
      reversalReason: new FormControl(orderHistoryRawValue.reversalReason, {
        validators: [Validators.maxLength(500)],
      }),
      eventBy: new FormControl(orderHistoryRawValue.eventBy),
      reversedBy: new FormControl(orderHistoryRawValue.reversedBy),
      order: new FormControl(orderHistoryRawValue.order),
    });
  }

  getOrderHistory(form: OrderHistoryFormGroup): IOrderHistory | NewOrderHistory {
    return this.convertOrderHistoryRawValueToOrderHistory(form.getRawValue() as OrderHistoryFormRawValue | NewOrderHistoryFormRawValue);
  }

  resetForm(form: OrderHistoryFormGroup, orderHistory: OrderHistoryFormGroupInput): void {
    const orderHistoryRawValue = this.convertOrderHistoryToOrderHistoryRawValue({ ...this.getFormDefaults(), ...orderHistory });
    form.reset(
      {
        ...orderHistoryRawValue,
        id: { value: orderHistoryRawValue.id, disabled: true },
      } as any /* cast to workaround https://github.com/angular/angular/issues/46458 */
    );
  }

  private getFormDefaults(): OrderHistoryFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      eventDate: currentTime,
      isSystemEvent: false,
      isPublicVisible: false,
      notificationSent: false,
      isReversible: false,
      reversedAt: currentTime,
    };
  }

  private convertOrderHistoryRawValueToOrderHistory(
    rawOrderHistory: OrderHistoryFormRawValue | NewOrderHistoryFormRawValue
  ): IOrderHistory | NewOrderHistory {
    return {
      ...rawOrderHistory,
      eventDate: dayjs(rawOrderHistory.eventDate, DATE_TIME_FORMAT),
      reversedAt: dayjs(rawOrderHistory.reversedAt, DATE_TIME_FORMAT),
    };
  }

  private convertOrderHistoryToOrderHistoryRawValue(
    orderHistory: IOrderHistory | (Partial<NewOrderHistory> & OrderHistoryFormDefaults)
  ): OrderHistoryFormRawValue | PartialWithRequiredKeyOf<NewOrderHistoryFormRawValue> {
    return {
      ...orderHistory,
      eventDate: orderHistory.eventDate ? orderHistory.eventDate.format(DATE_TIME_FORMAT) : undefined,
      reversedAt: orderHistory.reversedAt ? orderHistory.reversedAt.format(DATE_TIME_FORMAT) : undefined,
    };
  }
}
