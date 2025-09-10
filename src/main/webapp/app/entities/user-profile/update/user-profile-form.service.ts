import { Injectable } from '@angular/core';
import { FormGroup, FormControl, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';
import { DATE_TIME_FORMAT } from 'app/config/input.constants';
import { IUserProfile, NewUserProfile } from '../user-profile.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IUserProfile for edit and NewUserProfileFormGroupInput for create.
 */
type UserProfileFormGroupInput = IUserProfile | PartialWithRequiredKeyOf<NewUserProfile>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends IUserProfile | NewUserProfile> = Omit<
  T,
  'lastLoginAt' | 'phoneVerifiedAt' | 'emailVerifiedAt' | 'accountLockedUntil' | 'createdDate' | 'modifiedDate'
> & {
  lastLoginAt?: string | null;
  phoneVerifiedAt?: string | null;
  emailVerifiedAt?: string | null;
  accountLockedUntil?: string | null;
  createdDate?: string | null;
  modifiedDate?: string | null;
};

type UserProfileFormRawValue = FormValueOf<IUserProfile>;

type NewUserProfileFormRawValue = FormValueOf<NewUserProfile>;

type UserProfileFormDefaults = Pick<
  NewUserProfile,
  | 'id'
  | 'isEmailVerified'
  | 'isPhoneVerified'
  | 'lastLoginAt'
  | 'isActive'
  | 'phoneVerifiedAt'
  | 'emailVerifiedAt'
  | 'accountLockedUntil'
  | 'twoFactorEnabled'
  | 'createdDate'
  | 'modifiedDate'
>;

type UserProfileFormGroupContent = {
  id: FormControl<UserProfileFormRawValue['id'] | NewUserProfile['id']>;
  phoneNumber: FormControl<UserProfileFormRawValue['phoneNumber']>;
  alternateEmail: FormControl<UserProfileFormRawValue['alternateEmail']>;
  dateOfBirth: FormControl<UserProfileFormRawValue['dateOfBirth']>;
  gender: FormControl<UserProfileFormRawValue['gender']>;
  profilePicture: FormControl<UserProfileFormRawValue['profilePicture']>;
  isEmailVerified: FormControl<UserProfileFormRawValue['isEmailVerified']>;
  isPhoneVerified: FormControl<UserProfileFormRawValue['isPhoneVerified']>;
  preferredLanguage: FormControl<UserProfileFormRawValue['preferredLanguage']>;
  timezone: FormControl<UserProfileFormRawValue['timezone']>;
  lastLoginAt: FormControl<UserProfileFormRawValue['lastLoginAt']>;
  isActive: FormControl<UserProfileFormRawValue['isActive']>;
  primaryRole: FormControl<UserProfileFormRawValue['primaryRole']>;
  registrationSource: FormControl<UserProfileFormRawValue['registrationSource']>;
  preferredAuthMethod: FormControl<UserProfileFormRawValue['preferredAuthMethod']>;
  countryCode: FormControl<UserProfileFormRawValue['countryCode']>;
  phoneCountryCode: FormControl<UserProfileFormRawValue['phoneCountryCode']>;
  formattedPhoneNumber: FormControl<UserProfileFormRawValue['formattedPhoneNumber']>;
  phoneVerifiedAt: FormControl<UserProfileFormRawValue['phoneVerifiedAt']>;
  emailVerifiedAt: FormControl<UserProfileFormRawValue['emailVerifiedAt']>;
  lastLoginMethod: FormControl<UserProfileFormRawValue['lastLoginMethod']>;
  failedLoginAttempts: FormControl<UserProfileFormRawValue['failedLoginAttempts']>;
  accountLockedUntil: FormControl<UserProfileFormRawValue['accountLockedUntil']>;
  twoFactorEnabled: FormControl<UserProfileFormRawValue['twoFactorEnabled']>;
  twoFactorSecret: FormControl<UserProfileFormRawValue['twoFactorSecret']>;
  backupCodes: FormControl<UserProfileFormRawValue['backupCodes']>;
  createdDate: FormControl<UserProfileFormRawValue['createdDate']>;
  modifiedDate: FormControl<UserProfileFormRawValue['modifiedDate']>;
  user: FormControl<UserProfileFormRawValue['user']>;
  country: FormControl<UserProfileFormRawValue['country']>;
  createdBy: FormControl<UserProfileFormRawValue['createdBy']>;
  modifiedBy: FormControl<UserProfileFormRawValue['modifiedBy']>;
};

export type UserProfileFormGroup = FormGroup<UserProfileFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class UserProfileFormService {
  createUserProfileFormGroup(userProfile: UserProfileFormGroupInput = { id: null }): UserProfileFormGroup {
    const userProfileRawValue = this.convertUserProfileToUserProfileRawValue({
      ...this.getFormDefaults(),
      ...userProfile,
    });
    return new FormGroup<UserProfileFormGroupContent>({
      id: new FormControl(
        { value: userProfileRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        }
      ),
      phoneNumber: new FormControl(userProfileRawValue.phoneNumber, {
        validators: [Validators.maxLength(20)],
      }),
      alternateEmail: new FormControl(userProfileRawValue.alternateEmail, {
        validators: [Validators.maxLength(255)],
      }),
      dateOfBirth: new FormControl(userProfileRawValue.dateOfBirth),
      gender: new FormControl(userProfileRawValue.gender),
      profilePicture: new FormControl(userProfileRawValue.profilePicture),
      isEmailVerified: new FormControl(userProfileRawValue.isEmailVerified),
      isPhoneVerified: new FormControl(userProfileRawValue.isPhoneVerified),
      preferredLanguage: new FormControl(userProfileRawValue.preferredLanguage),
      timezone: new FormControl(userProfileRawValue.timezone),
      lastLoginAt: new FormControl(userProfileRawValue.lastLoginAt),
      isActive: new FormControl(userProfileRawValue.isActive),
      primaryRole: new FormControl(userProfileRawValue.primaryRole, {
        validators: [Validators.maxLength(20)],
      }),
      registrationSource: new FormControl(userProfileRawValue.registrationSource),
      preferredAuthMethod: new FormControl(userProfileRawValue.preferredAuthMethod),
      countryCode: new FormControl(userProfileRawValue.countryCode, {
        validators: [Validators.maxLength(3)],
      }),
      phoneCountryCode: new FormControl(userProfileRawValue.phoneCountryCode, {
        validators: [Validators.maxLength(5)],
      }),
      formattedPhoneNumber: new FormControl(userProfileRawValue.formattedPhoneNumber, {
        validators: [Validators.maxLength(20)],
      }),
      phoneVerifiedAt: new FormControl(userProfileRawValue.phoneVerifiedAt),
      emailVerifiedAt: new FormControl(userProfileRawValue.emailVerifiedAt),
      lastLoginMethod: new FormControl(userProfileRawValue.lastLoginMethod),
      failedLoginAttempts: new FormControl(userProfileRawValue.failedLoginAttempts, {
        validators: [Validators.min(0)],
      }),
      accountLockedUntil: new FormControl(userProfileRawValue.accountLockedUntil),
      twoFactorEnabled: new FormControl(userProfileRawValue.twoFactorEnabled),
      twoFactorSecret: new FormControl(userProfileRawValue.twoFactorSecret, {
        validators: [Validators.maxLength(100)],
      }),
      backupCodes: new FormControl(userProfileRawValue.backupCodes),
      createdDate: new FormControl(userProfileRawValue.createdDate, {
        validators: [Validators.required],
      }),
      modifiedDate: new FormControl(userProfileRawValue.modifiedDate),
      user: new FormControl(userProfileRawValue.user),
      country: new FormControl(userProfileRawValue.country),
      createdBy: new FormControl(userProfileRawValue.createdBy, {
        validators: [Validators.required],
      }),
      modifiedBy: new FormControl(userProfileRawValue.modifiedBy),
    });
  }

  getUserProfile(form: UserProfileFormGroup): IUserProfile | NewUserProfile {
    return this.convertUserProfileRawValueToUserProfile(form.getRawValue() as UserProfileFormRawValue | NewUserProfileFormRawValue);
  }

  resetForm(form: UserProfileFormGroup, userProfile: UserProfileFormGroupInput): void {
    const userProfileRawValue = this.convertUserProfileToUserProfileRawValue({ ...this.getFormDefaults(), ...userProfile });
    form.reset(
      {
        ...userProfileRawValue,
        id: { value: userProfileRawValue.id, disabled: true },
      } as any /* cast to workaround https://github.com/angular/angular/issues/46458 */
    );
  }

  private getFormDefaults(): UserProfileFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      isEmailVerified: false,
      isPhoneVerified: false,
      lastLoginAt: currentTime,
      isActive: false,
      phoneVerifiedAt: currentTime,
      emailVerifiedAt: currentTime,
      accountLockedUntil: currentTime,
      twoFactorEnabled: false,
      createdDate: currentTime,
      modifiedDate: currentTime,
    };
  }

  private convertUserProfileRawValueToUserProfile(
    rawUserProfile: UserProfileFormRawValue | NewUserProfileFormRawValue
  ): IUserProfile | NewUserProfile {
    return {
      ...rawUserProfile,
      lastLoginAt: dayjs(rawUserProfile.lastLoginAt, DATE_TIME_FORMAT),
      phoneVerifiedAt: dayjs(rawUserProfile.phoneVerifiedAt, DATE_TIME_FORMAT),
      emailVerifiedAt: dayjs(rawUserProfile.emailVerifiedAt, DATE_TIME_FORMAT),
      accountLockedUntil: dayjs(rawUserProfile.accountLockedUntil, DATE_TIME_FORMAT),
      createdDate: dayjs(rawUserProfile.createdDate, DATE_TIME_FORMAT),
      modifiedDate: dayjs(rawUserProfile.modifiedDate, DATE_TIME_FORMAT),
    };
  }

  private convertUserProfileToUserProfileRawValue(
    userProfile: IUserProfile | (Partial<NewUserProfile> & UserProfileFormDefaults)
  ): UserProfileFormRawValue | PartialWithRequiredKeyOf<NewUserProfileFormRawValue> {
    return {
      ...userProfile,
      lastLoginAt: userProfile.lastLoginAt ? userProfile.lastLoginAt.format(DATE_TIME_FORMAT) : undefined,
      phoneVerifiedAt: userProfile.phoneVerifiedAt ? userProfile.phoneVerifiedAt.format(DATE_TIME_FORMAT) : undefined,
      emailVerifiedAt: userProfile.emailVerifiedAt ? userProfile.emailVerifiedAt.format(DATE_TIME_FORMAT) : undefined,
      accountLockedUntil: userProfile.accountLockedUntil ? userProfile.accountLockedUntil.format(DATE_TIME_FORMAT) : undefined,
      createdDate: userProfile.createdDate ? userProfile.createdDate.format(DATE_TIME_FORMAT) : undefined,
      modifiedDate: userProfile.modifiedDate ? userProfile.modifiedDate.format(DATE_TIME_FORMAT) : undefined,
    };
  }
}
