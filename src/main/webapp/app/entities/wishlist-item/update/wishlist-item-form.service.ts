import { Injectable } from '@angular/core';
import { FormGroup, FormControl, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';
import { DATE_TIME_FORMAT } from 'app/config/input.constants';
import { IWishlistItem, NewWishlistItem } from '../wishlist-item.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IWishlistItem for edit and NewWishlistItemFormGroupInput for create.
 */
type WishlistItemFormGroupInput = IWishlistItem | PartialWithRequiredKeyOf<NewWishlistItem>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends IWishlistItem | NewWishlistItem> = Omit<T, 'addedAt'> & {
  addedAt?: string | null;
};

type WishlistItemFormRawValue = FormValueOf<IWishlistItem>;

type NewWishlistItemFormRawValue = FormValueOf<NewWishlistItem>;

type WishlistItemFormDefaults = Pick<NewWishlistItem, 'id' | 'addedAt'>;

type WishlistItemFormGroupContent = {
  id: FormControl<WishlistItemFormRawValue['id'] | NewWishlistItem['id']>;
  addedAt: FormControl<WishlistItemFormRawValue['addedAt']>;
  priority: FormControl<WishlistItemFormRawValue['priority']>;
  notes: FormControl<WishlistItemFormRawValue['notes']>;
  variant: FormControl<WishlistItemFormRawValue['variant']>;
  product: FormControl<WishlistItemFormRawValue['product']>;
  wishlist: FormControl<WishlistItemFormRawValue['wishlist']>;
};

export type WishlistItemFormGroup = FormGroup<WishlistItemFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class WishlistItemFormService {
  createWishlistItemFormGroup(wishlistItem: WishlistItemFormGroupInput = { id: null }): WishlistItemFormGroup {
    const wishlistItemRawValue = this.convertWishlistItemToWishlistItemRawValue({
      ...this.getFormDefaults(),
      ...wishlistItem,
    });
    return new FormGroup<WishlistItemFormGroupContent>({
      id: new FormControl(
        { value: wishlistItemRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        }
      ),
      addedAt: new FormControl(wishlistItemRawValue.addedAt, {
        validators: [Validators.required],
      }),
      priority: new FormControl(wishlistItemRawValue.priority),
      notes: new FormControl(wishlistItemRawValue.notes, {
        validators: [Validators.maxLength(500)],
      }),
      variant: new FormControl(wishlistItemRawValue.variant),
      product: new FormControl(wishlistItemRawValue.product),
      wishlist: new FormControl(wishlistItemRawValue.wishlist),
    });
  }

  getWishlistItem(form: WishlistItemFormGroup): IWishlistItem | NewWishlistItem {
    return this.convertWishlistItemRawValueToWishlistItem(form.getRawValue() as WishlistItemFormRawValue | NewWishlistItemFormRawValue);
  }

  resetForm(form: WishlistItemFormGroup, wishlistItem: WishlistItemFormGroupInput): void {
    const wishlistItemRawValue = this.convertWishlistItemToWishlistItemRawValue({ ...this.getFormDefaults(), ...wishlistItem });
    form.reset(
      {
        ...wishlistItemRawValue,
        id: { value: wishlistItemRawValue.id, disabled: true },
      } as any /* cast to workaround https://github.com/angular/angular/issues/46458 */
    );
  }

  private getFormDefaults(): WishlistItemFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      addedAt: currentTime,
    };
  }

  private convertWishlistItemRawValueToWishlistItem(
    rawWishlistItem: WishlistItemFormRawValue | NewWishlistItemFormRawValue
  ): IWishlistItem | NewWishlistItem {
    return {
      ...rawWishlistItem,
      addedAt: dayjs(rawWishlistItem.addedAt, DATE_TIME_FORMAT),
    };
  }

  private convertWishlistItemToWishlistItemRawValue(
    wishlistItem: IWishlistItem | (Partial<NewWishlistItem> & WishlistItemFormDefaults)
  ): WishlistItemFormRawValue | PartialWithRequiredKeyOf<NewWishlistItemFormRawValue> {
    return {
      ...wishlistItem,
      addedAt: wishlistItem.addedAt ? wishlistItem.addedAt.format(DATE_TIME_FORMAT) : undefined,
    };
  }
}
