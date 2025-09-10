import { Injectable } from '@angular/core';
import { FormGroup, FormControl, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';
import { DATE_TIME_FORMAT } from 'app/config/input.constants';
import { IVendor, NewVendor } from '../vendor.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IVendor for edit and NewVendorFormGroupInput for create.
 */
type VendorFormGroupInput = IVendor | PartialWithRequiredKeyOf<NewVendor>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends IVendor | NewVendor> = Omit<T, 'verificationDate' | 'joinedDate' | 'lastActiveDate'> & {
  verificationDate?: string | null;
  joinedDate?: string | null;
  lastActiveDate?: string | null;
};

type VendorFormRawValue = FormValueOf<IVendor>;

type NewVendorFormRawValue = FormValueOf<NewVendor>;

type VendorFormDefaults = Pick<NewVendor, 'id' | 'isActive' | 'isVerified' | 'verificationDate' | 'joinedDate' | 'lastActiveDate'>;

type VendorFormGroupContent = {
  id: FormControl<VendorFormRawValue['id'] | NewVendor['id']>;
  name: FormControl<VendorFormRawValue['name']>;
  companyName: FormControl<VendorFormRawValue['companyName']>;
  email: FormControl<VendorFormRawValue['email']>;
  phone: FormControl<VendorFormRawValue['phone']>;
  website: FormControl<VendorFormRawValue['website']>;
  description: FormControl<VendorFormRawValue['description']>;
  logo: FormControl<VendorFormRawValue['logo']>;
  rating: FormControl<VendorFormRawValue['rating']>;
  isActive: FormControl<VendorFormRawValue['isActive']>;
  isVerified: FormControl<VendorFormRawValue['isVerified']>;
  verificationDate: FormControl<VendorFormRawValue['verificationDate']>;
  commissionRate: FormControl<VendorFormRawValue['commissionRate']>;
  businessType: FormControl<VendorFormRawValue['businessType']>;
  taxNumber: FormControl<VendorFormRawValue['taxNumber']>;
  businessLicense: FormControl<VendorFormRawValue['businessLicense']>;
  bankAccountDetails: FormControl<VendorFormRawValue['bankAccountDetails']>;
  joinedDate: FormControl<VendorFormRawValue['joinedDate']>;
  lastActiveDate: FormControl<VendorFormRawValue['lastActiveDate']>;
};

export type VendorFormGroup = FormGroup<VendorFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class VendorFormService {
  createVendorFormGroup(vendor: VendorFormGroupInput = { id: null }): VendorFormGroup {
    const vendorRawValue = this.convertVendorToVendorRawValue({
      ...this.getFormDefaults(),
      ...vendor,
    });
    return new FormGroup<VendorFormGroupContent>({
      id: new FormControl(
        { value: vendorRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        }
      ),
      name: new FormControl(vendorRawValue.name, {
        validators: [Validators.required, Validators.maxLength(200)],
      }),
      companyName: new FormControl(vendorRawValue.companyName, {
        validators: [Validators.maxLength(200)],
      }),
      email: new FormControl(vendorRawValue.email, {
        validators: [Validators.required, Validators.maxLength(255)],
      }),
      phone: new FormControl(vendorRawValue.phone, {
        validators: [Validators.required],
      }),
      website: new FormControl(vendorRawValue.website),
      description: new FormControl(vendorRawValue.description),
      logo: new FormControl(vendorRawValue.logo),
      rating: new FormControl(vendorRawValue.rating, {
        validators: [Validators.min(0), Validators.max(5)],
      }),
      isActive: new FormControl(vendorRawValue.isActive, {
        validators: [Validators.required],
      }),
      isVerified: new FormControl(vendorRawValue.isVerified),
      verificationDate: new FormControl(vendorRawValue.verificationDate),
      commissionRate: new FormControl(vendorRawValue.commissionRate, {
        validators: [Validators.min(0), Validators.max(100)],
      }),
      businessType: new FormControl(vendorRawValue.businessType),
      taxNumber: new FormControl(vendorRawValue.taxNumber, {
        validators: [Validators.maxLength(50)],
      }),
      businessLicense: new FormControl(vendorRawValue.businessLicense, {
        validators: [Validators.maxLength(100)],
      }),
      bankAccountDetails: new FormControl(vendorRawValue.bankAccountDetails),
      joinedDate: new FormControl(vendorRawValue.joinedDate),
      lastActiveDate: new FormControl(vendorRawValue.lastActiveDate),
    });
  }

  getVendor(form: VendorFormGroup): IVendor | NewVendor {
    return this.convertVendorRawValueToVendor(form.getRawValue() as VendorFormRawValue | NewVendorFormRawValue);
  }

  resetForm(form: VendorFormGroup, vendor: VendorFormGroupInput): void {
    const vendorRawValue = this.convertVendorToVendorRawValue({ ...this.getFormDefaults(), ...vendor });
    form.reset(
      {
        ...vendorRawValue,
        id: { value: vendorRawValue.id, disabled: true },
      } as any /* cast to workaround https://github.com/angular/angular/issues/46458 */
    );
  }

  private getFormDefaults(): VendorFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      isActive: false,
      isVerified: false,
      verificationDate: currentTime,
      joinedDate: currentTime,
      lastActiveDate: currentTime,
    };
  }

  private convertVendorRawValueToVendor(rawVendor: VendorFormRawValue | NewVendorFormRawValue): IVendor | NewVendor {
    return {
      ...rawVendor,
      verificationDate: dayjs(rawVendor.verificationDate, DATE_TIME_FORMAT),
      joinedDate: dayjs(rawVendor.joinedDate, DATE_TIME_FORMAT),
      lastActiveDate: dayjs(rawVendor.lastActiveDate, DATE_TIME_FORMAT),
    };
  }

  private convertVendorToVendorRawValue(
    vendor: IVendor | (Partial<NewVendor> & VendorFormDefaults)
  ): VendorFormRawValue | PartialWithRequiredKeyOf<NewVendorFormRawValue> {
    return {
      ...vendor,
      verificationDate: vendor.verificationDate ? vendor.verificationDate.format(DATE_TIME_FORMAT) : undefined,
      joinedDate: vendor.joinedDate ? vendor.joinedDate.format(DATE_TIME_FORMAT) : undefined,
      lastActiveDate: vendor.lastActiveDate ? vendor.lastActiveDate.format(DATE_TIME_FORMAT) : undefined,
    };
  }
}
