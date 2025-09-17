import { Injectable } from '@angular/core';
import { FormGroup, FormControl, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';
import { DATE_TIME_FORMAT } from 'app/config/input.constants';
import { IUserAddress, NewUserAddress } from '../user-address.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IUserAddress for edit and NewUserAddressFormGroupInput for create.
 */
type UserAddressFormGroupInput = IUserAddress | PartialWithRequiredKeyOf<NewUserAddress>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends IUserAddress | NewUserAddress> = Omit<T, 'createdDate' | 'modifiedDate'> & {
  createdDate?: string | null;
  modifiedDate?: string | null;
};

type UserAddressFormRawValue = FormValueOf<IUserAddress>;

type NewUserAddressFormRawValue = FormValueOf<NewUserAddress>;

type UserAddressFormDefaults = Pick<NewUserAddress, 'id' | 'isDefault' | 'isActive' | 'createdDate' | 'modifiedDate'>;

type UserAddressFormGroupContent = {
  id: FormControl<UserAddressFormRawValue['id'] | NewUserAddress['id']>;
  addressType: FormControl<UserAddressFormRawValue['addressType']>;
  addressLine1: FormControl<UserAddressFormRawValue['addressLine1']>;
  addressLine2: FormControl<UserAddressFormRawValue['addressLine2']>;
  landmark: FormControl<UserAddressFormRawValue['landmark']>;
  name: FormControl<UserAddressFormRawValue['name']>;
  latitude: FormControl<UserAddressFormRawValue['latitude']>;
  longitude: FormControl<UserAddressFormRawValue['longitude']>;
  isDefault: FormControl<UserAddressFormRawValue['isDefault']>;
  isActive: FormControl<UserAddressFormRawValue['isActive']>;
  createdDate: FormControl<UserAddressFormRawValue['createdDate']>;
  modifiedDate: FormControl<UserAddressFormRawValue['modifiedDate']>;
  city: FormControl<UserAddressFormRawValue['city']>;
  state: FormControl<UserAddressFormRawValue['state']>;
  country: FormControl<UserAddressFormRawValue['country']>;
  pincode: FormControl<UserAddressFormRawValue['pincode']>;
  createdBy: FormControl<UserAddressFormRawValue['createdBy']>;
  modifiedBy: FormControl<UserAddressFormRawValue['modifiedBy']>;
  user: FormControl<UserAddressFormRawValue['user']>;
};

export type UserAddressFormGroup = FormGroup<UserAddressFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class UserAddressFormService {
  createUserAddressFormGroup(userAddress: UserAddressFormGroupInput = { id: null }): UserAddressFormGroup {
    const userAddressRawValue = this.convertUserAddressToUserAddressRawValue({
      ...this.getFormDefaults(),
      ...userAddress,
    });
    return new FormGroup<UserAddressFormGroupContent>({
      id: new FormControl(
        { value: userAddressRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        }
      ),
      addressType: new FormControl(userAddressRawValue.addressType, {
        validators: [Validators.required],
      }),
      addressLine1: new FormControl(userAddressRawValue.addressLine1, {
        validators: [Validators.required, Validators.maxLength(255)],
      }),
      addressLine2: new FormControl(userAddressRawValue.addressLine2, {
        validators: [Validators.maxLength(255)],
      }),
      landmark: new FormControl(userAddressRawValue.landmark, {
        validators: [Validators.maxLength(100)],
      }),
      name: new FormControl(userAddressRawValue.name, {
        validators: [Validators.required, Validators.maxLength(255)],
      }),
      latitude: new FormControl(userAddressRawValue.latitude),
      longitude: new FormControl(userAddressRawValue.longitude),
      isDefault: new FormControl(userAddressRawValue.isDefault),
      isActive: new FormControl(userAddressRawValue.isActive),
      createdDate: new FormControl(userAddressRawValue.createdDate, {
        validators: [Validators.required],
      }),
      modifiedDate: new FormControl(userAddressRawValue.modifiedDate),
      city: new FormControl(userAddressRawValue.city, {
        validators: [Validators.required],
      }),
      state: new FormControl(userAddressRawValue.state, {
        validators: [Validators.required],
      }),
      country: new FormControl(userAddressRawValue.country, {
        validators: [Validators.required],
      }),
      pincode: new FormControl(userAddressRawValue.pincode),
      createdBy: new FormControl(userAddressRawValue.createdBy, {
        validators: [Validators.required],
      }),
      modifiedBy: new FormControl(userAddressRawValue.modifiedBy),
      user: new FormControl(userAddressRawValue.user),
    });
  }

  getUserAddress(form: UserAddressFormGroup): IUserAddress | NewUserAddress {
    return this.convertUserAddressRawValueToUserAddress(form.getRawValue() as UserAddressFormRawValue | NewUserAddressFormRawValue);
  }

  resetForm(form: UserAddressFormGroup, userAddress: UserAddressFormGroupInput): void {
    const userAddressRawValue = this.convertUserAddressToUserAddressRawValue({ ...this.getFormDefaults(), ...userAddress });
    form.reset(
      {
        ...userAddressRawValue,
        id: { value: userAddressRawValue.id, disabled: true },
      } as any /* cast to workaround https://github.com/angular/angular/issues/46458 */
    );
  }

  private getFormDefaults(): UserAddressFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      isDefault: false,
      isActive: false,
      createdDate: currentTime,
      modifiedDate: currentTime,
    };
  }

  private convertUserAddressRawValueToUserAddress(
    rawUserAddress: UserAddressFormRawValue | NewUserAddressFormRawValue
  ): IUserAddress | NewUserAddress {
    return {
      ...rawUserAddress,
      createdDate: dayjs(rawUserAddress.createdDate, DATE_TIME_FORMAT),
      modifiedDate: dayjs(rawUserAddress.modifiedDate, DATE_TIME_FORMAT),
    };
  }

  private convertUserAddressToUserAddressRawValue(
    userAddress: IUserAddress | (Partial<NewUserAddress> & UserAddressFormDefaults)
  ): UserAddressFormRawValue | PartialWithRequiredKeyOf<NewUserAddressFormRawValue> {
    return {
      ...userAddress,
      createdDate: userAddress.createdDate ? userAddress.createdDate.format(DATE_TIME_FORMAT) : undefined,
      modifiedDate: userAddress.modifiedDate ? userAddress.modifiedDate.format(DATE_TIME_FORMAT) : undefined,
    };
  }
}
