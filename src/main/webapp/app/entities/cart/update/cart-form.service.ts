import { Injectable } from '@angular/core';
import { FormGroup, FormControl, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';
import { DATE_TIME_FORMAT } from 'app/config/input.constants';
import { ICart, NewCart } from '../cart.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts ICart for edit and NewCartFormGroupInput for create.
 */
type CartFormGroupInput = ICart | PartialWithRequiredKeyOf<NewCart>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends ICart | NewCart> = Omit<T, 'createdAt' | 'updatedAt' | 'expiresAt'> & {
  createdAt?: string | null;
  updatedAt?: string | null;
  expiresAt?: string | null;
};

type CartFormRawValue = FormValueOf<ICart>;

type NewCartFormRawValue = FormValueOf<NewCart>;

type CartFormDefaults = Pick<NewCart, 'id' | 'createdAt' | 'updatedAt' | 'expiresAt'>;

type CartFormGroupContent = {
  id: FormControl<CartFormRawValue['id'] | NewCart['id']>;
  sessionId: FormControl<CartFormRawValue['sessionId']>;
  createdAt: FormControl<CartFormRawValue['createdAt']>;
  updatedAt: FormControl<CartFormRawValue['updatedAt']>;
  expiresAt: FormControl<CartFormRawValue['expiresAt']>;
  totalItems: FormControl<CartFormRawValue['totalItems']>;
  totalAmount: FormControl<CartFormRawValue['totalAmount']>;
  currency: FormControl<CartFormRawValue['currency']>;
  status: FormControl<CartFormRawValue['status']>;
  user: FormControl<CartFormRawValue['user']>;
};

export type CartFormGroup = FormGroup<CartFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class CartFormService {
  createCartFormGroup(cart: CartFormGroupInput = { id: null }): CartFormGroup {
    const cartRawValue = this.convertCartToCartRawValue({
      ...this.getFormDefaults(),
      ...cart,
    });
    return new FormGroup<CartFormGroupContent>({
      id: new FormControl(
        { value: cartRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        }
      ),
      sessionId: new FormControl(cartRawValue.sessionId, {
        validators: [Validators.required, Validators.maxLength(100)],
      }),
      createdAt: new FormControl(cartRawValue.createdAt, {
        validators: [Validators.required],
      }),
      updatedAt: new FormControl(cartRawValue.updatedAt),
      expiresAt: new FormControl(cartRawValue.expiresAt),
      totalItems: new FormControl(cartRawValue.totalItems, {
        validators: [Validators.min(0)],
      }),
      totalAmount: new FormControl(cartRawValue.totalAmount, {
        validators: [Validators.min(0)],
      }),
      currency: new FormControl(cartRawValue.currency, {
        validators: [Validators.maxLength(3)],
      }),
      status: new FormControl(cartRawValue.status),
      user: new FormControl(cartRawValue.user),
    });
  }

  getCart(form: CartFormGroup): ICart | NewCart {
    return this.convertCartRawValueToCart(form.getRawValue() as CartFormRawValue | NewCartFormRawValue);
  }

  resetForm(form: CartFormGroup, cart: CartFormGroupInput): void {
    const cartRawValue = this.convertCartToCartRawValue({ ...this.getFormDefaults(), ...cart });
    form.reset(
      {
        ...cartRawValue,
        id: { value: cartRawValue.id, disabled: true },
      } as any /* cast to workaround https://github.com/angular/angular/issues/46458 */
    );
  }

  private getFormDefaults(): CartFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      createdAt: currentTime,
      updatedAt: currentTime,
      expiresAt: currentTime,
    };
  }

  private convertCartRawValueToCart(rawCart: CartFormRawValue | NewCartFormRawValue): ICart | NewCart {
    return {
      ...rawCart,
      createdAt: dayjs(rawCart.createdAt, DATE_TIME_FORMAT),
      updatedAt: dayjs(rawCart.updatedAt, DATE_TIME_FORMAT),
      expiresAt: dayjs(rawCart.expiresAt, DATE_TIME_FORMAT),
    };
  }

  private convertCartToCartRawValue(
    cart: ICart | (Partial<NewCart> & CartFormDefaults)
  ): CartFormRawValue | PartialWithRequiredKeyOf<NewCartFormRawValue> {
    return {
      ...cart,
      createdAt: cart.createdAt ? cart.createdAt.format(DATE_TIME_FORMAT) : undefined,
      updatedAt: cart.updatedAt ? cart.updatedAt.format(DATE_TIME_FORMAT) : undefined,
      expiresAt: cart.expiresAt ? cart.expiresAt.format(DATE_TIME_FORMAT) : undefined,
    };
  }
}
