import { Injectable } from '@angular/core';
import { FormGroup, FormControl, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';
import { DATE_TIME_FORMAT } from 'app/config/input.constants';
import { ISupportMetrics, NewSupportMetrics } from '../support-metrics.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts ISupportMetrics for edit and NewSupportMetricsFormGroupInput for create.
 */
type SupportMetricsFormGroupInput = ISupportMetrics | PartialWithRequiredKeyOf<NewSupportMetrics>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends ISupportMetrics | NewSupportMetrics> = Omit<T, 'createdDate'> & {
  createdDate?: string | null;
};

type SupportMetricsFormRawValue = FormValueOf<ISupportMetrics>;

type NewSupportMetricsFormRawValue = FormValueOf<NewSupportMetrics>;

type SupportMetricsFormDefaults = Pick<NewSupportMetrics, 'id' | 'createdDate' | 'isActive'>;

type SupportMetricsFormGroupContent = {
  id: FormControl<SupportMetricsFormRawValue['id'] | NewSupportMetrics['id']>;
  metricDate: FormControl<SupportMetricsFormRawValue['metricDate']>;
  totalTickets: FormControl<SupportMetricsFormRawValue['totalTickets']>;
  resolvedTickets: FormControl<SupportMetricsFormRawValue['resolvedTickets']>;
  pendingTickets: FormControl<SupportMetricsFormRawValue['pendingTickets']>;
  escalatedTickets: FormControl<SupportMetricsFormRawValue['escalatedTickets']>;
  averageResolutionTime: FormControl<SupportMetricsFormRawValue['averageResolutionTime']>;
  averageResponseTime: FormControl<SupportMetricsFormRawValue['averageResponseTime']>;
  firstContactResolutionRate: FormControl<SupportMetricsFormRawValue['firstContactResolutionRate']>;
  customerSatisfactionScore: FormControl<SupportMetricsFormRawValue['customerSatisfactionScore']>;
  chatSessions: FormControl<SupportMetricsFormRawValue['chatSessions']>;
  averageChatDuration: FormControl<SupportMetricsFormRawValue['averageChatDuration']>;
  chatAbandonmentRate: FormControl<SupportMetricsFormRawValue['chatAbandonmentRate']>;
  kbArticleViews: FormControl<SupportMetricsFormRawValue['kbArticleViews']>;
  kbArticleRating: FormControl<SupportMetricsFormRawValue['kbArticleRating']>;
  createdDate: FormControl<SupportMetricsFormRawValue['createdDate']>;
  isActive: FormControl<SupportMetricsFormRawValue['isActive']>;
  createdBy: FormControl<SupportMetricsFormRawValue['createdBy']>;
  modifiedBy: FormControl<SupportMetricsFormRawValue['modifiedBy']>;
  agent: FormControl<SupportMetricsFormRawValue['agent']>;
  team: FormControl<SupportMetricsFormRawValue['team']>;
};

export type SupportMetricsFormGroup = FormGroup<SupportMetricsFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class SupportMetricsFormService {
  createSupportMetricsFormGroup(supportMetrics: SupportMetricsFormGroupInput = { id: null }): SupportMetricsFormGroup {
    const supportMetricsRawValue = this.convertSupportMetricsToSupportMetricsRawValue({
      ...this.getFormDefaults(),
      ...supportMetrics,
    });
    return new FormGroup<SupportMetricsFormGroupContent>({
      id: new FormControl(
        { value: supportMetricsRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        }
      ),
      metricDate: new FormControl(supportMetricsRawValue.metricDate, {
        validators: [Validators.required],
      }),
      totalTickets: new FormControl(supportMetricsRawValue.totalTickets, {
        validators: [Validators.min(0)],
      }),
      resolvedTickets: new FormControl(supportMetricsRawValue.resolvedTickets, {
        validators: [Validators.min(0)],
      }),
      pendingTickets: new FormControl(supportMetricsRawValue.pendingTickets, {
        validators: [Validators.min(0)],
      }),
      escalatedTickets: new FormControl(supportMetricsRawValue.escalatedTickets, {
        validators: [Validators.min(0)],
      }),
      averageResolutionTime: new FormControl(supportMetricsRawValue.averageResolutionTime),
      averageResponseTime: new FormControl(supportMetricsRawValue.averageResponseTime),
      firstContactResolutionRate: new FormControl(supportMetricsRawValue.firstContactResolutionRate, {
        validators: [Validators.min(0), Validators.max(100)],
      }),
      customerSatisfactionScore: new FormControl(supportMetricsRawValue.customerSatisfactionScore, {
        validators: [Validators.min(0), Validators.max(5)],
      }),
      chatSessions: new FormControl(supportMetricsRawValue.chatSessions, {
        validators: [Validators.min(0)],
      }),
      averageChatDuration: new FormControl(supportMetricsRawValue.averageChatDuration),
      chatAbandonmentRate: new FormControl(supportMetricsRawValue.chatAbandonmentRate, {
        validators: [Validators.min(0), Validators.max(100)],
      }),
      kbArticleViews: new FormControl(supportMetricsRawValue.kbArticleViews, {
        validators: [Validators.min(0)],
      }),
      kbArticleRating: new FormControl(supportMetricsRawValue.kbArticleRating, {
        validators: [Validators.min(0), Validators.max(5)],
      }),
      createdDate: new FormControl(supportMetricsRawValue.createdDate, {
        validators: [Validators.required],
      }),
      isActive: new FormControl(supportMetricsRawValue.isActive, {
        validators: [Validators.required],
      }),
      createdBy: new FormControl(supportMetricsRawValue.createdBy, {
        validators: [Validators.required],
      }),
      modifiedBy: new FormControl(supportMetricsRawValue.modifiedBy),
      agent: new FormControl(supportMetricsRawValue.agent),
      team: new FormControl(supportMetricsRawValue.team),
    });
  }

  getSupportMetrics(form: SupportMetricsFormGroup): ISupportMetrics | NewSupportMetrics {
    return this.convertSupportMetricsRawValueToSupportMetrics(
      form.getRawValue() as SupportMetricsFormRawValue | NewSupportMetricsFormRawValue
    );
  }

  resetForm(form: SupportMetricsFormGroup, supportMetrics: SupportMetricsFormGroupInput): void {
    const supportMetricsRawValue = this.convertSupportMetricsToSupportMetricsRawValue({ ...this.getFormDefaults(), ...supportMetrics });
    form.reset(
      {
        ...supportMetricsRawValue,
        id: { value: supportMetricsRawValue.id, disabled: true },
      } as any /* cast to workaround https://github.com/angular/angular/issues/46458 */
    );
  }

  private getFormDefaults(): SupportMetricsFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      createdDate: currentTime,
      isActive: false,
    };
  }

  private convertSupportMetricsRawValueToSupportMetrics(
    rawSupportMetrics: SupportMetricsFormRawValue | NewSupportMetricsFormRawValue
  ): ISupportMetrics | NewSupportMetrics {
    return {
      ...rawSupportMetrics,
      createdDate: dayjs(rawSupportMetrics.createdDate, DATE_TIME_FORMAT),
    };
  }

  private convertSupportMetricsToSupportMetricsRawValue(
    supportMetrics: ISupportMetrics | (Partial<NewSupportMetrics> & SupportMetricsFormDefaults)
  ): SupportMetricsFormRawValue | PartialWithRequiredKeyOf<NewSupportMetricsFormRawValue> {
    return {
      ...supportMetrics,
      createdDate: supportMetrics.createdDate ? supportMetrics.createdDate.format(DATE_TIME_FORMAT) : undefined,
    };
  }
}
