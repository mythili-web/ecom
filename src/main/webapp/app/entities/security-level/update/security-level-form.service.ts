import { Injectable } from '@angular/core';
import { FormGroup, FormControl, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';
import { DATE_TIME_FORMAT } from 'app/config/input.constants';
import { ISecurityLevel, NewSecurityLevel } from '../security-level.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts ISecurityLevel for edit and NewSecurityLevelFormGroupInput for create.
 */
type SecurityLevelFormGroupInput = ISecurityLevel | PartialWithRequiredKeyOf<NewSecurityLevel>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends ISecurityLevel | NewSecurityLevel> = Omit<T, 'createdAt' | 'updatedAt'> & {
  createdAt?: string | null;
  updatedAt?: string | null;
};

type SecurityLevelFormRawValue = FormValueOf<ISecurityLevel>;

type NewSecurityLevelFormRawValue = FormValueOf<NewSecurityLevel>;

type SecurityLevelFormDefaults = Pick<NewSecurityLevel, 'id' | 'isActive' | 'createdAt' | 'updatedAt'>;

type SecurityLevelFormGroupContent = {
  id: FormControl<SecurityLevelFormRawValue['id'] | NewSecurityLevel['id']>;
  code: FormControl<SecurityLevelFormRawValue['code']>;
  name: FormControl<SecurityLevelFormRawValue['name']>;
  description: FormControl<SecurityLevelFormRawValue['description']>;
  requirementsList: FormControl<SecurityLevelFormRawValue['requirementsList']>;
  riskScore: FormControl<SecurityLevelFormRawValue['riskScore']>;
  isActive: FormControl<SecurityLevelFormRawValue['isActive']>;
  sortOrder: FormControl<SecurityLevelFormRawValue['sortOrder']>;
  createdAt: FormControl<SecurityLevelFormRawValue['createdAt']>;
  updatedAt: FormControl<SecurityLevelFormRawValue['updatedAt']>;
};

export type SecurityLevelFormGroup = FormGroup<SecurityLevelFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class SecurityLevelFormService {
  createSecurityLevelFormGroup(securityLevel: SecurityLevelFormGroupInput = { id: null }): SecurityLevelFormGroup {
    const securityLevelRawValue = this.convertSecurityLevelToSecurityLevelRawValue({
      ...this.getFormDefaults(),
      ...securityLevel,
    });
    return new FormGroup<SecurityLevelFormGroupContent>({
      id: new FormControl(
        { value: securityLevelRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        }
      ),
      code: new FormControl(securityLevelRawValue.code, {
        validators: [Validators.required, Validators.maxLength(20)],
      }),
      name: new FormControl(securityLevelRawValue.name, {
        validators: [Validators.required, Validators.maxLength(50)],
      }),
      description: new FormControl(securityLevelRawValue.description, {
        validators: [Validators.maxLength(500)],
      }),
      requirementsList: new FormControl(securityLevelRawValue.requirementsList),
      riskScore: new FormControl(securityLevelRawValue.riskScore, {
        validators: [Validators.min(0), Validators.max(100)],
      }),
      isActive: new FormControl(securityLevelRawValue.isActive, {
        validators: [Validators.required],
      }),
      sortOrder: new FormControl(securityLevelRawValue.sortOrder),
      createdAt: new FormControl(securityLevelRawValue.createdAt),
      updatedAt: new FormControl(securityLevelRawValue.updatedAt),
    });
  }

  getSecurityLevel(form: SecurityLevelFormGroup): ISecurityLevel | NewSecurityLevel {
    return this.convertSecurityLevelRawValueToSecurityLevel(form.getRawValue() as SecurityLevelFormRawValue | NewSecurityLevelFormRawValue);
  }

  resetForm(form: SecurityLevelFormGroup, securityLevel: SecurityLevelFormGroupInput): void {
    const securityLevelRawValue = this.convertSecurityLevelToSecurityLevelRawValue({ ...this.getFormDefaults(), ...securityLevel });
    form.reset(
      {
        ...securityLevelRawValue,
        id: { value: securityLevelRawValue.id, disabled: true },
      } as any /* cast to workaround https://github.com/angular/angular/issues/46458 */
    );
  }

  private getFormDefaults(): SecurityLevelFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      isActive: false,
      createdAt: currentTime,
      updatedAt: currentTime,
    };
  }

  private convertSecurityLevelRawValueToSecurityLevel(
    rawSecurityLevel: SecurityLevelFormRawValue | NewSecurityLevelFormRawValue
  ): ISecurityLevel | NewSecurityLevel {
    return {
      ...rawSecurityLevel,
      createdAt: dayjs(rawSecurityLevel.createdAt, DATE_TIME_FORMAT),
      updatedAt: dayjs(rawSecurityLevel.updatedAt, DATE_TIME_FORMAT),
    };
  }

  private convertSecurityLevelToSecurityLevelRawValue(
    securityLevel: ISecurityLevel | (Partial<NewSecurityLevel> & SecurityLevelFormDefaults)
  ): SecurityLevelFormRawValue | PartialWithRequiredKeyOf<NewSecurityLevelFormRawValue> {
    return {
      ...securityLevel,
      createdAt: securityLevel.createdAt ? securityLevel.createdAt.format(DATE_TIME_FORMAT) : undefined,
      updatedAt: securityLevel.updatedAt ? securityLevel.updatedAt.format(DATE_TIME_FORMAT) : undefined,
    };
  }
}
