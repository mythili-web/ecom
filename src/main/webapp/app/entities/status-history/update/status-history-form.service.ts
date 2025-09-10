import { Injectable } from '@angular/core';
import { FormGroup, FormControl, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';
import { DATE_TIME_FORMAT } from 'app/config/input.constants';
import { IStatusHistory, NewStatusHistory } from '../status-history.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IStatusHistory for edit and NewStatusHistoryFormGroupInput for create.
 */
type StatusHistoryFormGroupInput = IStatusHistory | PartialWithRequiredKeyOf<NewStatusHistory>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends IStatusHistory | NewStatusHistory> = Omit<T, 'changedAt' | 'createdDate' | 'modifiedDate'> & {
  changedAt?: string | null;
  createdDate?: string | null;
  modifiedDate?: string | null;
};

type StatusHistoryFormRawValue = FormValueOf<IStatusHistory>;

type NewStatusHistoryFormRawValue = FormValueOf<NewStatusHistory>;

type StatusHistoryFormDefaults = Pick<NewStatusHistory, 'id' | 'changedAt' | 'createdDate' | 'modifiedDate'>;

type StatusHistoryFormGroupContent = {
  id: FormControl<StatusHistoryFormRawValue['id'] | NewStatusHistory['id']>;
  entityType: FormControl<StatusHistoryFormRawValue['entityType']>;
  previousStatus: FormControl<StatusHistoryFormRawValue['previousStatus']>;
  newStatus: FormControl<StatusHistoryFormRawValue['newStatus']>;
  changedAt: FormControl<StatusHistoryFormRawValue['changedAt']>;
  reason: FormControl<StatusHistoryFormRawValue['reason']>;
  notes: FormControl<StatusHistoryFormRawValue['notes']>;
  createdDate: FormControl<StatusHistoryFormRawValue['createdDate']>;
  modifiedDate: FormControl<StatusHistoryFormRawValue['modifiedDate']>;
  createdBy: FormControl<StatusHistoryFormRawValue['createdBy']>;
  modifiedBy: FormControl<StatusHistoryFormRawValue['modifiedBy']>;
  order: FormControl<StatusHistoryFormRawValue['order']>;
  product: FormControl<StatusHistoryFormRawValue['product']>;
  user: FormControl<StatusHistoryFormRawValue['user']>;
  vendor: FormControl<StatusHistoryFormRawValue['vendor']>;
  payment: FormControl<StatusHistoryFormRawValue['payment']>;
  returnOrder: FormControl<StatusHistoryFormRawValue['returnOrder']>;
  category: FormControl<StatusHistoryFormRawValue['category']>;
  inventory: FormControl<StatusHistoryFormRawValue['inventory']>;
  cart: FormControl<StatusHistoryFormRawValue['cart']>;
  wishlist: FormControl<StatusHistoryFormRawValue['wishlist']>;
  changedBy: FormControl<StatusHistoryFormRawValue['changedBy']>;
};

export type StatusHistoryFormGroup = FormGroup<StatusHistoryFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class StatusHistoryFormService {
  createStatusHistoryFormGroup(statusHistory: StatusHistoryFormGroupInput = { id: null }): StatusHistoryFormGroup {
    const statusHistoryRawValue = this.convertStatusHistoryToStatusHistoryRawValue({
      ...this.getFormDefaults(),
      ...statusHistory,
    });
    return new FormGroup<StatusHistoryFormGroupContent>({
      id: new FormControl(
        { value: statusHistoryRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        }
      ),
      entityType: new FormControl(statusHistoryRawValue.entityType, {
        validators: [Validators.required],
      }),
      previousStatus: new FormControl(statusHistoryRawValue.previousStatus, {
        validators: [Validators.maxLength(50)],
      }),
      newStatus: new FormControl(statusHistoryRawValue.newStatus, {
        validators: [Validators.required, Validators.maxLength(50)],
      }),
      changedAt: new FormControl(statusHistoryRawValue.changedAt, {
        validators: [Validators.required],
      }),
      reason: new FormControl(statusHistoryRawValue.reason, {
        validators: [Validators.maxLength(500)],
      }),
      notes: new FormControl(statusHistoryRawValue.notes),
      createdDate: new FormControl(statusHistoryRawValue.createdDate, {
        validators: [Validators.required],
      }),
      modifiedDate: new FormControl(statusHistoryRawValue.modifiedDate),
      createdBy: new FormControl(statusHistoryRawValue.createdBy, {
        validators: [Validators.required],
      }),
      modifiedBy: new FormControl(statusHistoryRawValue.modifiedBy),
      order: new FormControl(statusHistoryRawValue.order),
      product: new FormControl(statusHistoryRawValue.product),
      user: new FormControl(statusHistoryRawValue.user),
      vendor: new FormControl(statusHistoryRawValue.vendor),
      payment: new FormControl(statusHistoryRawValue.payment),
      returnOrder: new FormControl(statusHistoryRawValue.returnOrder),
      category: new FormControl(statusHistoryRawValue.category),
      inventory: new FormControl(statusHistoryRawValue.inventory),
      cart: new FormControl(statusHistoryRawValue.cart),
      wishlist: new FormControl(statusHistoryRawValue.wishlist),
      changedBy: new FormControl(statusHistoryRawValue.changedBy),
    });
  }

  getStatusHistory(form: StatusHistoryFormGroup): IStatusHistory | NewStatusHistory {
    return this.convertStatusHistoryRawValueToStatusHistory(form.getRawValue() as StatusHistoryFormRawValue | NewStatusHistoryFormRawValue);
  }

  resetForm(form: StatusHistoryFormGroup, statusHistory: StatusHistoryFormGroupInput): void {
    const statusHistoryRawValue = this.convertStatusHistoryToStatusHistoryRawValue({ ...this.getFormDefaults(), ...statusHistory });
    form.reset(
      {
        ...statusHistoryRawValue,
        id: { value: statusHistoryRawValue.id, disabled: true },
      } as any /* cast to workaround https://github.com/angular/angular/issues/46458 */
    );
  }

  private getFormDefaults(): StatusHistoryFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      changedAt: currentTime,
      createdDate: currentTime,
      modifiedDate: currentTime,
    };
  }

  private convertStatusHistoryRawValueToStatusHistory(
    rawStatusHistory: StatusHistoryFormRawValue | NewStatusHistoryFormRawValue
  ): IStatusHistory | NewStatusHistory {
    return {
      ...rawStatusHistory,
      changedAt: dayjs(rawStatusHistory.changedAt, DATE_TIME_FORMAT),
      createdDate: dayjs(rawStatusHistory.createdDate, DATE_TIME_FORMAT),
      modifiedDate: dayjs(rawStatusHistory.modifiedDate, DATE_TIME_FORMAT),
    };
  }

  private convertStatusHistoryToStatusHistoryRawValue(
    statusHistory: IStatusHistory | (Partial<NewStatusHistory> & StatusHistoryFormDefaults)
  ): StatusHistoryFormRawValue | PartialWithRequiredKeyOf<NewStatusHistoryFormRawValue> {
    return {
      ...statusHistory,
      changedAt: statusHistory.changedAt ? statusHistory.changedAt.format(DATE_TIME_FORMAT) : undefined,
      createdDate: statusHistory.createdDate ? statusHistory.createdDate.format(DATE_TIME_FORMAT) : undefined,
      modifiedDate: statusHistory.modifiedDate ? statusHistory.modifiedDate.format(DATE_TIME_FORMAT) : undefined,
    };
  }
}
