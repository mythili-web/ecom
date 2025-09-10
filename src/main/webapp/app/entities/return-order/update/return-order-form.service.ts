import { Injectable } from '@angular/core';
import { FormGroup, FormControl, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';
import { DATE_TIME_FORMAT } from 'app/config/input.constants';
import { IReturnOrder, NewReturnOrder } from '../return-order.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IReturnOrder for edit and NewReturnOrderFormGroupInput for create.
 */
type ReturnOrderFormGroupInput = IReturnOrder | PartialWithRequiredKeyOf<NewReturnOrder>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends IReturnOrder | NewReturnOrder> = Omit<
  T,
  'returnDate' | 'refundDate' | 'processedDate' | 'createdDate' | 'modifiedDate'
> & {
  returnDate?: string | null;
  refundDate?: string | null;
  processedDate?: string | null;
  createdDate?: string | null;
  modifiedDate?: string | null;
};

type ReturnOrderFormRawValue = FormValueOf<IReturnOrder>;

type NewReturnOrderFormRawValue = FormValueOf<NewReturnOrder>;

type ReturnOrderFormDefaults = Pick<
  NewReturnOrder,
  'id' | 'returnDate' | 'refundDate' | 'isPickupRequired' | 'processedDate' | 'createdDate' | 'modifiedDate'
>;

type ReturnOrderFormGroupContent = {
  id: FormControl<ReturnOrderFormRawValue['id'] | NewReturnOrder['id']>;
  returnNumber: FormControl<ReturnOrderFormRawValue['returnNumber']>;
  returnDate: FormControl<ReturnOrderFormRawValue['returnDate']>;
  reason: FormControl<ReturnOrderFormRawValue['reason']>;
  status: FormControl<ReturnOrderFormRawValue['status']>;
  returnAmount: FormControl<ReturnOrderFormRawValue['returnAmount']>;
  refundAmount: FormControl<ReturnOrderFormRawValue['refundAmount']>;
  refundMethod: FormControl<ReturnOrderFormRawValue['refundMethod']>;
  refundDate: FormControl<ReturnOrderFormRawValue['refundDate']>;
  isPickupRequired: FormControl<ReturnOrderFormRawValue['isPickupRequired']>;
  pickupDate: FormControl<ReturnOrderFormRawValue['pickupDate']>;
  notes: FormControl<ReturnOrderFormRawValue['notes']>;
  images: FormControl<ReturnOrderFormRawValue['images']>;
  adminNotes: FormControl<ReturnOrderFormRawValue['adminNotes']>;
  processedDate: FormControl<ReturnOrderFormRawValue['processedDate']>;
  createdDate: FormControl<ReturnOrderFormRawValue['createdDate']>;
  modifiedDate: FormControl<ReturnOrderFormRawValue['modifiedDate']>;
  createdBy: FormControl<ReturnOrderFormRawValue['createdBy']>;
  modifiedBy: FormControl<ReturnOrderFormRawValue['modifiedBy']>;
  order: FormControl<ReturnOrderFormRawValue['order']>;
  processedByUser: FormControl<ReturnOrderFormRawValue['processedByUser']>;
};

export type ReturnOrderFormGroup = FormGroup<ReturnOrderFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class ReturnOrderFormService {
  createReturnOrderFormGroup(returnOrder: ReturnOrderFormGroupInput = { id: null }): ReturnOrderFormGroup {
    const returnOrderRawValue = this.convertReturnOrderToReturnOrderRawValue({
      ...this.getFormDefaults(),
      ...returnOrder,
    });
    return new FormGroup<ReturnOrderFormGroupContent>({
      id: new FormControl(
        { value: returnOrderRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        }
      ),
      returnNumber: new FormControl(returnOrderRawValue.returnNumber, {
        validators: [Validators.required, Validators.maxLength(50)],
      }),
      returnDate: new FormControl(returnOrderRawValue.returnDate, {
        validators: [Validators.required],
      }),
      reason: new FormControl(returnOrderRawValue.reason, {
        validators: [Validators.required],
      }),
      status: new FormControl(returnOrderRawValue.status, {
        validators: [Validators.required],
      }),
      returnAmount: new FormControl(returnOrderRawValue.returnAmount, {
        validators: [Validators.required, Validators.min(0)],
      }),
      refundAmount: new FormControl(returnOrderRawValue.refundAmount, {
        validators: [Validators.min(0)],
      }),
      refundMethod: new FormControl(returnOrderRawValue.refundMethod),
      refundDate: new FormControl(returnOrderRawValue.refundDate),
      isPickupRequired: new FormControl(returnOrderRawValue.isPickupRequired),
      pickupDate: new FormControl(returnOrderRawValue.pickupDate),
      notes: new FormControl(returnOrderRawValue.notes),
      images: new FormControl(returnOrderRawValue.images),
      adminNotes: new FormControl(returnOrderRawValue.adminNotes),
      processedDate: new FormControl(returnOrderRawValue.processedDate),
      createdDate: new FormControl(returnOrderRawValue.createdDate, {
        validators: [Validators.required],
      }),
      modifiedDate: new FormControl(returnOrderRawValue.modifiedDate),
      createdBy: new FormControl(returnOrderRawValue.createdBy, {
        validators: [Validators.required],
      }),
      modifiedBy: new FormControl(returnOrderRawValue.modifiedBy),
      order: new FormControl(returnOrderRawValue.order),
      processedByUser: new FormControl(returnOrderRawValue.processedByUser),
    });
  }

  getReturnOrder(form: ReturnOrderFormGroup): IReturnOrder | NewReturnOrder {
    return this.convertReturnOrderRawValueToReturnOrder(form.getRawValue() as ReturnOrderFormRawValue | NewReturnOrderFormRawValue);
  }

  resetForm(form: ReturnOrderFormGroup, returnOrder: ReturnOrderFormGroupInput): void {
    const returnOrderRawValue = this.convertReturnOrderToReturnOrderRawValue({ ...this.getFormDefaults(), ...returnOrder });
    form.reset(
      {
        ...returnOrderRawValue,
        id: { value: returnOrderRawValue.id, disabled: true },
      } as any /* cast to workaround https://github.com/angular/angular/issues/46458 */
    );
  }

  private getFormDefaults(): ReturnOrderFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      returnDate: currentTime,
      refundDate: currentTime,
      isPickupRequired: false,
      processedDate: currentTime,
      createdDate: currentTime,
      modifiedDate: currentTime,
    };
  }

  private convertReturnOrderRawValueToReturnOrder(
    rawReturnOrder: ReturnOrderFormRawValue | NewReturnOrderFormRawValue
  ): IReturnOrder | NewReturnOrder {
    return {
      ...rawReturnOrder,
      returnDate: dayjs(rawReturnOrder.returnDate, DATE_TIME_FORMAT),
      refundDate: dayjs(rawReturnOrder.refundDate, DATE_TIME_FORMAT),
      processedDate: dayjs(rawReturnOrder.processedDate, DATE_TIME_FORMAT),
      createdDate: dayjs(rawReturnOrder.createdDate, DATE_TIME_FORMAT),
      modifiedDate: dayjs(rawReturnOrder.modifiedDate, DATE_TIME_FORMAT),
    };
  }

  private convertReturnOrderToReturnOrderRawValue(
    returnOrder: IReturnOrder | (Partial<NewReturnOrder> & ReturnOrderFormDefaults)
  ): ReturnOrderFormRawValue | PartialWithRequiredKeyOf<NewReturnOrderFormRawValue> {
    return {
      ...returnOrder,
      returnDate: returnOrder.returnDate ? returnOrder.returnDate.format(DATE_TIME_FORMAT) : undefined,
      refundDate: returnOrder.refundDate ? returnOrder.refundDate.format(DATE_TIME_FORMAT) : undefined,
      processedDate: returnOrder.processedDate ? returnOrder.processedDate.format(DATE_TIME_FORMAT) : undefined,
      createdDate: returnOrder.createdDate ? returnOrder.createdDate.format(DATE_TIME_FORMAT) : undefined,
      modifiedDate: returnOrder.modifiedDate ? returnOrder.modifiedDate.format(DATE_TIME_FORMAT) : undefined,
    };
  }
}
