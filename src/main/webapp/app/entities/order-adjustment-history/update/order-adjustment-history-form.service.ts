import { Injectable } from '@angular/core';
import { FormGroup, FormControl, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';
import { DATE_TIME_FORMAT } from 'app/config/input.constants';
import { IOrderAdjustmentHistory, NewOrderAdjustmentHistory } from '../order-adjustment-history.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IOrderAdjustmentHistory for edit and NewOrderAdjustmentHistoryFormGroupInput for create.
 */
type OrderAdjustmentHistoryFormGroupInput = IOrderAdjustmentHistory | PartialWithRequiredKeyOf<NewOrderAdjustmentHistory>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends IOrderAdjustmentHistory | NewOrderAdjustmentHistory> = Omit<
  T,
  'appliedAt' | 'reversedAt' | 'createdDate' | 'modifiedDate'
> & {
  appliedAt?: string | null;
  reversedAt?: string | null;
  createdDate?: string | null;
  modifiedDate?: string | null;
};

type OrderAdjustmentHistoryFormRawValue = FormValueOf<IOrderAdjustmentHistory>;

type NewOrderAdjustmentHistoryFormRawValue = FormValueOf<NewOrderAdjustmentHistory>;

type OrderAdjustmentHistoryFormDefaults = Pick<
  NewOrderAdjustmentHistory,
  'id' | 'appliedAt' | 'isReversed' | 'reversedAt' | 'createdDate' | 'modifiedDate'
>;

type OrderAdjustmentHistoryFormGroupContent = {
  id: FormControl<OrderAdjustmentHistoryFormRawValue['id'] | NewOrderAdjustmentHistory['id']>;
  originalAmount: FormControl<OrderAdjustmentHistoryFormRawValue['originalAmount']>;
  adjustedAmount: FormControl<OrderAdjustmentHistoryFormRawValue['adjustedAmount']>;
  adjustmentValue: FormControl<OrderAdjustmentHistoryFormRawValue['adjustmentValue']>;
  calculationDetails: FormControl<OrderAdjustmentHistoryFormRawValue['calculationDetails']>;
  appliedAt: FormControl<OrderAdjustmentHistoryFormRawValue['appliedAt']>;
  reason: FormControl<OrderAdjustmentHistoryFormRawValue['reason']>;
  isReversed: FormControl<OrderAdjustmentHistoryFormRawValue['isReversed']>;
  reversedAt: FormControl<OrderAdjustmentHistoryFormRawValue['reversedAt']>;
  reversalReason: FormControl<OrderAdjustmentHistoryFormRawValue['reversalReason']>;
  createdDate: FormControl<OrderAdjustmentHistoryFormRawValue['createdDate']>;
  modifiedDate: FormControl<OrderAdjustmentHistoryFormRawValue['modifiedDate']>;
  appliedBy: FormControl<OrderAdjustmentHistoryFormRawValue['appliedBy']>;
  reversedBy: FormControl<OrderAdjustmentHistoryFormRawValue['reversedBy']>;
  createdBy: FormControl<OrderAdjustmentHistoryFormRawValue['createdBy']>;
  modifiedBy: FormControl<OrderAdjustmentHistoryFormRawValue['modifiedBy']>;
  orderAdjustment: FormControl<OrderAdjustmentHistoryFormRawValue['orderAdjustment']>;
};

export type OrderAdjustmentHistoryFormGroup = FormGroup<OrderAdjustmentHistoryFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class OrderAdjustmentHistoryFormService {
  createOrderAdjustmentHistoryFormGroup(
    orderAdjustmentHistory: OrderAdjustmentHistoryFormGroupInput = { id: null }
  ): OrderAdjustmentHistoryFormGroup {
    const orderAdjustmentHistoryRawValue = this.convertOrderAdjustmentHistoryToOrderAdjustmentHistoryRawValue({
      ...this.getFormDefaults(),
      ...orderAdjustmentHistory,
    });
    return new FormGroup<OrderAdjustmentHistoryFormGroupContent>({
      id: new FormControl(
        { value: orderAdjustmentHistoryRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        }
      ),
      originalAmount: new FormControl(orderAdjustmentHistoryRawValue.originalAmount, {
        validators: [Validators.required],
      }),
      adjustedAmount: new FormControl(orderAdjustmentHistoryRawValue.adjustedAmount, {
        validators: [Validators.required],
      }),
      adjustmentValue: new FormControl(orderAdjustmentHistoryRawValue.adjustmentValue, {
        validators: [Validators.required],
      }),
      calculationDetails: new FormControl(orderAdjustmentHistoryRawValue.calculationDetails),
      appliedAt: new FormControl(orderAdjustmentHistoryRawValue.appliedAt, {
        validators: [Validators.required],
      }),
      reason: new FormControl(orderAdjustmentHistoryRawValue.reason, {
        validators: [Validators.maxLength(500)],
      }),
      isReversed: new FormControl(orderAdjustmentHistoryRawValue.isReversed),
      reversedAt: new FormControl(orderAdjustmentHistoryRawValue.reversedAt),
      reversalReason: new FormControl(orderAdjustmentHistoryRawValue.reversalReason, {
        validators: [Validators.maxLength(500)],
      }),
      createdDate: new FormControl(orderAdjustmentHistoryRawValue.createdDate, {
        validators: [Validators.required],
      }),
      modifiedDate: new FormControl(orderAdjustmentHistoryRawValue.modifiedDate),
      appliedBy: new FormControl(orderAdjustmentHistoryRawValue.appliedBy),
      reversedBy: new FormControl(orderAdjustmentHistoryRawValue.reversedBy),
      createdBy: new FormControl(orderAdjustmentHistoryRawValue.createdBy, {
        validators: [Validators.required],
      }),
      modifiedBy: new FormControl(orderAdjustmentHistoryRawValue.modifiedBy),
      orderAdjustment: new FormControl(orderAdjustmentHistoryRawValue.orderAdjustment),
    });
  }

  getOrderAdjustmentHistory(form: OrderAdjustmentHistoryFormGroup): IOrderAdjustmentHistory | NewOrderAdjustmentHistory {
    return this.convertOrderAdjustmentHistoryRawValueToOrderAdjustmentHistory(
      form.getRawValue() as OrderAdjustmentHistoryFormRawValue | NewOrderAdjustmentHistoryFormRawValue
    );
  }

  resetForm(form: OrderAdjustmentHistoryFormGroup, orderAdjustmentHistory: OrderAdjustmentHistoryFormGroupInput): void {
    const orderAdjustmentHistoryRawValue = this.convertOrderAdjustmentHistoryToOrderAdjustmentHistoryRawValue({
      ...this.getFormDefaults(),
      ...orderAdjustmentHistory,
    });
    form.reset(
      {
        ...orderAdjustmentHistoryRawValue,
        id: { value: orderAdjustmentHistoryRawValue.id, disabled: true },
      } as any /* cast to workaround https://github.com/angular/angular/issues/46458 */
    );
  }

  private getFormDefaults(): OrderAdjustmentHistoryFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      appliedAt: currentTime,
      isReversed: false,
      reversedAt: currentTime,
      createdDate: currentTime,
      modifiedDate: currentTime,
    };
  }

  private convertOrderAdjustmentHistoryRawValueToOrderAdjustmentHistory(
    rawOrderAdjustmentHistory: OrderAdjustmentHistoryFormRawValue | NewOrderAdjustmentHistoryFormRawValue
  ): IOrderAdjustmentHistory | NewOrderAdjustmentHistory {
    return {
      ...rawOrderAdjustmentHistory,
      appliedAt: dayjs(rawOrderAdjustmentHistory.appliedAt, DATE_TIME_FORMAT),
      reversedAt: dayjs(rawOrderAdjustmentHistory.reversedAt, DATE_TIME_FORMAT),
      createdDate: dayjs(rawOrderAdjustmentHistory.createdDate, DATE_TIME_FORMAT),
      modifiedDate: dayjs(rawOrderAdjustmentHistory.modifiedDate, DATE_TIME_FORMAT),
    };
  }

  private convertOrderAdjustmentHistoryToOrderAdjustmentHistoryRawValue(
    orderAdjustmentHistory: IOrderAdjustmentHistory | (Partial<NewOrderAdjustmentHistory> & OrderAdjustmentHistoryFormDefaults)
  ): OrderAdjustmentHistoryFormRawValue | PartialWithRequiredKeyOf<NewOrderAdjustmentHistoryFormRawValue> {
    return {
      ...orderAdjustmentHistory,
      appliedAt: orderAdjustmentHistory.appliedAt ? orderAdjustmentHistory.appliedAt.format(DATE_TIME_FORMAT) : undefined,
      reversedAt: orderAdjustmentHistory.reversedAt ? orderAdjustmentHistory.reversedAt.format(DATE_TIME_FORMAT) : undefined,
      createdDate: orderAdjustmentHistory.createdDate ? orderAdjustmentHistory.createdDate.format(DATE_TIME_FORMAT) : undefined,
      modifiedDate: orderAdjustmentHistory.modifiedDate ? orderAdjustmentHistory.modifiedDate.format(DATE_TIME_FORMAT) : undefined,
    };
  }
}
