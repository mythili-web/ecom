import { Injectable } from '@angular/core';
import { FormGroup, FormControl, Validators } from '@angular/forms';

import { IRegionalPaymentMethod, NewRegionalPaymentMethod } from '../regional-payment-method.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IRegionalPaymentMethod for edit and NewRegionalPaymentMethodFormGroupInput for create.
 */
type RegionalPaymentMethodFormGroupInput = IRegionalPaymentMethod | PartialWithRequiredKeyOf<NewRegionalPaymentMethod>;

type RegionalPaymentMethodFormDefaults = Pick<
  NewRegionalPaymentMethod,
  'id' | 'isActive' | 'isDefault' | 'isPopular' | 'kycRequired' | 'taxApplicable'
>;

type RegionalPaymentMethodFormGroupContent = {
  id: FormControl<IRegionalPaymentMethod['id'] | NewRegionalPaymentMethod['id']>;
  isActive: FormControl<IRegionalPaymentMethod['isActive']>;
  isDefault: FormControl<IRegionalPaymentMethod['isDefault']>;
  isPopular: FormControl<IRegionalPaymentMethod['isPopular']>;
  displayOrder: FormControl<IRegionalPaymentMethod['displayOrder']>;
  localName: FormControl<IRegionalPaymentMethod['localName']>;
  localDescription: FormControl<IRegionalPaymentMethod['localDescription']>;
  minimumAmount: FormControl<IRegionalPaymentMethod['minimumAmount']>;
  maximumAmount: FormControl<IRegionalPaymentMethod['maximumAmount']>;
  dailyLimit: FormControl<IRegionalPaymentMethod['dailyLimit']>;
  monthlyLimit: FormControl<IRegionalPaymentMethod['monthlyLimit']>;
  fees: FormControl<IRegionalPaymentMethod['fees']>;
  promotionalOffer: FormControl<IRegionalPaymentMethod['promotionalOffer']>;
  complianceNotes: FormControl<IRegionalPaymentMethod['complianceNotes']>;
  kycRequired: FormControl<IRegionalPaymentMethod['kycRequired']>;
  taxApplicable: FormControl<IRegionalPaymentMethod['taxApplicable']>;
  holidayRestrictions: FormControl<IRegionalPaymentMethod['holidayRestrictions']>;
  country: FormControl<IRegionalPaymentMethod['country']>;
  state: FormControl<IRegionalPaymentMethod['state']>;
  city: FormControl<IRegionalPaymentMethod['city']>;
  paymentMethodType: FormControl<IRegionalPaymentMethod['paymentMethodType']>;
  gateway: FormControl<IRegionalPaymentMethod['gateway']>;
};

export type RegionalPaymentMethodFormGroup = FormGroup<RegionalPaymentMethodFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class RegionalPaymentMethodFormService {
  createRegionalPaymentMethodFormGroup(
    regionalPaymentMethod: RegionalPaymentMethodFormGroupInput = { id: null }
  ): RegionalPaymentMethodFormGroup {
    const regionalPaymentMethodRawValue = {
      ...this.getFormDefaults(),
      ...regionalPaymentMethod,
    };
    return new FormGroup<RegionalPaymentMethodFormGroupContent>({
      id: new FormControl(
        { value: regionalPaymentMethodRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        }
      ),
      isActive: new FormControl(regionalPaymentMethodRawValue.isActive, {
        validators: [Validators.required],
      }),
      isDefault: new FormControl(regionalPaymentMethodRawValue.isDefault),
      isPopular: new FormControl(regionalPaymentMethodRawValue.isPopular),
      displayOrder: new FormControl(regionalPaymentMethodRawValue.displayOrder, {
        validators: [Validators.min(1)],
      }),
      localName: new FormControl(regionalPaymentMethodRawValue.localName, {
        validators: [Validators.maxLength(100)],
      }),
      localDescription: new FormControl(regionalPaymentMethodRawValue.localDescription, {
        validators: [Validators.maxLength(500)],
      }),
      minimumAmount: new FormControl(regionalPaymentMethodRawValue.minimumAmount, {
        validators: [Validators.min(0)],
      }),
      maximumAmount: new FormControl(regionalPaymentMethodRawValue.maximumAmount, {
        validators: [Validators.min(0)],
      }),
      dailyLimit: new FormControl(regionalPaymentMethodRawValue.dailyLimit, {
        validators: [Validators.min(0)],
      }),
      monthlyLimit: new FormControl(regionalPaymentMethodRawValue.monthlyLimit, {
        validators: [Validators.min(0)],
      }),
      fees: new FormControl(regionalPaymentMethodRawValue.fees),
      promotionalOffer: new FormControl(regionalPaymentMethodRawValue.promotionalOffer, {
        validators: [Validators.maxLength(500)],
      }),
      complianceNotes: new FormControl(regionalPaymentMethodRawValue.complianceNotes, {
        validators: [Validators.maxLength(1000)],
      }),
      kycRequired: new FormControl(regionalPaymentMethodRawValue.kycRequired),
      taxApplicable: new FormControl(regionalPaymentMethodRawValue.taxApplicable),
      holidayRestrictions: new FormControl(regionalPaymentMethodRawValue.holidayRestrictions),
      country: new FormControl(regionalPaymentMethodRawValue.country),
      state: new FormControl(regionalPaymentMethodRawValue.state),
      city: new FormControl(regionalPaymentMethodRawValue.city),
      paymentMethodType: new FormControl(regionalPaymentMethodRawValue.paymentMethodType),
      gateway: new FormControl(regionalPaymentMethodRawValue.gateway),
    });
  }

  getRegionalPaymentMethod(form: RegionalPaymentMethodFormGroup): IRegionalPaymentMethod | NewRegionalPaymentMethod {
    return form.getRawValue() as IRegionalPaymentMethod | NewRegionalPaymentMethod;
  }

  resetForm(form: RegionalPaymentMethodFormGroup, regionalPaymentMethod: RegionalPaymentMethodFormGroupInput): void {
    const regionalPaymentMethodRawValue = { ...this.getFormDefaults(), ...regionalPaymentMethod };
    form.reset(
      {
        ...regionalPaymentMethodRawValue,
        id: { value: regionalPaymentMethodRawValue.id, disabled: true },
      } as any /* cast to workaround https://github.com/angular/angular/issues/46458 */
    );
  }

  private getFormDefaults(): RegionalPaymentMethodFormDefaults {
    return {
      id: null,
      isActive: false,
      isDefault: false,
      isPopular: false,
      kycRequired: false,
      taxApplicable: false,
    };
  }
}
