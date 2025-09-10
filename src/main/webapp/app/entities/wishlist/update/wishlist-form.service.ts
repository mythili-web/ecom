import { Injectable } from '@angular/core';
import { FormGroup, FormControl, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';
import { DATE_TIME_FORMAT } from 'app/config/input.constants';
import { IWishlist, NewWishlist } from '../wishlist.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IWishlist for edit and NewWishlistFormGroupInput for create.
 */
type WishlistFormGroupInput = IWishlist | PartialWithRequiredKeyOf<NewWishlist>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends IWishlist | NewWishlist> = Omit<T, 'createdAt' | 'updatedAt'> & {
  createdAt?: string | null;
  updatedAt?: string | null;
};

type WishlistFormRawValue = FormValueOf<IWishlist>;

type NewWishlistFormRawValue = FormValueOf<NewWishlist>;

type WishlistFormDefaults = Pick<NewWishlist, 'id' | 'isDefault' | 'isPublic' | 'createdAt' | 'updatedAt'>;

type WishlistFormGroupContent = {
  id: FormControl<WishlistFormRawValue['id'] | NewWishlist['id']>;
  name: FormControl<WishlistFormRawValue['name']>;
  isDefault: FormControl<WishlistFormRawValue['isDefault']>;
  isPublic: FormControl<WishlistFormRawValue['isPublic']>;
  createdAt: FormControl<WishlistFormRawValue['createdAt']>;
  updatedAt: FormControl<WishlistFormRawValue['updatedAt']>;
  user: FormControl<WishlistFormRawValue['user']>;
};

export type WishlistFormGroup = FormGroup<WishlistFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class WishlistFormService {
  createWishlistFormGroup(wishlist: WishlistFormGroupInput = { id: null }): WishlistFormGroup {
    const wishlistRawValue = this.convertWishlistToWishlistRawValue({
      ...this.getFormDefaults(),
      ...wishlist,
    });
    return new FormGroup<WishlistFormGroupContent>({
      id: new FormControl(
        { value: wishlistRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        }
      ),
      name: new FormControl(wishlistRawValue.name, {
        validators: [Validators.maxLength(100)],
      }),
      isDefault: new FormControl(wishlistRawValue.isDefault),
      isPublic: new FormControl(wishlistRawValue.isPublic),
      createdAt: new FormControl(wishlistRawValue.createdAt, {
        validators: [Validators.required],
      }),
      updatedAt: new FormControl(wishlistRawValue.updatedAt),
      user: new FormControl(wishlistRawValue.user),
    });
  }

  getWishlist(form: WishlistFormGroup): IWishlist | NewWishlist {
    return this.convertWishlistRawValueToWishlist(form.getRawValue() as WishlistFormRawValue | NewWishlistFormRawValue);
  }

  resetForm(form: WishlistFormGroup, wishlist: WishlistFormGroupInput): void {
    const wishlistRawValue = this.convertWishlistToWishlistRawValue({ ...this.getFormDefaults(), ...wishlist });
    form.reset(
      {
        ...wishlistRawValue,
        id: { value: wishlistRawValue.id, disabled: true },
      } as any /* cast to workaround https://github.com/angular/angular/issues/46458 */
    );
  }

  private getFormDefaults(): WishlistFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      isDefault: false,
      isPublic: false,
      createdAt: currentTime,
      updatedAt: currentTime,
    };
  }

  private convertWishlistRawValueToWishlist(rawWishlist: WishlistFormRawValue | NewWishlistFormRawValue): IWishlist | NewWishlist {
    return {
      ...rawWishlist,
      createdAt: dayjs(rawWishlist.createdAt, DATE_TIME_FORMAT),
      updatedAt: dayjs(rawWishlist.updatedAt, DATE_TIME_FORMAT),
    };
  }

  private convertWishlistToWishlistRawValue(
    wishlist: IWishlist | (Partial<NewWishlist> & WishlistFormDefaults)
  ): WishlistFormRawValue | PartialWithRequiredKeyOf<NewWishlistFormRawValue> {
    return {
      ...wishlist,
      createdAt: wishlist.createdAt ? wishlist.createdAt.format(DATE_TIME_FORMAT) : undefined,
      updatedAt: wishlist.updatedAt ? wishlist.updatedAt.format(DATE_TIME_FORMAT) : undefined,
    };
  }
}
