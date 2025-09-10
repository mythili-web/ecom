import { Injectable } from '@angular/core';
import { FormGroup, FormControl, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';
import { DATE_TIME_FORMAT } from 'app/config/input.constants';
import { IAppConfiguration, NewAppConfiguration } from '../app-configuration.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IAppConfiguration for edit and NewAppConfigurationFormGroupInput for create.
 */
type AppConfigurationFormGroupInput = IAppConfiguration | PartialWithRequiredKeyOf<NewAppConfiguration>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends IAppConfiguration | NewAppConfiguration> = Omit<T, 'createdDate' | 'modifiedDate'> & {
  createdDate?: string | null;
  modifiedDate?: string | null;
};

type AppConfigurationFormRawValue = FormValueOf<IAppConfiguration>;

type NewAppConfigurationFormRawValue = FormValueOf<NewAppConfiguration>;

type AppConfigurationFormDefaults = Pick<NewAppConfiguration, 'id' | 'isPublic' | 'createdDate' | 'modifiedDate'>;

type AppConfigurationFormGroupContent = {
  id: FormControl<AppConfigurationFormRawValue['id'] | NewAppConfiguration['id']>;
  key: FormControl<AppConfigurationFormRawValue['key']>;
  value: FormControl<AppConfigurationFormRawValue['value']>;
  description: FormControl<AppConfigurationFormRawValue['description']>;
  category: FormControl<AppConfigurationFormRawValue['category']>;
  isPublic: FormControl<AppConfigurationFormRawValue['isPublic']>;
  dataType: FormControl<AppConfigurationFormRawValue['dataType']>;
  validation: FormControl<AppConfigurationFormRawValue['validation']>;
  defaultValue: FormControl<AppConfigurationFormRawValue['defaultValue']>;
  createdDate: FormControl<AppConfigurationFormRawValue['createdDate']>;
  modifiedDate: FormControl<AppConfigurationFormRawValue['modifiedDate']>;
  createdBy: FormControl<AppConfigurationFormRawValue['createdBy']>;
  modifiedBy: FormControl<AppConfigurationFormRawValue['modifiedBy']>;
};

export type AppConfigurationFormGroup = FormGroup<AppConfigurationFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class AppConfigurationFormService {
  createAppConfigurationFormGroup(appConfiguration: AppConfigurationFormGroupInput = { id: null }): AppConfigurationFormGroup {
    const appConfigurationRawValue = this.convertAppConfigurationToAppConfigurationRawValue({
      ...this.getFormDefaults(),
      ...appConfiguration,
    });
    return new FormGroup<AppConfigurationFormGroupContent>({
      id: new FormControl(
        { value: appConfigurationRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        }
      ),
      key: new FormControl(appConfigurationRawValue.key, {
        validators: [Validators.required, Validators.maxLength(100)],
      }),
      value: new FormControl(appConfigurationRawValue.value, {
        validators: [Validators.required],
      }),
      description: new FormControl(appConfigurationRawValue.description, {
        validators: [Validators.maxLength(500)],
      }),
      category: new FormControl(appConfigurationRawValue.category, {
        validators: [Validators.maxLength(50)],
      }),
      isPublic: new FormControl(appConfigurationRawValue.isPublic),
      dataType: new FormControl(appConfigurationRawValue.dataType, {
        validators: [Validators.required],
      }),
      validation: new FormControl(appConfigurationRawValue.validation, {
        validators: [Validators.maxLength(500)],
      }),
      defaultValue: new FormControl(appConfigurationRawValue.defaultValue, {
        validators: [Validators.maxLength(1000)],
      }),
      createdDate: new FormControl(appConfigurationRawValue.createdDate, {
        validators: [Validators.required],
      }),
      modifiedDate: new FormControl(appConfigurationRawValue.modifiedDate),
      createdBy: new FormControl(appConfigurationRawValue.createdBy, {
        validators: [Validators.required],
      }),
      modifiedBy: new FormControl(appConfigurationRawValue.modifiedBy),
    });
  }

  getAppConfiguration(form: AppConfigurationFormGroup): IAppConfiguration | NewAppConfiguration {
    return this.convertAppConfigurationRawValueToAppConfiguration(
      form.getRawValue() as AppConfigurationFormRawValue | NewAppConfigurationFormRawValue
    );
  }

  resetForm(form: AppConfigurationFormGroup, appConfiguration: AppConfigurationFormGroupInput): void {
    const appConfigurationRawValue = this.convertAppConfigurationToAppConfigurationRawValue({
      ...this.getFormDefaults(),
      ...appConfiguration,
    });
    form.reset(
      {
        ...appConfigurationRawValue,
        id: { value: appConfigurationRawValue.id, disabled: true },
      } as any /* cast to workaround https://github.com/angular/angular/issues/46458 */
    );
  }

  private getFormDefaults(): AppConfigurationFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      isPublic: false,
      createdDate: currentTime,
      modifiedDate: currentTime,
    };
  }

  private convertAppConfigurationRawValueToAppConfiguration(
    rawAppConfiguration: AppConfigurationFormRawValue | NewAppConfigurationFormRawValue
  ): IAppConfiguration | NewAppConfiguration {
    return {
      ...rawAppConfiguration,
      createdDate: dayjs(rawAppConfiguration.createdDate, DATE_TIME_FORMAT),
      modifiedDate: dayjs(rawAppConfiguration.modifiedDate, DATE_TIME_FORMAT),
    };
  }

  private convertAppConfigurationToAppConfigurationRawValue(
    appConfiguration: IAppConfiguration | (Partial<NewAppConfiguration> & AppConfigurationFormDefaults)
  ): AppConfigurationFormRawValue | PartialWithRequiredKeyOf<NewAppConfigurationFormRawValue> {
    return {
      ...appConfiguration,
      createdDate: appConfiguration.createdDate ? appConfiguration.createdDate.format(DATE_TIME_FORMAT) : undefined,
      modifiedDate: appConfiguration.modifiedDate ? appConfiguration.modifiedDate.format(DATE_TIME_FORMAT) : undefined,
    };
  }
}
