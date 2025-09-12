import { Injectable } from '@angular/core';
import { FormGroup, FormControl, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';
import { DATE_TIME_FORMAT } from 'app/config/input.constants';
import { IOtpVerification, NewOtpVerification } from '../otp-verification.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IOtpVerification for edit and NewOtpVerificationFormGroupInput for create.
 */
type OtpVerificationFormGroupInput = IOtpVerification | PartialWithRequiredKeyOf<NewOtpVerification>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends IOtpVerification | NewOtpVerification> = Omit<
  T,
  'generatedAt' | 'expiresAt' | 'verifiedAt' | 'createdDate' | 'modifiedDate'
> & {
  generatedAt?: string | null;
  expiresAt?: string | null;
  verifiedAt?: string | null;
  createdDate?: string | null;
  modifiedDate?: string | null;
};

type OtpVerificationFormRawValue = FormValueOf<IOtpVerification>;

type NewOtpVerificationFormRawValue = FormValueOf<NewOtpVerification>;

type OtpVerificationFormDefaults = Pick<
  NewOtpVerification,
  'id' | 'isUsed' | 'generatedAt' | 'expiresAt' | 'verifiedAt' | 'createdDate' | 'modifiedDate'
>;

type OtpVerificationFormGroupContent = {
  id: FormControl<OtpVerificationFormRawValue['id'] | NewOtpVerification['id']>;
  identifier: FormControl<OtpVerificationFormRawValue['identifier']>;
  otp: FormControl<OtpVerificationFormRawValue['otp']>;
  otpType: FormControl<OtpVerificationFormRawValue['otpType']>;
  purpose: FormControl<OtpVerificationFormRawValue['purpose']>;
  isUsed: FormControl<OtpVerificationFormRawValue['isUsed']>;
  attemptsCount: FormControl<OtpVerificationFormRawValue['attemptsCount']>;
  maxAttempts: FormControl<OtpVerificationFormRawValue['maxAttempts']>;
  generatedAt: FormControl<OtpVerificationFormRawValue['generatedAt']>;
  expiresAt: FormControl<OtpVerificationFormRawValue['expiresAt']>;
  verifiedAt: FormControl<OtpVerificationFormRawValue['verifiedAt']>;
  ipAddress: FormControl<OtpVerificationFormRawValue['ipAddress']>;
  userAgent: FormControl<OtpVerificationFormRawValue['userAgent']>;
  deviceFingerprint: FormControl<OtpVerificationFormRawValue['deviceFingerprint']>;
  createdDate: FormControl<OtpVerificationFormRawValue['createdDate']>;
  modifiedDate: FormControl<OtpVerificationFormRawValue['modifiedDate']>;
  country: FormControl<OtpVerificationFormRawValue['country']>;
  createdBy: FormControl<OtpVerificationFormRawValue['createdBy']>;
  modifiedBy: FormControl<OtpVerificationFormRawValue['modifiedBy']>;
  user: FormControl<OtpVerificationFormRawValue['user']>;
};

export type OtpVerificationFormGroup = FormGroup<OtpVerificationFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class OtpVerificationFormService {
  createOtpVerificationFormGroup(otpVerification: OtpVerificationFormGroupInput = { id: null }): OtpVerificationFormGroup {
    const otpVerificationRawValue = this.convertOtpVerificationToOtpVerificationRawValue({
      ...this.getFormDefaults(),
      ...otpVerification,
    });
    return new FormGroup<OtpVerificationFormGroupContent>({
      id: new FormControl(
        { value: otpVerificationRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        }
      ),
      identifier: new FormControl(otpVerificationRawValue.identifier, {
        validators: [Validators.required, Validators.maxLength(100)],
      }),
      otp: new FormControl(otpVerificationRawValue.otp, {
        validators: [Validators.required, Validators.pattern(/^\d{6}$/)],
      }),
      otpType: new FormControl(otpVerificationRawValue.otpType, {
        validators: [Validators.required],
      }),
      purpose: new FormControl(otpVerificationRawValue.purpose, {
        validators: [Validators.required],
      }),
      isUsed: new FormControl(otpVerificationRawValue.isUsed, {
        validators: [Validators.required],
      }),
      attemptsCount: new FormControl(otpVerificationRawValue.attemptsCount, {
        validators: [Validators.min(0)],
      }),
      maxAttempts: new FormControl(otpVerificationRawValue.maxAttempts, {
        validators: [Validators.min(1), Validators.max(10)],
      }),
      generatedAt: new FormControl(otpVerificationRawValue.generatedAt, {
        validators: [Validators.required],
      }),
      expiresAt: new FormControl(otpVerificationRawValue.expiresAt, {
        validators: [Validators.required],
      }),
      verifiedAt: new FormControl(otpVerificationRawValue.verifiedAt),
      ipAddress: new FormControl(otpVerificationRawValue.ipAddress, {
        validators: [Validators.maxLength(45)],
      }),
      userAgent: new FormControl(otpVerificationRawValue.userAgent, {
        validators: [Validators.maxLength(500)],
      }),
      deviceFingerprint: new FormControl(otpVerificationRawValue.deviceFingerprint, {
        validators: [Validators.maxLength(100)],
      }),
      createdDate: new FormControl(otpVerificationRawValue.createdDate, {
        validators: [Validators.required],
      }),
      modifiedDate: new FormControl(otpVerificationRawValue.modifiedDate),
      country: new FormControl(otpVerificationRawValue.country),
      createdBy: new FormControl(otpVerificationRawValue.createdBy, {
        validators: [Validators.required],
      }),
      modifiedBy: new FormControl(otpVerificationRawValue.modifiedBy),
      user: new FormControl(otpVerificationRawValue.user),
    });
  }

  getOtpVerification(form: OtpVerificationFormGroup): IOtpVerification | NewOtpVerification {
    return this.convertOtpVerificationRawValueToOtpVerification(
      form.getRawValue() as OtpVerificationFormRawValue | NewOtpVerificationFormRawValue
    );
  }

  resetForm(form: OtpVerificationFormGroup, otpVerification: OtpVerificationFormGroupInput): void {
    const otpVerificationRawValue = this.convertOtpVerificationToOtpVerificationRawValue({ ...this.getFormDefaults(), ...otpVerification });
    form.reset(
      {
        ...otpVerificationRawValue,
        id: { value: otpVerificationRawValue.id, disabled: true },
      } as any /* cast to workaround https://github.com/angular/angular/issues/46458 */
    );
  }

  private getFormDefaults(): OtpVerificationFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      isUsed: false,
      generatedAt: currentTime,
      expiresAt: currentTime,
      verifiedAt: currentTime,
      createdDate: currentTime,
      modifiedDate: currentTime,
    };
  }

  private convertOtpVerificationRawValueToOtpVerification(
    rawOtpVerification: OtpVerificationFormRawValue | NewOtpVerificationFormRawValue
  ): IOtpVerification | NewOtpVerification {
    return {
      ...rawOtpVerification,
      generatedAt: dayjs(rawOtpVerification.generatedAt, DATE_TIME_FORMAT),
      expiresAt: dayjs(rawOtpVerification.expiresAt, DATE_TIME_FORMAT),
      verifiedAt: dayjs(rawOtpVerification.verifiedAt, DATE_TIME_FORMAT),
      createdDate: dayjs(rawOtpVerification.createdDate, DATE_TIME_FORMAT),
      modifiedDate: dayjs(rawOtpVerification.modifiedDate, DATE_TIME_FORMAT),
    };
  }

  private convertOtpVerificationToOtpVerificationRawValue(
    otpVerification: IOtpVerification | (Partial<NewOtpVerification> & OtpVerificationFormDefaults)
  ): OtpVerificationFormRawValue | PartialWithRequiredKeyOf<NewOtpVerificationFormRawValue> {
    return {
      ...otpVerification,
      generatedAt: otpVerification.generatedAt ? otpVerification.generatedAt.format(DATE_TIME_FORMAT) : undefined,
      expiresAt: otpVerification.expiresAt ? otpVerification.expiresAt.format(DATE_TIME_FORMAT) : undefined,
      verifiedAt: otpVerification.verifiedAt ? otpVerification.verifiedAt.format(DATE_TIME_FORMAT) : undefined,
      createdDate: otpVerification.createdDate ? otpVerification.createdDate.format(DATE_TIME_FORMAT) : undefined,
      modifiedDate: otpVerification.modifiedDate ? otpVerification.modifiedDate.format(DATE_TIME_FORMAT) : undefined,
    };
  }
}
