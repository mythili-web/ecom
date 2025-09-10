import { Injectable } from '@angular/core';
import { FormGroup, FormControl, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';
import { DATE_TIME_FORMAT } from 'app/config/input.constants';
import { IOrderAdjustment, NewOrderAdjustment } from '../order-adjustment.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IOrderAdjustment for edit and NewOrderAdjustmentFormGroupInput for create.
 */
type OrderAdjustmentFormGroupInput = IOrderAdjustment | PartialWithRequiredKeyOf<NewOrderAdjustment>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends IOrderAdjustment | NewOrderAdjustment> = Omit<
  T,
  'startDate' | 'endDate' | 'approvedAt' | 'createdDate' | 'modifiedDate'
> & {
  startDate?: string | null;
  endDate?: string | null;
  approvedAt?: string | null;
  createdDate?: string | null;
  modifiedDate?: string | null;
};

type OrderAdjustmentFormRawValue = FormValueOf<IOrderAdjustment>;

type NewOrderAdjustmentFormRawValue = FormValueOf<NewOrderAdjustment>;

type OrderAdjustmentFormDefaults = Pick<
  NewOrderAdjustment,
  'id' | 'isPercentage' | 'isActive' | 'isAutoApplied' | 'startDate' | 'endDate' | 'approvedAt' | 'createdDate' | 'modifiedDate'
>;

type OrderAdjustmentFormGroupContent = {
  id: FormControl<OrderAdjustmentFormRawValue['id'] | NewOrderAdjustment['id']>;
  adjustmentType: FormControl<OrderAdjustmentFormRawValue['adjustmentType']>;
  name: FormControl<OrderAdjustmentFormRawValue['name']>;
  description: FormControl<OrderAdjustmentFormRawValue['description']>;
  amount: FormControl<OrderAdjustmentFormRawValue['amount']>;
  percentage: FormControl<OrderAdjustmentFormRawValue['percentage']>;
  isPercentage: FormControl<OrderAdjustmentFormRawValue['isPercentage']>;
  adjustmentScope: FormControl<OrderAdjustmentFormRawValue['adjustmentScope']>;
  priority: FormControl<OrderAdjustmentFormRawValue['priority']>;
  isActive: FormControl<OrderAdjustmentFormRawValue['isActive']>;
  isAutoApplied: FormControl<OrderAdjustmentFormRawValue['isAutoApplied']>;
  conditions: FormControl<OrderAdjustmentFormRawValue['conditions']>;
  maxUsageCount: FormControl<OrderAdjustmentFormRawValue['maxUsageCount']>;
  currentUsageCount: FormControl<OrderAdjustmentFormRawValue['currentUsageCount']>;
  applicableUserTypes: FormControl<OrderAdjustmentFormRawValue['applicableUserTypes']>;
  minimumOrderValue: FormControl<OrderAdjustmentFormRawValue['minimumOrderValue']>;
  maximumDiscountAmount: FormControl<OrderAdjustmentFormRawValue['maximumDiscountAmount']>;
  startDate: FormControl<OrderAdjustmentFormRawValue['startDate']>;
  endDate: FormControl<OrderAdjustmentFormRawValue['endDate']>;
  approvedAt: FormControl<OrderAdjustmentFormRawValue['approvedAt']>;
  createdDate: FormControl<OrderAdjustmentFormRawValue['createdDate']>;
  modifiedDate: FormControl<OrderAdjustmentFormRawValue['modifiedDate']>;
  createdBy: FormControl<OrderAdjustmentFormRawValue['createdBy']>;
  approvedBy: FormControl<OrderAdjustmentFormRawValue['approvedBy']>;
  order: FormControl<OrderAdjustmentFormRawValue['order']>;
};

export type OrderAdjustmentFormGroup = FormGroup<OrderAdjustmentFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class OrderAdjustmentFormService {
  createOrderAdjustmentFormGroup(orderAdjustment: OrderAdjustmentFormGroupInput = { id: null }): OrderAdjustmentFormGroup {
    const orderAdjustmentRawValue = this.convertOrderAdjustmentToOrderAdjustmentRawValue({
      ...this.getFormDefaults(),
      ...orderAdjustment,
    });
    return new FormGroup<OrderAdjustmentFormGroupContent>({
      id: new FormControl(
        { value: orderAdjustmentRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        }
      ),
      adjustmentType: new FormControl(orderAdjustmentRawValue.adjustmentType, {
        validators: [Validators.required],
      }),
      name: new FormControl(orderAdjustmentRawValue.name, {
        validators: [Validators.required, Validators.maxLength(100)],
      }),
      description: new FormControl(orderAdjustmentRawValue.description, {
        validators: [Validators.maxLength(500)],
      }),
      amount: new FormControl(orderAdjustmentRawValue.amount, {
        validators: [Validators.required],
      }),
      percentage: new FormControl(orderAdjustmentRawValue.percentage, {
        validators: [Validators.min(0), Validators.max(100)],
      }),
      isPercentage: new FormControl(orderAdjustmentRawValue.isPercentage, {
        validators: [Validators.required],
      }),
      adjustmentScope: new FormControl(orderAdjustmentRawValue.adjustmentScope, {
        validators: [Validators.required],
      }),
      priority: new FormControl(orderAdjustmentRawValue.priority),
      isActive: new FormControl(orderAdjustmentRawValue.isActive, {
        validators: [Validators.required],
      }),
      isAutoApplied: new FormControl(orderAdjustmentRawValue.isAutoApplied),
      conditions: new FormControl(orderAdjustmentRawValue.conditions),
      maxUsageCount: new FormControl(orderAdjustmentRawValue.maxUsageCount),
      currentUsageCount: new FormControl(orderAdjustmentRawValue.currentUsageCount, {
        validators: [Validators.min(0)],
      }),
      applicableUserTypes: new FormControl(orderAdjustmentRawValue.applicableUserTypes),
      minimumOrderValue: new FormControl(orderAdjustmentRawValue.minimumOrderValue, {
        validators: [Validators.min(0)],
      }),
      maximumDiscountAmount: new FormControl(orderAdjustmentRawValue.maximumDiscountAmount, {
        validators: [Validators.min(0)],
      }),
      startDate: new FormControl(orderAdjustmentRawValue.startDate),
      endDate: new FormControl(orderAdjustmentRawValue.endDate),
      approvedAt: new FormControl(orderAdjustmentRawValue.approvedAt),
      createdDate: new FormControl(orderAdjustmentRawValue.createdDate, {
        validators: [Validators.required],
      }),
      modifiedDate: new FormControl(orderAdjustmentRawValue.modifiedDate),
      createdBy: new FormControl(orderAdjustmentRawValue.createdBy, {
        validators: [Validators.required],
      }),
      approvedBy: new FormControl(orderAdjustmentRawValue.approvedBy),
      order: new FormControl(orderAdjustmentRawValue.order),
    });
  }

  getOrderAdjustment(form: OrderAdjustmentFormGroup): IOrderAdjustment | NewOrderAdjustment {
    return this.convertOrderAdjustmentRawValueToOrderAdjustment(
      form.getRawValue() as OrderAdjustmentFormRawValue | NewOrderAdjustmentFormRawValue
    );
  }

  resetForm(form: OrderAdjustmentFormGroup, orderAdjustment: OrderAdjustmentFormGroupInput): void {
    const orderAdjustmentRawValue = this.convertOrderAdjustmentToOrderAdjustmentRawValue({ ...this.getFormDefaults(), ...orderAdjustment });
    form.reset(
      {
        ...orderAdjustmentRawValue,
        id: { value: orderAdjustmentRawValue.id, disabled: true },
      } as any /* cast to workaround https://github.com/angular/angular/issues/46458 */
    );
  }

  private getFormDefaults(): OrderAdjustmentFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      isPercentage: false,
      isActive: false,
      isAutoApplied: false,
      startDate: currentTime,
      endDate: currentTime,
      approvedAt: currentTime,
      createdDate: currentTime,
      modifiedDate: currentTime,
    };
  }

  private convertOrderAdjustmentRawValueToOrderAdjustment(
    rawOrderAdjustment: OrderAdjustmentFormRawValue | NewOrderAdjustmentFormRawValue
  ): IOrderAdjustment | NewOrderAdjustment {
    return {
      ...rawOrderAdjustment,
      startDate: dayjs(rawOrderAdjustment.startDate, DATE_TIME_FORMAT),
      endDate: dayjs(rawOrderAdjustment.endDate, DATE_TIME_FORMAT),
      approvedAt: dayjs(rawOrderAdjustment.approvedAt, DATE_TIME_FORMAT),
      createdDate: dayjs(rawOrderAdjustment.createdDate, DATE_TIME_FORMAT),
      modifiedDate: dayjs(rawOrderAdjustment.modifiedDate, DATE_TIME_FORMAT),
    };
  }

  private convertOrderAdjustmentToOrderAdjustmentRawValue(
    orderAdjustment: IOrderAdjustment | (Partial<NewOrderAdjustment> & OrderAdjustmentFormDefaults)
  ): OrderAdjustmentFormRawValue | PartialWithRequiredKeyOf<NewOrderAdjustmentFormRawValue> {
    return {
      ...orderAdjustment,
      startDate: orderAdjustment.startDate ? orderAdjustment.startDate.format(DATE_TIME_FORMAT) : undefined,
      endDate: orderAdjustment.endDate ? orderAdjustment.endDate.format(DATE_TIME_FORMAT) : undefined,
      approvedAt: orderAdjustment.approvedAt ? orderAdjustment.approvedAt.format(DATE_TIME_FORMAT) : undefined,
      createdDate: orderAdjustment.createdDate ? orderAdjustment.createdDate.format(DATE_TIME_FORMAT) : undefined,
      modifiedDate: orderAdjustment.modifiedDate ? orderAdjustment.modifiedDate.format(DATE_TIME_FORMAT) : undefined,
    };
  }
}
