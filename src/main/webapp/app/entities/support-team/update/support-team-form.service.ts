import { Injectable } from '@angular/core';
import { FormGroup, FormControl, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';
import { DATE_TIME_FORMAT } from 'app/config/input.constants';
import { ISupportTeam, NewSupportTeam } from '../support-team.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts ISupportTeam for edit and NewSupportTeamFormGroupInput for create.
 */
type SupportTeamFormGroupInput = ISupportTeam | PartialWithRequiredKeyOf<NewSupportTeam>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends ISupportTeam | NewSupportTeam> = Omit<T, 'createdDate' | 'updatedDate'> & {
  createdDate?: string | null;
  updatedDate?: string | null;
};

type SupportTeamFormRawValue = FormValueOf<ISupportTeam>;

type NewSupportTeamFormRawValue = FormValueOf<NewSupportTeam>;

type SupportTeamFormDefaults = Pick<NewSupportTeam, 'id' | 'isActive' | 'createdDate' | 'updatedDate'>;

type SupportTeamFormGroupContent = {
  id: FormControl<SupportTeamFormRawValue['id'] | NewSupportTeam['id']>;
  teamName: FormControl<SupportTeamFormRawValue['teamName']>;
  description: FormControl<SupportTeamFormRawValue['description']>;
  teamType: FormControl<SupportTeamFormRawValue['teamType']>;
  maxMembers: FormControl<SupportTeamFormRawValue['maxMembers']>;
  currentMemberCount: FormControl<SupportTeamFormRawValue['currentMemberCount']>;
  managerIds: FormControl<SupportTeamFormRawValue['managerIds']>;
  skills: FormControl<SupportTeamFormRawValue['skills']>;
  categories: FormControl<SupportTeamFormRawValue['categories']>;
  operatingHours: FormControl<SupportTeamFormRawValue['operatingHours']>;
  averageResolutionTime: FormControl<SupportTeamFormRawValue['averageResolutionTime']>;
  customerSatisfactionRating: FormControl<SupportTeamFormRawValue['customerSatisfactionRating']>;
  isActive: FormControl<SupportTeamFormRawValue['isActive']>;
  createdDate: FormControl<SupportTeamFormRawValue['createdDate']>;
  updatedDate: FormControl<SupportTeamFormRawValue['updatedDate']>;
  geoLocationIds: FormControl<SupportTeamFormRawValue['geoLocationIds']>;
  createdBy: FormControl<SupportTeamFormRawValue['createdBy']>;
  modifiedBy: FormControl<SupportTeamFormRawValue['modifiedBy']>;
};

export type SupportTeamFormGroup = FormGroup<SupportTeamFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class SupportTeamFormService {
  createSupportTeamFormGroup(supportTeam: SupportTeamFormGroupInput = { id: null }): SupportTeamFormGroup {
    const supportTeamRawValue = this.convertSupportTeamToSupportTeamRawValue({
      ...this.getFormDefaults(),
      ...supportTeam,
    });
    return new FormGroup<SupportTeamFormGroupContent>({
      id: new FormControl(
        { value: supportTeamRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        }
      ),
      teamName: new FormControl(supportTeamRawValue.teamName, {
        validators: [Validators.required, Validators.maxLength(100)],
      }),
      description: new FormControl(supportTeamRawValue.description, {
        validators: [Validators.maxLength(500)],
      }),
      teamType: new FormControl(supportTeamRawValue.teamType, {
        validators: [Validators.required],
      }),
      maxMembers: new FormControl(supportTeamRawValue.maxMembers, {
        validators: [Validators.min(1), Validators.max(100)],
      }),
      currentMemberCount: new FormControl(supportTeamRawValue.currentMemberCount, {
        validators: [Validators.min(0)],
      }),
      managerIds: new FormControl(supportTeamRawValue.managerIds),
      skills: new FormControl(supportTeamRawValue.skills),
      categories: new FormControl(supportTeamRawValue.categories),
      operatingHours: new FormControl(supportTeamRawValue.operatingHours),
      averageResolutionTime: new FormControl(supportTeamRawValue.averageResolutionTime),
      customerSatisfactionRating: new FormControl(supportTeamRawValue.customerSatisfactionRating, {
        validators: [Validators.min(0), Validators.max(5)],
      }),
      isActive: new FormControl(supportTeamRawValue.isActive, {
        validators: [Validators.required],
      }),
      createdDate: new FormControl(supportTeamRawValue.createdDate, {
        validators: [Validators.required],
      }),
      updatedDate: new FormControl(supportTeamRawValue.updatedDate),
      geoLocationIds: new FormControl(supportTeamRawValue.geoLocationIds),
      createdBy: new FormControl(supportTeamRawValue.createdBy, {
        validators: [Validators.required],
      }),
      modifiedBy: new FormControl(supportTeamRawValue.modifiedBy),
    });
  }

  getSupportTeam(form: SupportTeamFormGroup): ISupportTeam | NewSupportTeam {
    return this.convertSupportTeamRawValueToSupportTeam(form.getRawValue() as SupportTeamFormRawValue | NewSupportTeamFormRawValue);
  }

  resetForm(form: SupportTeamFormGroup, supportTeam: SupportTeamFormGroupInput): void {
    const supportTeamRawValue = this.convertSupportTeamToSupportTeamRawValue({ ...this.getFormDefaults(), ...supportTeam });
    form.reset(
      {
        ...supportTeamRawValue,
        id: { value: supportTeamRawValue.id, disabled: true },
      } as any /* cast to workaround https://github.com/angular/angular/issues/46458 */
    );
  }

  private getFormDefaults(): SupportTeamFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      isActive: false,
      createdDate: currentTime,
      updatedDate: currentTime,
    };
  }

  private convertSupportTeamRawValueToSupportTeam(
    rawSupportTeam: SupportTeamFormRawValue | NewSupportTeamFormRawValue
  ): ISupportTeam | NewSupportTeam {
    return {
      ...rawSupportTeam,
      createdDate: dayjs(rawSupportTeam.createdDate, DATE_TIME_FORMAT),
      updatedDate: dayjs(rawSupportTeam.updatedDate, DATE_TIME_FORMAT),
    };
  }

  private convertSupportTeamToSupportTeamRawValue(
    supportTeam: ISupportTeam | (Partial<NewSupportTeam> & SupportTeamFormDefaults)
  ): SupportTeamFormRawValue | PartialWithRequiredKeyOf<NewSupportTeamFormRawValue> {
    return {
      ...supportTeam,
      createdDate: supportTeam.createdDate ? supportTeam.createdDate.format(DATE_TIME_FORMAT) : undefined,
      updatedDate: supportTeam.updatedDate ? supportTeam.updatedDate.format(DATE_TIME_FORMAT) : undefined,
    };
  }
}
