import { Injectable } from '@angular/core';
import { FormGroup, FormControl, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';
import { DATE_TIME_FORMAT } from 'app/config/input.constants';
import { IRole, NewRole } from '../role.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IRole for edit and NewRoleFormGroupInput for create.
 */
type RoleFormGroupInput = IRole | PartialWithRequiredKeyOf<NewRole>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends IRole | NewRole> = Omit<T, 'createdDate' | 'modifiedDate'> & {
  createdDate?: string | null;
  modifiedDate?: string | null;
};

type RoleFormRawValue = FormValueOf<IRole>;

type NewRoleFormRawValue = FormValueOf<NewRole>;

type RoleFormDefaults = Pick<
  NewRole,
  'id' | 'isActive' | 'isDefault' | 'requiresApproval' | 'canBeRevoked' | 'createdDate' | 'modifiedDate'
>;

type RoleFormGroupContent = {
  id: FormControl<RoleFormRawValue['id'] | NewRole['id']>;
  code: FormControl<RoleFormRawValue['code']>;
  name: FormControl<RoleFormRawValue['name']>;
  displayName: FormControl<RoleFormRawValue['displayName']>;
  description: FormControl<RoleFormRawValue['description']>;
  category: FormControl<RoleFormRawValue['category']>;
  level: FormControl<RoleFormRawValue['level']>;
  isActive: FormControl<RoleFormRawValue['isActive']>;
  isDefault: FormControl<RoleFormRawValue['isDefault']>;
  requiresApproval: FormControl<RoleFormRawValue['requiresApproval']>;
  permissions: FormControl<RoleFormRawValue['permissions']>;
  restrictions: FormControl<RoleFormRawValue['restrictions']>;
  validityPeriod: FormControl<RoleFormRawValue['validityPeriod']>;
  maxUsers: FormControl<RoleFormRawValue['maxUsers']>;
  currentUsers: FormControl<RoleFormRawValue['currentUsers']>;
  canBeRevoked: FormControl<RoleFormRawValue['canBeRevoked']>;
  revokeReason: FormControl<RoleFormRawValue['revokeReason']>;
  createdDate: FormControl<RoleFormRawValue['createdDate']>;
  modifiedDate: FormControl<RoleFormRawValue['modifiedDate']>;
  createdBy: FormControl<RoleFormRawValue['createdBy']>;
  modifiedBy: FormControl<RoleFormRawValue['modifiedBy']>;
};

export type RoleFormGroup = FormGroup<RoleFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class RoleFormService {
  createRoleFormGroup(role: RoleFormGroupInput = { id: null }): RoleFormGroup {
    const roleRawValue = this.convertRoleToRoleRawValue({
      ...this.getFormDefaults(),
      ...role,
    });
    return new FormGroup<RoleFormGroupContent>({
      id: new FormControl(
        { value: roleRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        }
      ),
      code: new FormControl(roleRawValue.code, {
        validators: [Validators.required, Validators.maxLength(50)],
      }),
      name: new FormControl(roleRawValue.name, {
        validators: [Validators.required, Validators.maxLength(100)],
      }),
      displayName: new FormControl(roleRawValue.displayName, {
        validators: [Validators.required, Validators.maxLength(100)],
      }),
      description: new FormControl(roleRawValue.description, {
        validators: [Validators.maxLength(500)],
      }),
      category: new FormControl(roleRawValue.category, {
        validators: [Validators.required],
      }),
      level: new FormControl(roleRawValue.level, {
        validators: [Validators.min(0), Validators.max(10)],
      }),
      isActive: new FormControl(roleRawValue.isActive, {
        validators: [Validators.required],
      }),
      isDefault: new FormControl(roleRawValue.isDefault),
      requiresApproval: new FormControl(roleRawValue.requiresApproval),
      permissions: new FormControl(roleRawValue.permissions),
      restrictions: new FormControl(roleRawValue.restrictions),
      validityPeriod: new FormControl(roleRawValue.validityPeriod),
      maxUsers: new FormControl(roleRawValue.maxUsers),
      currentUsers: new FormControl(roleRawValue.currentUsers, {
        validators: [Validators.min(0)],
      }),
      canBeRevoked: new FormControl(roleRawValue.canBeRevoked),
      revokeReason: new FormControl(roleRawValue.revokeReason, {
        validators: [Validators.maxLength(500)],
      }),
      createdDate: new FormControl(roleRawValue.createdDate, {
        validators: [Validators.required],
      }),
      modifiedDate: new FormControl(roleRawValue.modifiedDate),
      createdBy: new FormControl(roleRawValue.createdBy, {
        validators: [Validators.required],
      }),
      modifiedBy: new FormControl(roleRawValue.modifiedBy),
    });
  }

  getRole(form: RoleFormGroup): IRole | NewRole {
    return this.convertRoleRawValueToRole(form.getRawValue() as RoleFormRawValue | NewRoleFormRawValue);
  }

  resetForm(form: RoleFormGroup, role: RoleFormGroupInput): void {
    const roleRawValue = this.convertRoleToRoleRawValue({ ...this.getFormDefaults(), ...role });
    form.reset(
      {
        ...roleRawValue,
        id: { value: roleRawValue.id, disabled: true },
      } as any /* cast to workaround https://github.com/angular/angular/issues/46458 */
    );
  }

  private getFormDefaults(): RoleFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      isActive: false,
      isDefault: false,
      requiresApproval: false,
      canBeRevoked: false,
      createdDate: currentTime,
      modifiedDate: currentTime,
    };
  }

  private convertRoleRawValueToRole(rawRole: RoleFormRawValue | NewRoleFormRawValue): IRole | NewRole {
    return {
      ...rawRole,
      createdDate: dayjs(rawRole.createdDate, DATE_TIME_FORMAT),
      modifiedDate: dayjs(rawRole.modifiedDate, DATE_TIME_FORMAT),
    };
  }

  private convertRoleToRoleRawValue(
    role: IRole | (Partial<NewRole> & RoleFormDefaults)
  ): RoleFormRawValue | PartialWithRequiredKeyOf<NewRoleFormRawValue> {
    return {
      ...role,
      createdDate: role.createdDate ? role.createdDate.format(DATE_TIME_FORMAT) : undefined,
      modifiedDate: role.modifiedDate ? role.modifiedDate.format(DATE_TIME_FORMAT) : undefined,
    };
  }
}
