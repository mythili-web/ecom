import { Injectable } from '@angular/core';
import { FormGroup, FormControl, Validators } from '@angular/forms';

import { IVendorAddress, NewVendorAddress } from '../vendor-address.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IVendorAddress for edit and NewVendorAddressFormGroupInput for create.
 */
type VendorAddressFormGroupInput = IVendorAddress | PartialWithRequiredKeyOf<NewVendorAddress>;

type VendorAddressFormDefaults = Pick<NewVendorAddress, 'id' | 'isDefault'>;

type VendorAddressFormGroupContent = {
  id: FormControl<IVendorAddress['id'] | NewVendorAddress['id']>;
  addressType: FormControl<IVendorAddress['addressType']>;
  addressLine1: FormControl<IVendorAddress['addressLine1']>;
  addressLine2: FormControl<IVendorAddress['addressLine2']>;
  isDefault: FormControl<IVendorAddress['isDefault']>;
  city: FormControl<IVendorAddress['city']>;
  state: FormControl<IVendorAddress['state']>;
  country: FormControl<IVendorAddress['country']>;
  pincode: FormControl<IVendorAddress['pincode']>;
  vendor: FormControl<IVendorAddress['vendor']>;
};

export type VendorAddressFormGroup = FormGroup<VendorAddressFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class VendorAddressFormService {
  createVendorAddressFormGroup(vendorAddress: VendorAddressFormGroupInput = { id: null }): VendorAddressFormGroup {
    const vendorAddressRawValue = {
      ...this.getFormDefaults(),
      ...vendorAddress,
    };
    return new FormGroup<VendorAddressFormGroupContent>({
      id: new FormControl(
        { value: vendorAddressRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        }
      ),
      addressType: new FormControl(vendorAddressRawValue.addressType, {
        validators: [Validators.required],
      }),
      addressLine1: new FormControl(vendorAddressRawValue.addressLine1, {
        validators: [Validators.required, Validators.maxLength(255)],
      }),
      addressLine2: new FormControl(vendorAddressRawValue.addressLine2, {
        validators: [Validators.maxLength(255)],
      }),
      isDefault: new FormControl(vendorAddressRawValue.isDefault),
      city: new FormControl(vendorAddressRawValue.city, {
        validators: [Validators.required],
      }),
      state: new FormControl(vendorAddressRawValue.state, {
        validators: [Validators.required],
      }),
      country: new FormControl(vendorAddressRawValue.country, {
        validators: [Validators.required],
      }),
      pincode: new FormControl(vendorAddressRawValue.pincode),
      vendor: new FormControl(vendorAddressRawValue.vendor),
    });
  }

  getVendorAddress(form: VendorAddressFormGroup): IVendorAddress | NewVendorAddress {
    return form.getRawValue() as IVendorAddress | NewVendorAddress;
  }

  resetForm(form: VendorAddressFormGroup, vendorAddress: VendorAddressFormGroupInput): void {
    const vendorAddressRawValue = { ...this.getFormDefaults(), ...vendorAddress };
    form.reset(
      {
        ...vendorAddressRawValue,
        id: { value: vendorAddressRawValue.id, disabled: true },
      } as any /* cast to workaround https://github.com/angular/angular/issues/46458 */
    );
  }

  private getFormDefaults(): VendorAddressFormDefaults {
    return {
      id: null,
      isDefault: false,
    };
  }
}
