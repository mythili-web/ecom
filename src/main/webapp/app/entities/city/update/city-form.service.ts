import { Injectable } from '@angular/core';
import { FormGroup, FormControl, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';
import { DATE_TIME_FORMAT } from 'app/config/input.constants';
import { ICity, NewCity } from '../city.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts ICity for edit and NewCityFormGroupInput for create.
 */
type CityFormGroupInput = ICity | PartialWithRequiredKeyOf<NewCity>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends ICity | NewCity> = Omit<T, 'createdDate' | 'modifiedDate'> & {
  createdDate?: string | null;
  modifiedDate?: string | null;
};

type CityFormRawValue = FormValueOf<ICity>;

type NewCityFormRawValue = FormValueOf<NewCity>;

type CityFormDefaults = Pick<NewCity, 'id' | 'isActive' | 'deliveryAvailable' | 'codAvailable' | 'createdDate' | 'modifiedDate'>;

type CityFormGroupContent = {
  id: FormControl<CityFormRawValue['id'] | NewCity['id']>;
  name: FormControl<CityFormRawValue['name']>;
  code: FormControl<CityFormRawValue['code']>;
  isActive: FormControl<CityFormRawValue['isActive']>;
  deliveryAvailable: FormControl<CityFormRawValue['deliveryAvailable']>;
  codAvailable: FormControl<CityFormRawValue['codAvailable']>;
  createdDate: FormControl<CityFormRawValue['createdDate']>;
  modifiedDate: FormControl<CityFormRawValue['modifiedDate']>;
  createdBy: FormControl<CityFormRawValue['createdBy']>;
  modifiedBy: FormControl<CityFormRawValue['modifiedBy']>;
  state: FormControl<CityFormRawValue['state']>;
};

export type CityFormGroup = FormGroup<CityFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class CityFormService {
  createCityFormGroup(city: CityFormGroupInput = { id: null }): CityFormGroup {
    const cityRawValue = this.convertCityToCityRawValue({
      ...this.getFormDefaults(),
      ...city,
    });
    return new FormGroup<CityFormGroupContent>({
      id: new FormControl(
        { value: cityRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        }
      ),
      name: new FormControl(cityRawValue.name, {
        validators: [Validators.required, Validators.maxLength(100)],
      }),
      code: new FormControl(cityRawValue.code, {
        validators: [Validators.maxLength(10)],
      }),
      isActive: new FormControl(cityRawValue.isActive, {
        validators: [Validators.required],
      }),
      deliveryAvailable: new FormControl(cityRawValue.deliveryAvailable),
      codAvailable: new FormControl(cityRawValue.codAvailable),
      createdDate: new FormControl(cityRawValue.createdDate, {
        validators: [Validators.required],
      }),
      modifiedDate: new FormControl(cityRawValue.modifiedDate),
      createdBy: new FormControl(cityRawValue.createdBy, {
        validators: [Validators.required],
      }),
      modifiedBy: new FormControl(cityRawValue.modifiedBy),
      state: new FormControl(cityRawValue.state),
    });
  }

  getCity(form: CityFormGroup): ICity | NewCity {
    return this.convertCityRawValueToCity(form.getRawValue() as CityFormRawValue | NewCityFormRawValue);
  }

  resetForm(form: CityFormGroup, city: CityFormGroupInput): void {
    const cityRawValue = this.convertCityToCityRawValue({ ...this.getFormDefaults(), ...city });
    form.reset(
      {
        ...cityRawValue,
        id: { value: cityRawValue.id, disabled: true },
      } as any /* cast to workaround https://github.com/angular/angular/issues/46458 */
    );
  }

  private getFormDefaults(): CityFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      isActive: false,
      deliveryAvailable: false,
      codAvailable: false,
      createdDate: currentTime,
      modifiedDate: currentTime,
    };
  }

  private convertCityRawValueToCity(rawCity: CityFormRawValue | NewCityFormRawValue): ICity | NewCity {
    return {
      ...rawCity,
      createdDate: dayjs(rawCity.createdDate, DATE_TIME_FORMAT),
      modifiedDate: dayjs(rawCity.modifiedDate, DATE_TIME_FORMAT),
    };
  }

  private convertCityToCityRawValue(
    city: ICity | (Partial<NewCity> & CityFormDefaults)
  ): CityFormRawValue | PartialWithRequiredKeyOf<NewCityFormRawValue> {
    return {
      ...city,
      createdDate: city.createdDate ? city.createdDate.format(DATE_TIME_FORMAT) : undefined,
      modifiedDate: city.modifiedDate ? city.modifiedDate.format(DATE_TIME_FORMAT) : undefined,
    };
  }
}
