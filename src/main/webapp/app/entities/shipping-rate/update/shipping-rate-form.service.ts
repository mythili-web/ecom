import { Injectable } from '@angular/core';
import { FormGroup, FormControl, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';
import { DATE_TIME_FORMAT } from 'app/config/input.constants';
import { IShippingRate, NewShippingRate } from '../shipping-rate.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IShippingRate for edit and NewShippingRateFormGroupInput for create.
 */
type ShippingRateFormGroupInput = IShippingRate | PartialWithRequiredKeyOf<NewShippingRate>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends IShippingRate | NewShippingRate> = Omit<T, 'createdAt'> & {
  createdAt?: string | null;
};

type ShippingRateFormRawValue = FormValueOf<IShippingRate>;

type NewShippingRateFormRawValue = FormValueOf<NewShippingRate>;

type ShippingRateFormDefaults = Pick<NewShippingRate, 'id' | 'isActive' | 'createdAt'>;

type ShippingRateFormGroupContent = {
  id: FormControl<ShippingRateFormRawValue['id'] | NewShippingRate['id']>;
  minWeight: FormControl<ShippingRateFormRawValue['minWeight']>;
  maxWeight: FormControl<ShippingRateFormRawValue['maxWeight']>;
  minOrderValue: FormControl<ShippingRateFormRawValue['minOrderValue']>;
  maxOrderValue: FormControl<ShippingRateFormRawValue['maxOrderValue']>;
  rate: FormControl<ShippingRateFormRawValue['rate']>;
  freeShippingThreshold: FormControl<ShippingRateFormRawValue['freeShippingThreshold']>;
  additionalItemRate: FormControl<ShippingRateFormRawValue['additionalItemRate']>;
  handlingFee: FormControl<ShippingRateFormRawValue['handlingFee']>;
  fuelSurcharge: FormControl<ShippingRateFormRawValue['fuelSurcharge']>;
  isActive: FormControl<ShippingRateFormRawValue['isActive']>;
  priority: FormControl<ShippingRateFormRawValue['priority']>;
  conditions: FormControl<ShippingRateFormRawValue['conditions']>;
  validFrom: FormControl<ShippingRateFormRawValue['validFrom']>;
  validUntil: FormControl<ShippingRateFormRawValue['validUntil']>;
  createdAt: FormControl<ShippingRateFormRawValue['createdAt']>;
  country: FormControl<ShippingRateFormRawValue['country']>;
  state: FormControl<ShippingRateFormRawValue['state']>;
  city: FormControl<ShippingRateFormRawValue['city']>;
  shippingMethod: FormControl<ShippingRateFormRawValue['shippingMethod']>;
};

export type ShippingRateFormGroup = FormGroup<ShippingRateFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class ShippingRateFormService {
  createShippingRateFormGroup(shippingRate: ShippingRateFormGroupInput = { id: null }): ShippingRateFormGroup {
    const shippingRateRawValue = this.convertShippingRateToShippingRateRawValue({
      ...this.getFormDefaults(),
      ...shippingRate,
    });
    return new FormGroup<ShippingRateFormGroupContent>({
      id: new FormControl(
        { value: shippingRateRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        }
      ),
      minWeight: new FormControl(shippingRateRawValue.minWeight, {
        validators: [Validators.min(0)],
      }),
      maxWeight: new FormControl(shippingRateRawValue.maxWeight, {
        validators: [Validators.min(0)],
      }),
      minOrderValue: new FormControl(shippingRateRawValue.minOrderValue, {
        validators: [Validators.min(0)],
      }),
      maxOrderValue: new FormControl(shippingRateRawValue.maxOrderValue),
      rate: new FormControl(shippingRateRawValue.rate, {
        validators: [Validators.required, Validators.min(0)],
      }),
      freeShippingThreshold: new FormControl(shippingRateRawValue.freeShippingThreshold, {
        validators: [Validators.min(0)],
      }),
      additionalItemRate: new FormControl(shippingRateRawValue.additionalItemRate, {
        validators: [Validators.min(0)],
      }),
      handlingFee: new FormControl(shippingRateRawValue.handlingFee, {
        validators: [Validators.min(0)],
      }),
      fuelSurcharge: new FormControl(shippingRateRawValue.fuelSurcharge, {
        validators: [Validators.min(0), Validators.max(100)],
      }),
      isActive: new FormControl(shippingRateRawValue.isActive, {
        validators: [Validators.required],
      }),
      priority: new FormControl(shippingRateRawValue.priority),
      conditions: new FormControl(shippingRateRawValue.conditions),
      validFrom: new FormControl(shippingRateRawValue.validFrom),
      validUntil: new FormControl(shippingRateRawValue.validUntil),
      createdAt: new FormControl(shippingRateRawValue.createdAt),
      country: new FormControl(shippingRateRawValue.country),
      state: new FormControl(shippingRateRawValue.state),
      city: new FormControl(shippingRateRawValue.city),
      shippingMethod: new FormControl(shippingRateRawValue.shippingMethod),
    });
  }

  getShippingRate(form: ShippingRateFormGroup): IShippingRate | NewShippingRate {
    return this.convertShippingRateRawValueToShippingRate(form.getRawValue() as ShippingRateFormRawValue | NewShippingRateFormRawValue);
  }

  resetForm(form: ShippingRateFormGroup, shippingRate: ShippingRateFormGroupInput): void {
    const shippingRateRawValue = this.convertShippingRateToShippingRateRawValue({ ...this.getFormDefaults(), ...shippingRate });
    form.reset(
      {
        ...shippingRateRawValue,
        id: { value: shippingRateRawValue.id, disabled: true },
      } as any /* cast to workaround https://github.com/angular/angular/issues/46458 */
    );
  }

  private getFormDefaults(): ShippingRateFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      isActive: false,
      createdAt: currentTime,
    };
  }

  private convertShippingRateRawValueToShippingRate(
    rawShippingRate: ShippingRateFormRawValue | NewShippingRateFormRawValue
  ): IShippingRate | NewShippingRate {
    return {
      ...rawShippingRate,
      createdAt: dayjs(rawShippingRate.createdAt, DATE_TIME_FORMAT),
    };
  }

  private convertShippingRateToShippingRateRawValue(
    shippingRate: IShippingRate | (Partial<NewShippingRate> & ShippingRateFormDefaults)
  ): ShippingRateFormRawValue | PartialWithRequiredKeyOf<NewShippingRateFormRawValue> {
    return {
      ...shippingRate,
      createdAt: shippingRate.createdAt ? shippingRate.createdAt.format(DATE_TIME_FORMAT) : undefined,
    };
  }
}
