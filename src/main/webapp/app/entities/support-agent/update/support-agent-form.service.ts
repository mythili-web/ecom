import { Injectable } from '@angular/core';
import { FormGroup, FormControl, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';
import { DATE_TIME_FORMAT } from 'app/config/input.constants';
import { ISupportAgent, NewSupportAgent } from '../support-agent.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts ISupportAgent for edit and NewSupportAgentFormGroupInput for create.
 */
type SupportAgentFormGroupInput = ISupportAgent | PartialWithRequiredKeyOf<NewSupportAgent>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends ISupportAgent | NewSupportAgent> = Omit<T, 'lastLoginDate' | 'createdDate' | 'updatedDate'> & {
  lastLoginDate?: string | null;
  createdDate?: string | null;
  updatedDate?: string | null;
};

type SupportAgentFormRawValue = FormValueOf<ISupportAgent>;

type NewSupportAgentFormRawValue = FormValueOf<NewSupportAgent>;

type SupportAgentFormDefaults = Pick<NewSupportAgent, 'id' | 'lastLoginDate' | 'isOnline' | 'isActive' | 'createdDate' | 'updatedDate'>;

type SupportAgentFormGroupContent = {
  id: FormControl<SupportAgentFormRawValue['id'] | NewSupportAgent['id']>;
  firstName: FormControl<SupportAgentFormRawValue['firstName']>;
  lastName: FormControl<SupportAgentFormRawValue['lastName']>;
  email: FormControl<SupportAgentFormRawValue['email']>;
  phone: FormControl<SupportAgentFormRawValue['phone']>;
  skills: FormControl<SupportAgentFormRawValue['skills']>;
  languages: FormControl<SupportAgentFormRawValue['languages']>;
  specializations: FormControl<SupportAgentFormRawValue['specializations']>;
  maxConcurrentTickets: FormControl<SupportAgentFormRawValue['maxConcurrentTickets']>;
  currentTicketCount: FormControl<SupportAgentFormRawValue['currentTicketCount']>;
  status: FormControl<SupportAgentFormRawValue['status']>;
  shift: FormControl<SupportAgentFormRawValue['shift']>;
  timezone: FormControl<SupportAgentFormRawValue['timezone']>;
  averageResolutionTime: FormControl<SupportAgentFormRawValue['averageResolutionTime']>;
  customerSatisfactionRating: FormControl<SupportAgentFormRawValue['customerSatisfactionRating']>;
  totalTicketsResolved: FormControl<SupportAgentFormRawValue['totalTicketsResolved']>;
  escalationRate: FormControl<SupportAgentFormRawValue['escalationRate']>;
  hireDate: FormControl<SupportAgentFormRawValue['hireDate']>;
  lastLoginDate: FormControl<SupportAgentFormRawValue['lastLoginDate']>;
  isOnline: FormControl<SupportAgentFormRawValue['isOnline']>;
  isActive: FormControl<SupportAgentFormRawValue['isActive']>;
  createdDate: FormControl<SupportAgentFormRawValue['createdDate']>;
  updatedDate: FormControl<SupportAgentFormRawValue['updatedDate']>;
  geoLocationIds: FormControl<SupportAgentFormRawValue['geoLocationIds']>;
  user: FormControl<SupportAgentFormRawValue['user']>;
  createdBy: FormControl<SupportAgentFormRawValue['createdBy']>;
  modifiedBy: FormControl<SupportAgentFormRawValue['modifiedBy']>;
  team: FormControl<SupportAgentFormRawValue['team']>;
};

export type SupportAgentFormGroup = FormGroup<SupportAgentFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class SupportAgentFormService {
  createSupportAgentFormGroup(supportAgent: SupportAgentFormGroupInput = { id: null }): SupportAgentFormGroup {
    const supportAgentRawValue = this.convertSupportAgentToSupportAgentRawValue({
      ...this.getFormDefaults(),
      ...supportAgent,
    });
    return new FormGroup<SupportAgentFormGroupContent>({
      id: new FormControl(
        { value: supportAgentRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        }
      ),
      firstName: new FormControl(supportAgentRawValue.firstName, {
        validators: [Validators.required, Validators.maxLength(50)],
      }),
      lastName: new FormControl(supportAgentRawValue.lastName, {
        validators: [Validators.required, Validators.maxLength(50)],
      }),
      email: new FormControl(supportAgentRawValue.email, {
        validators: [Validators.required, Validators.maxLength(255)],
      }),
      phone: new FormControl(supportAgentRawValue.phone, {
        validators: [Validators.maxLength(20)],
      }),
      skills: new FormControl(supportAgentRawValue.skills),
      languages: new FormControl(supportAgentRawValue.languages),
      specializations: new FormControl(supportAgentRawValue.specializations),
      maxConcurrentTickets: new FormControl(supportAgentRawValue.maxConcurrentTickets, {
        validators: [Validators.min(1), Validators.max(50)],
      }),
      currentTicketCount: new FormControl(supportAgentRawValue.currentTicketCount, {
        validators: [Validators.min(0)],
      }),
      status: new FormControl(supportAgentRawValue.status, {
        validators: [Validators.required],
      }),
      shift: new FormControl(supportAgentRawValue.shift, {
        validators: [Validators.required],
      }),
      timezone: new FormControl(supportAgentRawValue.timezone, {
        validators: [Validators.maxLength(50)],
      }),
      averageResolutionTime: new FormControl(supportAgentRawValue.averageResolutionTime),
      customerSatisfactionRating: new FormControl(supportAgentRawValue.customerSatisfactionRating, {
        validators: [Validators.min(0), Validators.max(5)],
      }),
      totalTicketsResolved: new FormControl(supportAgentRawValue.totalTicketsResolved, {
        validators: [Validators.min(0)],
      }),
      escalationRate: new FormControl(supportAgentRawValue.escalationRate, {
        validators: [Validators.min(0), Validators.max(100)],
      }),
      hireDate: new FormControl(supportAgentRawValue.hireDate),
      lastLoginDate: new FormControl(supportAgentRawValue.lastLoginDate),
      isOnline: new FormControl(supportAgentRawValue.isOnline, {
        validators: [Validators.required],
      }),
      isActive: new FormControl(supportAgentRawValue.isActive, {
        validators: [Validators.required],
      }),
      createdDate: new FormControl(supportAgentRawValue.createdDate, {
        validators: [Validators.required],
      }),
      updatedDate: new FormControl(supportAgentRawValue.updatedDate),
      geoLocationIds: new FormControl(supportAgentRawValue.geoLocationIds),
      user: new FormControl(supportAgentRawValue.user),
      createdBy: new FormControl(supportAgentRawValue.createdBy, {
        validators: [Validators.required],
      }),
      modifiedBy: new FormControl(supportAgentRawValue.modifiedBy),
      team: new FormControl(supportAgentRawValue.team),
    });
  }

  getSupportAgent(form: SupportAgentFormGroup): ISupportAgent | NewSupportAgent {
    return this.convertSupportAgentRawValueToSupportAgent(form.getRawValue() as SupportAgentFormRawValue | NewSupportAgentFormRawValue);
  }

  resetForm(form: SupportAgentFormGroup, supportAgent: SupportAgentFormGroupInput): void {
    const supportAgentRawValue = this.convertSupportAgentToSupportAgentRawValue({ ...this.getFormDefaults(), ...supportAgent });
    form.reset(
      {
        ...supportAgentRawValue,
        id: { value: supportAgentRawValue.id, disabled: true },
      } as any /* cast to workaround https://github.com/angular/angular/issues/46458 */
    );
  }

  private getFormDefaults(): SupportAgentFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      lastLoginDate: currentTime,
      isOnline: false,
      isActive: false,
      createdDate: currentTime,
      updatedDate: currentTime,
    };
  }

  private convertSupportAgentRawValueToSupportAgent(
    rawSupportAgent: SupportAgentFormRawValue | NewSupportAgentFormRawValue
  ): ISupportAgent | NewSupportAgent {
    return {
      ...rawSupportAgent,
      lastLoginDate: dayjs(rawSupportAgent.lastLoginDate, DATE_TIME_FORMAT),
      createdDate: dayjs(rawSupportAgent.createdDate, DATE_TIME_FORMAT),
      updatedDate: dayjs(rawSupportAgent.updatedDate, DATE_TIME_FORMAT),
    };
  }

  private convertSupportAgentToSupportAgentRawValue(
    supportAgent: ISupportAgent | (Partial<NewSupportAgent> & SupportAgentFormDefaults)
  ): SupportAgentFormRawValue | PartialWithRequiredKeyOf<NewSupportAgentFormRawValue> {
    return {
      ...supportAgent,
      lastLoginDate: supportAgent.lastLoginDate ? supportAgent.lastLoginDate.format(DATE_TIME_FORMAT) : undefined,
      createdDate: supportAgent.createdDate ? supportAgent.createdDate.format(DATE_TIME_FORMAT) : undefined,
      updatedDate: supportAgent.updatedDate ? supportAgent.updatedDate.format(DATE_TIME_FORMAT) : undefined,
    };
  }
}
