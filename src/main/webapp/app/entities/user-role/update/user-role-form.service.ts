import { Injectable } from '@angular/core';
import { FormGroup, FormControl, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';
import { DATE_TIME_FORMAT } from 'app/config/input.constants';
import { IUserRole, NewUserRole } from '../user-role.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IUserRole for edit and NewUserRoleFormGroupInput for create.
 */
type UserRoleFormGroupInput = IUserRole | PartialWithRequiredKeyOf<NewUserRole>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends IUserRole | NewUserRole> = Omit<
  T,
  'assignedAt' | 'expiresAt' | 'suspendedAt' | 'approvedAt' | 'revokedAt' | 'createdDate' | 'modifiedDate'
> & {
  assignedAt?: string | null;
  expiresAt?: string | null;
  suspendedAt?: string | null;
  approvedAt?: string | null;
  revokedAt?: string | null;
  createdDate?: string | null;
  modifiedDate?: string | null;
};

type UserRoleFormRawValue = FormValueOf<IUserRole>;

type NewUserRoleFormRawValue = FormValueOf<NewUserRole>;

type UserRoleFormDefaults = Pick<
  NewUserRole,
  'id' | 'assignedAt' | 'isActive' | 'expiresAt' | 'suspendedAt' | 'approvedAt' | 'revokedAt' | 'createdDate' | 'modifiedDate'
>;

type UserRoleFormGroupContent = {
  id: FormControl<UserRoleFormRawValue['id'] | NewUserRole['id']>;
  assignedAt: FormControl<UserRoleFormRawValue['assignedAt']>;
  isActive: FormControl<UserRoleFormRawValue['isActive']>;
  priority: FormControl<UserRoleFormRawValue['priority']>;
  expiresAt: FormControl<UserRoleFormRawValue['expiresAt']>;
  suspendedAt: FormControl<UserRoleFormRawValue['suspendedAt']>;
  suspensionReason: FormControl<UserRoleFormRawValue['suspensionReason']>;
  notes: FormControl<UserRoleFormRawValue['notes']>;
  source: FormControl<UserRoleFormRawValue['source']>;
  approvedAt: FormControl<UserRoleFormRawValue['approvedAt']>;
  revokedAt: FormControl<UserRoleFormRawValue['revokedAt']>;
  revocationReason: FormControl<UserRoleFormRawValue['revocationReason']>;
  metadata: FormControl<UserRoleFormRawValue['metadata']>;
  createdDate: FormControl<UserRoleFormRawValue['createdDate']>;
  modifiedDate: FormControl<UserRoleFormRawValue['modifiedDate']>;
  createdBy: FormControl<UserRoleFormRawValue['createdBy']>;
  modifiedBy: FormControl<UserRoleFormRawValue['modifiedBy']>;
  assignedBy: FormControl<UserRoleFormRawValue['assignedBy']>;
  suspendedBy: FormControl<UserRoleFormRawValue['suspendedBy']>;
  approvedBy: FormControl<UserRoleFormRawValue['approvedBy']>;
  revokedBy: FormControl<UserRoleFormRawValue['revokedBy']>;
  user: FormControl<UserRoleFormRawValue['user']>;
  role: FormControl<UserRoleFormRawValue['role']>;
};

export type UserRoleFormGroup = FormGroup<UserRoleFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class UserRoleFormService {
  createUserRoleFormGroup(userRole: UserRoleFormGroupInput = { id: null }): UserRoleFormGroup {
    const userRoleRawValue = this.convertUserRoleToUserRoleRawValue({
      ...this.getFormDefaults(),
      ...userRole,
    });
    return new FormGroup<UserRoleFormGroupContent>({
      id: new FormControl(
        { value: userRoleRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        }
      ),
      assignedAt: new FormControl(userRoleRawValue.assignedAt, {
        validators: [Validators.required],
      }),
      isActive: new FormControl(userRoleRawValue.isActive, {
        validators: [Validators.required],
      }),
      priority: new FormControl(userRoleRawValue.priority, {
        validators: [Validators.min(1), Validators.max(10)],
      }),
      expiresAt: new FormControl(userRoleRawValue.expiresAt),
      suspendedAt: new FormControl(userRoleRawValue.suspendedAt),
      suspensionReason: new FormControl(userRoleRawValue.suspensionReason, {
        validators: [Validators.maxLength(500)],
      }),
      notes: new FormControl(userRoleRawValue.notes, {
        validators: [Validators.maxLength(1000)],
      }),
      source: new FormControl(userRoleRawValue.source),
      approvedAt: new FormControl(userRoleRawValue.approvedAt),
      revokedAt: new FormControl(userRoleRawValue.revokedAt),
      revocationReason: new FormControl(userRoleRawValue.revocationReason, {
        validators: [Validators.maxLength(500)],
      }),
      metadata: new FormControl(userRoleRawValue.metadata),
      createdDate: new FormControl(userRoleRawValue.createdDate, {
        validators: [Validators.required],
      }),
      modifiedDate: new FormControl(userRoleRawValue.modifiedDate),
      createdBy: new FormControl(userRoleRawValue.createdBy, {
        validators: [Validators.required],
      }),
      modifiedBy: new FormControl(userRoleRawValue.modifiedBy),
      assignedBy: new FormControl(userRoleRawValue.assignedBy),
      suspendedBy: new FormControl(userRoleRawValue.suspendedBy),
      approvedBy: new FormControl(userRoleRawValue.approvedBy),
      revokedBy: new FormControl(userRoleRawValue.revokedBy),
      user: new FormControl(userRoleRawValue.user),
      role: new FormControl(userRoleRawValue.role),
    });
  }

  getUserRole(form: UserRoleFormGroup): IUserRole | NewUserRole {
    return this.convertUserRoleRawValueToUserRole(form.getRawValue() as UserRoleFormRawValue | NewUserRoleFormRawValue);
  }

  resetForm(form: UserRoleFormGroup, userRole: UserRoleFormGroupInput): void {
    const userRoleRawValue = this.convertUserRoleToUserRoleRawValue({ ...this.getFormDefaults(), ...userRole });
    form.reset(
      {
        ...userRoleRawValue,
        id: { value: userRoleRawValue.id, disabled: true },
      } as any /* cast to workaround https://github.com/angular/angular/issues/46458 */
    );
  }

  private getFormDefaults(): UserRoleFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      assignedAt: currentTime,
      isActive: false,
      expiresAt: currentTime,
      suspendedAt: currentTime,
      approvedAt: currentTime,
      revokedAt: currentTime,
      createdDate: currentTime,
      modifiedDate: currentTime,
    };
  }

  private convertUserRoleRawValueToUserRole(rawUserRole: UserRoleFormRawValue | NewUserRoleFormRawValue): IUserRole | NewUserRole {
    return {
      ...rawUserRole,
      assignedAt: dayjs(rawUserRole.assignedAt, DATE_TIME_FORMAT),
      expiresAt: dayjs(rawUserRole.expiresAt, DATE_TIME_FORMAT),
      suspendedAt: dayjs(rawUserRole.suspendedAt, DATE_TIME_FORMAT),
      approvedAt: dayjs(rawUserRole.approvedAt, DATE_TIME_FORMAT),
      revokedAt: dayjs(rawUserRole.revokedAt, DATE_TIME_FORMAT),
      createdDate: dayjs(rawUserRole.createdDate, DATE_TIME_FORMAT),
      modifiedDate: dayjs(rawUserRole.modifiedDate, DATE_TIME_FORMAT),
    };
  }

  private convertUserRoleToUserRoleRawValue(
    userRole: IUserRole | (Partial<NewUserRole> & UserRoleFormDefaults)
  ): UserRoleFormRawValue | PartialWithRequiredKeyOf<NewUserRoleFormRawValue> {
    return {
      ...userRole,
      assignedAt: userRole.assignedAt ? userRole.assignedAt.format(DATE_TIME_FORMAT) : undefined,
      expiresAt: userRole.expiresAt ? userRole.expiresAt.format(DATE_TIME_FORMAT) : undefined,
      suspendedAt: userRole.suspendedAt ? userRole.suspendedAt.format(DATE_TIME_FORMAT) : undefined,
      approvedAt: userRole.approvedAt ? userRole.approvedAt.format(DATE_TIME_FORMAT) : undefined,
      revokedAt: userRole.revokedAt ? userRole.revokedAt.format(DATE_TIME_FORMAT) : undefined,
      createdDate: userRole.createdDate ? userRole.createdDate.format(DATE_TIME_FORMAT) : undefined,
      modifiedDate: userRole.modifiedDate ? userRole.modifiedDate.format(DATE_TIME_FORMAT) : undefined,
    };
  }
}
