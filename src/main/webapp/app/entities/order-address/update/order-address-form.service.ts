import { Injectable } from '@angular/core';
import { FormGroup, FormControl, Validators } from '@angular/forms';

import { IOrderAddress, NewOrderAddress } from '../order-address.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IOrderAddress for edit and NewOrderAddressFormGroupInput for create.
 */
type OrderAddressFormGroupInput = IOrderAddress | PartialWithRequiredKeyOf<NewOrderAddress>;

type OrderAddressFormDefaults = Pick<NewOrderAddress, 'id'>;

type OrderAddressFormGroupContent = {
  id: FormControl<IOrderAddress['id'] | NewOrderAddress['id']>;
  type: FormControl<IOrderAddress['type']>;
  userAddress: FormControl<IOrderAddress['userAddress']>;
  city: FormControl<IOrderAddress['city']>;
  state: FormControl<IOrderAddress['state']>;
  country: FormControl<IOrderAddress['country']>;
  pincode: FormControl<IOrderAddress['pincode']>;
  order: FormControl<IOrderAddress['order']>;
};

export type OrderAddressFormGroup = FormGroup<OrderAddressFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class OrderAddressFormService {
  createOrderAddressFormGroup(orderAddress: OrderAddressFormGroupInput = { id: null }): OrderAddressFormGroup {
    const orderAddressRawValue = {
      ...this.getFormDefaults(),
      ...orderAddress,
    };
    return new FormGroup<OrderAddressFormGroupContent>({
      id: new FormControl(
        { value: orderAddressRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        }
      ),
      type: new FormControl(orderAddressRawValue.type, {
        validators: [Validators.required],
      }),
      userAddress: new FormControl(orderAddressRawValue.userAddress),
      city: new FormControl(orderAddressRawValue.city, {
        validators: [Validators.required],
      }),
      state: new FormControl(orderAddressRawValue.state, {
        validators: [Validators.required],
      }),
      country: new FormControl(orderAddressRawValue.country, {
        validators: [Validators.required],
      }),
      pincode: new FormControl(orderAddressRawValue.pincode),
      order: new FormControl(orderAddressRawValue.order),
    });
  }

  getOrderAddress(form: OrderAddressFormGroup): IOrderAddress | NewOrderAddress {
    return form.getRawValue() as IOrderAddress | NewOrderAddress;
  }

  resetForm(form: OrderAddressFormGroup, orderAddress: OrderAddressFormGroupInput): void {
    const orderAddressRawValue = { ...this.getFormDefaults(), ...orderAddress };
    form.reset(
      {
        ...orderAddressRawValue,
        id: { value: orderAddressRawValue.id, disabled: true },
      } as any /* cast to workaround https://github.com/angular/angular/issues/46458 */
    );
  }

  private getFormDefaults(): OrderAddressFormDefaults {
    return {
      id: null,
    };
  }
}
