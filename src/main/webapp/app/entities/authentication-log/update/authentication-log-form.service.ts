import { Injectable } from '@angular/core';
import { FormGroup, FormControl, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';
import { DATE_TIME_FORMAT } from 'app/config/input.constants';
import { IAuthenticationLog, NewAuthenticationLog } from '../authentication-log.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IAuthenticationLog for edit and NewAuthenticationLogFormGroupInput for create.
 */
type AuthenticationLogFormGroupInput = IAuthenticationLog | PartialWithRequiredKeyOf<NewAuthenticationLog>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends IAuthenticationLog | NewAuthenticationLog> = Omit<
  T,
  'attemptedAt' | 'completedAt' | 'createdDate' | 'modifiedDate'
> & {
  attemptedAt?: string | null;
  completedAt?: string | null;
  createdDate?: string | null;
  modifiedDate?: string | null;
};

type AuthenticationLogFormRawValue = FormValueOf<IAuthenticationLog>;

type NewAuthenticationLogFormRawValue = FormValueOf<NewAuthenticationLog>;

type AuthenticationLogFormDefaults = Pick<
  NewAuthenticationLog,
  'id' | 'attemptedAt' | 'completedAt' | 'isSuccessful' | 'twoFactorUsed' | 'createdDate' | 'modifiedDate'
>;

type AuthenticationLogFormGroupContent = {
  id: FormControl<AuthenticationLogFormRawValue['id'] | NewAuthenticationLog['id']>;
  username: FormControl<AuthenticationLogFormRawValue['username']>;
  authMethod: FormControl<AuthenticationLogFormRawValue['authMethod']>;
  provider: FormControl<AuthenticationLogFormRawValue['provider']>;
  status: FormControl<AuthenticationLogFormRawValue['status']>;
  ipAddress: FormControl<AuthenticationLogFormRawValue['ipAddress']>;
  userAgent: FormControl<AuthenticationLogFormRawValue['userAgent']>;
  location: FormControl<AuthenticationLogFormRawValue['location']>;
  deviceInfo: FormControl<AuthenticationLogFormRawValue['deviceInfo']>;
  failureReason: FormControl<AuthenticationLogFormRawValue['failureReason']>;
  sessionId: FormControl<AuthenticationLogFormRawValue['sessionId']>;
  attemptedAt: FormControl<AuthenticationLogFormRawValue['attemptedAt']>;
  completedAt: FormControl<AuthenticationLogFormRawValue['completedAt']>;
  isSuccessful: FormControl<AuthenticationLogFormRawValue['isSuccessful']>;
  twoFactorUsed: FormControl<AuthenticationLogFormRawValue['twoFactorUsed']>;
  riskScore: FormControl<AuthenticationLogFormRawValue['riskScore']>;
  createdDate: FormControl<AuthenticationLogFormRawValue['createdDate']>;
  modifiedDate: FormControl<AuthenticationLogFormRawValue['modifiedDate']>;
  country: FormControl<AuthenticationLogFormRawValue['country']>;
  createdBy: FormControl<AuthenticationLogFormRawValue['createdBy']>;
  modifiedBy: FormControl<AuthenticationLogFormRawValue['modifiedBy']>;
  user: FormControl<AuthenticationLogFormRawValue['user']>;
};

export type AuthenticationLogFormGroup = FormGroup<AuthenticationLogFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class AuthenticationLogFormService {
  createAuthenticationLogFormGroup(authenticationLog: AuthenticationLogFormGroupInput = { id: null }): AuthenticationLogFormGroup {
    const authenticationLogRawValue = this.convertAuthenticationLogToAuthenticationLogRawValue({
      ...this.getFormDefaults(),
      ...authenticationLog,
    });
    return new FormGroup<AuthenticationLogFormGroupContent>({
      id: new FormControl(
        { value: authenticationLogRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        }
      ),
      username: new FormControl(authenticationLogRawValue.username, {
        validators: [Validators.required, Validators.maxLength(100)],
      }),
      authMethod: new FormControl(authenticationLogRawValue.authMethod, {
        validators: [Validators.required],
      }),
      provider: new FormControl(authenticationLogRawValue.provider, {
        validators: [Validators.maxLength(50)],
      }),
      status: new FormControl(authenticationLogRawValue.status, {
        validators: [Validators.required],
      }),
      ipAddress: new FormControl(authenticationLogRawValue.ipAddress, {
        validators: [Validators.maxLength(45)],
      }),
      userAgent: new FormControl(authenticationLogRawValue.userAgent, {
        validators: [Validators.maxLength(500)],
      }),
      location: new FormControl(authenticationLogRawValue.location, {
        validators: [Validators.maxLength(200)],
      }),
      deviceInfo: new FormControl(authenticationLogRawValue.deviceInfo, {
        validators: [Validators.maxLength(500)],
      }),
      failureReason: new FormControl(authenticationLogRawValue.failureReason, {
        validators: [Validators.maxLength(200)],
      }),
      sessionId: new FormControl(authenticationLogRawValue.sessionId, {
        validators: [Validators.maxLength(100)],
      }),
      attemptedAt: new FormControl(authenticationLogRawValue.attemptedAt, {
        validators: [Validators.required],
      }),
      completedAt: new FormControl(authenticationLogRawValue.completedAt),
      isSuccessful: new FormControl(authenticationLogRawValue.isSuccessful, {
        validators: [Validators.required],
      }),
      twoFactorUsed: new FormControl(authenticationLogRawValue.twoFactorUsed),
      riskScore: new FormControl(authenticationLogRawValue.riskScore, {
        validators: [Validators.min(0), Validators.max(100)],
      }),
      createdDate: new FormControl(authenticationLogRawValue.createdDate, {
        validators: [Validators.required],
      }),
      modifiedDate: new FormControl(authenticationLogRawValue.modifiedDate),
      country: new FormControl(authenticationLogRawValue.country),
      createdBy: new FormControl(authenticationLogRawValue.createdBy, {
        validators: [Validators.required],
      }),
      modifiedBy: new FormControl(authenticationLogRawValue.modifiedBy),
      user: new FormControl(authenticationLogRawValue.user),
    });
  }

  getAuthenticationLog(form: AuthenticationLogFormGroup): IAuthenticationLog | NewAuthenticationLog {
    return this.convertAuthenticationLogRawValueToAuthenticationLog(
      form.getRawValue() as AuthenticationLogFormRawValue | NewAuthenticationLogFormRawValue
    );
  }

  resetForm(form: AuthenticationLogFormGroup, authenticationLog: AuthenticationLogFormGroupInput): void {
    const authenticationLogRawValue = this.convertAuthenticationLogToAuthenticationLogRawValue({
      ...this.getFormDefaults(),
      ...authenticationLog,
    });
    form.reset(
      {
        ...authenticationLogRawValue,
        id: { value: authenticationLogRawValue.id, disabled: true },
      } as any /* cast to workaround https://github.com/angular/angular/issues/46458 */
    );
  }

  private getFormDefaults(): AuthenticationLogFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      attemptedAt: currentTime,
      completedAt: currentTime,
      isSuccessful: false,
      twoFactorUsed: false,
      createdDate: currentTime,
      modifiedDate: currentTime,
    };
  }

  private convertAuthenticationLogRawValueToAuthenticationLog(
    rawAuthenticationLog: AuthenticationLogFormRawValue | NewAuthenticationLogFormRawValue
  ): IAuthenticationLog | NewAuthenticationLog {
    return {
      ...rawAuthenticationLog,
      attemptedAt: dayjs(rawAuthenticationLog.attemptedAt, DATE_TIME_FORMAT),
      completedAt: dayjs(rawAuthenticationLog.completedAt, DATE_TIME_FORMAT),
      createdDate: dayjs(rawAuthenticationLog.createdDate, DATE_TIME_FORMAT),
      modifiedDate: dayjs(rawAuthenticationLog.modifiedDate, DATE_TIME_FORMAT),
    };
  }

  private convertAuthenticationLogToAuthenticationLogRawValue(
    authenticationLog: IAuthenticationLog | (Partial<NewAuthenticationLog> & AuthenticationLogFormDefaults)
  ): AuthenticationLogFormRawValue | PartialWithRequiredKeyOf<NewAuthenticationLogFormRawValue> {
    return {
      ...authenticationLog,
      attemptedAt: authenticationLog.attemptedAt ? authenticationLog.attemptedAt.format(DATE_TIME_FORMAT) : undefined,
      completedAt: authenticationLog.completedAt ? authenticationLog.completedAt.format(DATE_TIME_FORMAT) : undefined,
      createdDate: authenticationLog.createdDate ? authenticationLog.createdDate.format(DATE_TIME_FORMAT) : undefined,
      modifiedDate: authenticationLog.modifiedDate ? authenticationLog.modifiedDate.format(DATE_TIME_FORMAT) : undefined,
    };
  }
}
