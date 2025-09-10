import { Injectable } from '@angular/core';
import { FormGroup, FormControl, Validators } from '@angular/forms';

import { IReturnOrderItem, NewReturnOrderItem } from '../return-order-item.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IReturnOrderItem for edit and NewReturnOrderItemFormGroupInput for create.
 */
type ReturnOrderItemFormGroupInput = IReturnOrderItem | PartialWithRequiredKeyOf<NewReturnOrderItem>;

type ReturnOrderItemFormDefaults = Pick<NewReturnOrderItem, 'id'>;

type ReturnOrderItemFormGroupContent = {
  id: FormControl<IReturnOrderItem['id'] | NewReturnOrderItem['id']>;
  quantity: FormControl<IReturnOrderItem['quantity']>;
  unitPrice: FormControl<IReturnOrderItem['unitPrice']>;
  totalPrice: FormControl<IReturnOrderItem['totalPrice']>;
  condition: FormControl<IReturnOrderItem['condition']>;
  reason: FormControl<IReturnOrderItem['reason']>;
  images: FormControl<IReturnOrderItem['images']>;
  orderItem: FormControl<IReturnOrderItem['orderItem']>;
  returnOrder: FormControl<IReturnOrderItem['returnOrder']>;
};

export type ReturnOrderItemFormGroup = FormGroup<ReturnOrderItemFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class ReturnOrderItemFormService {
  createReturnOrderItemFormGroup(returnOrderItem: ReturnOrderItemFormGroupInput = { id: null }): ReturnOrderItemFormGroup {
    const returnOrderItemRawValue = {
      ...this.getFormDefaults(),
      ...returnOrderItem,
    };
    return new FormGroup<ReturnOrderItemFormGroupContent>({
      id: new FormControl(
        { value: returnOrderItemRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        }
      ),
      quantity: new FormControl(returnOrderItemRawValue.quantity, {
        validators: [Validators.required, Validators.min(1)],
      }),
      unitPrice: new FormControl(returnOrderItemRawValue.unitPrice, {
        validators: [Validators.required, Validators.min(0)],
      }),
      totalPrice: new FormControl(returnOrderItemRawValue.totalPrice, {
        validators: [Validators.required, Validators.min(0)],
      }),
      condition: new FormControl(returnOrderItemRawValue.condition, {
        validators: [Validators.required],
      }),
      reason: new FormControl(returnOrderItemRawValue.reason, {
        validators: [Validators.maxLength(500)],
      }),
      images: new FormControl(returnOrderItemRawValue.images),
      orderItem: new FormControl(returnOrderItemRawValue.orderItem),
      returnOrder: new FormControl(returnOrderItemRawValue.returnOrder),
    });
  }

  getReturnOrderItem(form: ReturnOrderItemFormGroup): IReturnOrderItem | NewReturnOrderItem {
    return form.getRawValue() as IReturnOrderItem | NewReturnOrderItem;
  }

  resetForm(form: ReturnOrderItemFormGroup, returnOrderItem: ReturnOrderItemFormGroupInput): void {
    const returnOrderItemRawValue = { ...this.getFormDefaults(), ...returnOrderItem };
    form.reset(
      {
        ...returnOrderItemRawValue,
        id: { value: returnOrderItemRawValue.id, disabled: true },
      } as any /* cast to workaround https://github.com/angular/angular/issues/46458 */
    );
  }

  private getFormDefaults(): ReturnOrderItemFormDefaults {
    return {
      id: null,
    };
  }
}
