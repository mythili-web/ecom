import { Injectable } from '@angular/core';
import { FormGroup, FormControl, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';
import { DATE_TIME_FORMAT } from 'app/config/input.constants';
import { IShippingMethod, NewShippingMethod } from '../shipping-method.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IShippingMethod for edit and NewShippingMethodFormGroupInput for create.
 */
type ShippingMethodFormGroupInput = IShippingMethod | PartialWithRequiredKeyOf<NewShippingMethod>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends IShippingMethod | NewShippingMethod> = Omit<T, 'createdAt' | 'updatedAt'> & {
  createdAt?: string | null;
  updatedAt?: string | null;
};

type ShippingMethodFormRawValue = FormValueOf<IShippingMethod>;

type NewShippingMethodFormRawValue = FormValueOf<NewShippingMethod>;

type ShippingMethodFormDefaults = Pick<
  NewShippingMethod,
  | 'id'
  | 'trackingRequired'
  | 'signatureRequired'
  | 'insuranceAvailable'
  | 'isActive'
  | 'isDefault'
  | 'availableForCod'
  | 'createdAt'
  | 'updatedAt'
>;

type ShippingMethodFormGroupContent = {
  id: FormControl<ShippingMethodFormRawValue['id'] | NewShippingMethod['id']>;
  name: FormControl<ShippingMethodFormRawValue['name']>;
  code: FormControl<ShippingMethodFormRawValue['code']>;
  description: FormControl<ShippingMethodFormRawValue['description']>;
  carrier: FormControl<ShippingMethodFormRawValue['carrier']>;
  deliveryTime: FormControl<ShippingMethodFormRawValue['deliveryTime']>;
  trackingRequired: FormControl<ShippingMethodFormRawValue['trackingRequired']>;
  signatureRequired: FormControl<ShippingMethodFormRawValue['signatureRequired']>;
  insuranceAvailable: FormControl<ShippingMethodFormRawValue['insuranceAvailable']>;
  isActive: FormControl<ShippingMethodFormRawValue['isActive']>;
  sortOrder: FormControl<ShippingMethodFormRawValue['sortOrder']>;
  estimatedMinDays: FormControl<ShippingMethodFormRawValue['estimatedMinDays']>;
  estimatedMaxDays: FormControl<ShippingMethodFormRawValue['estimatedMaxDays']>;
  isDefault: FormControl<ShippingMethodFormRawValue['isDefault']>;
  availableForCod: FormControl<ShippingMethodFormRawValue['availableForCod']>;
  maxWeight: FormControl<ShippingMethodFormRawValue['maxWeight']>;
  maxDimensions: FormControl<ShippingMethodFormRawValue['maxDimensions']>;
  serviceLevel: FormControl<ShippingMethodFormRawValue['serviceLevel']>;
  createdAt: FormControl<ShippingMethodFormRawValue['createdAt']>;
  updatedAt: FormControl<ShippingMethodFormRawValue['updatedAt']>;
  country: FormControl<ShippingMethodFormRawValue['country']>;
};

export type ShippingMethodFormGroup = FormGroup<ShippingMethodFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class ShippingMethodFormService {
  createShippingMethodFormGroup(shippingMethod: ShippingMethodFormGroupInput = { id: null }): ShippingMethodFormGroup {
    const shippingMethodRawValue = this.convertShippingMethodToShippingMethodRawValue({
      ...this.getFormDefaults(),
      ...shippingMethod,
    });
    return new FormGroup<ShippingMethodFormGroupContent>({
      id: new FormControl(
        { value: shippingMethodRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        }
      ),
      name: new FormControl(shippingMethodRawValue.name, {
        validators: [Validators.required, Validators.maxLength(100)],
      }),
      code: new FormControl(shippingMethodRawValue.code, {
        validators: [Validators.required, Validators.maxLength(20)],
      }),
      description: new FormControl(shippingMethodRawValue.description, {
        validators: [Validators.maxLength(500)],
      }),
      carrier: new FormControl(shippingMethodRawValue.carrier, {
        validators: [Validators.maxLength(100)],
      }),
      deliveryTime: new FormControl(shippingMethodRawValue.deliveryTime, {
        validators: [Validators.maxLength(50)],
      }),
      trackingRequired: new FormControl(shippingMethodRawValue.trackingRequired),
      signatureRequired: new FormControl(shippingMethodRawValue.signatureRequired),
      insuranceAvailable: new FormControl(shippingMethodRawValue.insuranceAvailable),
      isActive: new FormControl(shippingMethodRawValue.isActive, {
        validators: [Validators.required],
      }),
      sortOrder: new FormControl(shippingMethodRawValue.sortOrder),
      estimatedMinDays: new FormControl(shippingMethodRawValue.estimatedMinDays, {
        validators: [Validators.min(1)],
      }),
      estimatedMaxDays: new FormControl(shippingMethodRawValue.estimatedMaxDays, {
        validators: [Validators.min(1)],
      }),
      isDefault: new FormControl(shippingMethodRawValue.isDefault),
      availableForCod: new FormControl(shippingMethodRawValue.availableForCod),
      maxWeight: new FormControl(shippingMethodRawValue.maxWeight, {
        validators: [Validators.min(0)],
      }),
      maxDimensions: new FormControl(shippingMethodRawValue.maxDimensions, {
        validators: [Validators.maxLength(100)],
      }),
      serviceLevel: new FormControl(shippingMethodRawValue.serviceLevel, {
        validators: [Validators.required],
      }),
      createdAt: new FormControl(shippingMethodRawValue.createdAt),
      updatedAt: new FormControl(shippingMethodRawValue.updatedAt),
      country: new FormControl(shippingMethodRawValue.country),
    });
  }

  getShippingMethod(form: ShippingMethodFormGroup): IShippingMethod | NewShippingMethod {
    return this.convertShippingMethodRawValueToShippingMethod(
      form.getRawValue() as ShippingMethodFormRawValue | NewShippingMethodFormRawValue
    );
  }

  resetForm(form: ShippingMethodFormGroup, shippingMethod: ShippingMethodFormGroupInput): void {
    const shippingMethodRawValue = this.convertShippingMethodToShippingMethodRawValue({ ...this.getFormDefaults(), ...shippingMethod });
    form.reset(
      {
        ...shippingMethodRawValue,
        id: { value: shippingMethodRawValue.id, disabled: true },
      } as any /* cast to workaround https://github.com/angular/angular/issues/46458 */
    );
  }

  private getFormDefaults(): ShippingMethodFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      trackingRequired: false,
      signatureRequired: false,
      insuranceAvailable: false,
      isActive: false,
      isDefault: false,
      availableForCod: false,
      createdAt: currentTime,
      updatedAt: currentTime,
    };
  }

  private convertShippingMethodRawValueToShippingMethod(
    rawShippingMethod: ShippingMethodFormRawValue | NewShippingMethodFormRawValue
  ): IShippingMethod | NewShippingMethod {
    return {
      ...rawShippingMethod,
      createdAt: dayjs(rawShippingMethod.createdAt, DATE_TIME_FORMAT),
      updatedAt: dayjs(rawShippingMethod.updatedAt, DATE_TIME_FORMAT),
    };
  }

  private convertShippingMethodToShippingMethodRawValue(
    shippingMethod: IShippingMethod | (Partial<NewShippingMethod> & ShippingMethodFormDefaults)
  ): ShippingMethodFormRawValue | PartialWithRequiredKeyOf<NewShippingMethodFormRawValue> {
    return {
      ...shippingMethod,
      createdAt: shippingMethod.createdAt ? shippingMethod.createdAt.format(DATE_TIME_FORMAT) : undefined,
      updatedAt: shippingMethod.updatedAt ? shippingMethod.updatedAt.format(DATE_TIME_FORMAT) : undefined,
    };
  }
}
