import { Injectable } from '@angular/core';
import { FormGroup, FormControl, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';
import { DATE_TIME_FORMAT } from 'app/config/input.constants';
import { ICountry, NewCountry } from '../country.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts ICountry for edit and NewCountryFormGroupInput for create.
 */
type CountryFormGroupInput = ICountry | PartialWithRequiredKeyOf<NewCountry>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends ICountry | NewCountry> = Omit<T, 'createdDate' | 'modifiedDate'> & {
  createdDate?: string | null;
  modifiedDate?: string | null;
};

type CountryFormRawValue = FormValueOf<ICountry>;

type NewCountryFormRawValue = FormValueOf<NewCountry>;

type CountryFormDefaults = Pick<
  NewCountry,
  'id' | 'isActive' | 'requirePhoneVerification' | 'requireEmailVerification' | 'allowSocialLogin' | 'createdDate' | 'modifiedDate'
>;

type CountryFormGroupContent = {
  id: FormControl<CountryFormRawValue['id'] | NewCountry['id']>;
  name: FormControl<CountryFormRawValue['name']>;
  code: FormControl<CountryFormRawValue['code']>;
  phoneCode: FormControl<CountryFormRawValue['phoneCode']>;
  currency: FormControl<CountryFormRawValue['currency']>;
  timezone: FormControl<CountryFormRawValue['timezone']>;
  dateFormat: FormControl<CountryFormRawValue['dateFormat']>;
  isActive: FormControl<CountryFormRawValue['isActive']>;
  supportedPaymentGateways: FormControl<CountryFormRawValue['supportedPaymentGateways']>;
  supportedLanguages: FormControl<CountryFormRawValue['supportedLanguages']>;
  taxRate: FormControl<CountryFormRawValue['taxRate']>;
  primaryAuthMethod: FormControl<CountryFormRawValue['primaryAuthMethod']>;
  secondaryAuthMethod: FormControl<CountryFormRawValue['secondaryAuthMethod']>;
  phoneNumberFormat: FormControl<CountryFormRawValue['phoneNumberFormat']>;
  requirePhoneVerification: FormControl<CountryFormRawValue['requirePhoneVerification']>;
  requireEmailVerification: FormControl<CountryFormRawValue['requireEmailVerification']>;
  allowSocialLogin: FormControl<CountryFormRawValue['allowSocialLogin']>;
  supportedSocialProviders: FormControl<CountryFormRawValue['supportedSocialProviders']>;
  otpLength: FormControl<CountryFormRawValue['otpLength']>;
  otpExpiryMinutes: FormControl<CountryFormRawValue['otpExpiryMinutes']>;
  createdDate: FormControl<CountryFormRawValue['createdDate']>;
  modifiedDate: FormControl<CountryFormRawValue['modifiedDate']>;
  createdBy: FormControl<CountryFormRawValue['createdBy']>;
  modifiedBy: FormControl<CountryFormRawValue['modifiedBy']>;
};

export type CountryFormGroup = FormGroup<CountryFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class CountryFormService {
  createCountryFormGroup(country: CountryFormGroupInput = { id: null }): CountryFormGroup {
    const countryRawValue = this.convertCountryToCountryRawValue({
      ...this.getFormDefaults(),
      ...country,
    });
    return new FormGroup<CountryFormGroupContent>({
      id: new FormControl(
        { value: countryRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        }
      ),
      name: new FormControl(countryRawValue.name, {
        validators: [Validators.required, Validators.maxLength(100)],
      }),
      code: new FormControl(countryRawValue.code, {
        validators: [Validators.required, Validators.maxLength(3)],
      }),
      phoneCode: new FormControl(countryRawValue.phoneCode, {
        validators: [Validators.required, Validators.maxLength(5)],
      }),
      currency: new FormControl(countryRawValue.currency, {
        validators: [Validators.required, Validators.maxLength(3)],
      }),
      timezone: new FormControl(countryRawValue.timezone, {
        validators: [Validators.required],
      }),
      dateFormat: new FormControl(countryRawValue.dateFormat, {
        validators: [Validators.required],
      }),
      isActive: new FormControl(countryRawValue.isActive, {
        validators: [Validators.required],
      }),
      supportedPaymentGateways: new FormControl(countryRawValue.supportedPaymentGateways),
      supportedLanguages: new FormControl(countryRawValue.supportedLanguages),
      taxRate: new FormControl(countryRawValue.taxRate),
      primaryAuthMethod: new FormControl(countryRawValue.primaryAuthMethod, {
        validators: [Validators.required],
      }),
      secondaryAuthMethod: new FormControl(countryRawValue.secondaryAuthMethod),
      phoneNumberFormat: new FormControl(countryRawValue.phoneNumberFormat, {
        validators: [Validators.maxLength(50)],
      }),
      requirePhoneVerification: new FormControl(countryRawValue.requirePhoneVerification, {
        validators: [Validators.required],
      }),
      requireEmailVerification: new FormControl(countryRawValue.requireEmailVerification, {
        validators: [Validators.required],
      }),
      allowSocialLogin: new FormControl(countryRawValue.allowSocialLogin, {
        validators: [Validators.required],
      }),
      supportedSocialProviders: new FormControl(countryRawValue.supportedSocialProviders),
      otpLength: new FormControl(countryRawValue.otpLength, {
        validators: [Validators.min(4), Validators.max(8)],
      }),
      otpExpiryMinutes: new FormControl(countryRawValue.otpExpiryMinutes, {
        validators: [Validators.min(1), Validators.max(30)],
      }),
      createdDate: new FormControl(countryRawValue.createdDate, {
        validators: [Validators.required],
      }),
      modifiedDate: new FormControl(countryRawValue.modifiedDate),
      createdBy: new FormControl(countryRawValue.createdBy, {
        validators: [Validators.required],
      }),
      modifiedBy: new FormControl(countryRawValue.modifiedBy),
    });
  }

  getCountry(form: CountryFormGroup): ICountry | NewCountry {
    return this.convertCountryRawValueToCountry(form.getRawValue() as CountryFormRawValue | NewCountryFormRawValue);
  }

  resetForm(form: CountryFormGroup, country: CountryFormGroupInput): void {
    const countryRawValue = this.convertCountryToCountryRawValue({ ...this.getFormDefaults(), ...country });
    form.reset(
      {
        ...countryRawValue,
        id: { value: countryRawValue.id, disabled: true },
      } as any /* cast to workaround https://github.com/angular/angular/issues/46458 */
    );
  }

  private getFormDefaults(): CountryFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      isActive: false,
      requirePhoneVerification: false,
      requireEmailVerification: false,
      allowSocialLogin: false,
      createdDate: currentTime,
      modifiedDate: currentTime,
    };
  }

  private convertCountryRawValueToCountry(rawCountry: CountryFormRawValue | NewCountryFormRawValue): ICountry | NewCountry {
    return {
      ...rawCountry,
      createdDate: dayjs(rawCountry.createdDate, DATE_TIME_FORMAT),
      modifiedDate: dayjs(rawCountry.modifiedDate, DATE_TIME_FORMAT),
    };
  }

  private convertCountryToCountryRawValue(
    country: ICountry | (Partial<NewCountry> & CountryFormDefaults)
  ): CountryFormRawValue | PartialWithRequiredKeyOf<NewCountryFormRawValue> {
    return {
      ...country,
      createdDate: country.createdDate ? country.createdDate.format(DATE_TIME_FORMAT) : undefined,
      modifiedDate: country.modifiedDate ? country.modifiedDate.format(DATE_TIME_FORMAT) : undefined,
    };
  }
}
