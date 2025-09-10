import { Injectable } from '@angular/core';
import { FormGroup, FormControl, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';
import { DATE_TIME_FORMAT } from 'app/config/input.constants';
import { ITicketEscalation, NewTicketEscalation } from '../ticket-escalation.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts ITicketEscalation for edit and NewTicketEscalationFormGroupInput for create.
 */
type TicketEscalationFormGroupInput = ITicketEscalation | PartialWithRequiredKeyOf<NewTicketEscalation>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends ITicketEscalation | NewTicketEscalation> = Omit<T, 'escalatedDate' | 'acknowledgedDate' | 'resolvedDate'> & {
  escalatedDate?: string | null;
  acknowledgedDate?: string | null;
  resolvedDate?: string | null;
};

type TicketEscalationFormRawValue = FormValueOf<ITicketEscalation>;

type NewTicketEscalationFormRawValue = FormValueOf<NewTicketEscalation>;

type TicketEscalationFormDefaults = Pick<NewTicketEscalation, 'id' | 'escalatedDate' | 'acknowledgedDate' | 'resolvedDate' | 'isActive'>;

type TicketEscalationFormGroupContent = {
  id: FormControl<TicketEscalationFormRawValue['id'] | NewTicketEscalation['id']>;
  escalationReason: FormControl<TicketEscalationFormRawValue['escalationReason']>;
  escalationLevel: FormControl<TicketEscalationFormRawValue['escalationLevel']>;
  description: FormControl<TicketEscalationFormRawValue['description']>;
  priority: FormControl<TicketEscalationFormRawValue['priority']>;
  escalatedDate: FormControl<TicketEscalationFormRawValue['escalatedDate']>;
  acknowledgedDate: FormControl<TicketEscalationFormRawValue['acknowledgedDate']>;
  resolvedDate: FormControl<TicketEscalationFormRawValue['resolvedDate']>;
  notes: FormControl<TicketEscalationFormRawValue['notes']>;
  isActive: FormControl<TicketEscalationFormRawValue['isActive']>;
  createdBy: FormControl<TicketEscalationFormRawValue['createdBy']>;
  modifiedBy: FormControl<TicketEscalationFormRawValue['modifiedBy']>;
  escalatedByUser: FormControl<TicketEscalationFormRawValue['escalatedByUser']>;
  acknowledgedByUser: FormControl<TicketEscalationFormRawValue['acknowledgedByUser']>;
  ticket: FormControl<TicketEscalationFormRawValue['ticket']>;
};

export type TicketEscalationFormGroup = FormGroup<TicketEscalationFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class TicketEscalationFormService {
  createTicketEscalationFormGroup(ticketEscalation: TicketEscalationFormGroupInput = { id: null }): TicketEscalationFormGroup {
    const ticketEscalationRawValue = this.convertTicketEscalationToTicketEscalationRawValue({
      ...this.getFormDefaults(),
      ...ticketEscalation,
    });
    return new FormGroup<TicketEscalationFormGroupContent>({
      id: new FormControl(
        { value: ticketEscalationRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        }
      ),
      escalationReason: new FormControl(ticketEscalationRawValue.escalationReason, {
        validators: [Validators.required],
      }),
      escalationLevel: new FormControl(ticketEscalationRawValue.escalationLevel, {
        validators: [Validators.min(1), Validators.max(5)],
      }),
      description: new FormControl(ticketEscalationRawValue.description, {
        validators: [Validators.maxLength(1000)],
      }),
      priority: new FormControl(ticketEscalationRawValue.priority, {
        validators: [Validators.required],
      }),
      escalatedDate: new FormControl(ticketEscalationRawValue.escalatedDate, {
        validators: [Validators.required],
      }),
      acknowledgedDate: new FormControl(ticketEscalationRawValue.acknowledgedDate),
      resolvedDate: new FormControl(ticketEscalationRawValue.resolvedDate),
      notes: new FormControl(ticketEscalationRawValue.notes, {
        validators: [Validators.maxLength(2000)],
      }),
      isActive: new FormControl(ticketEscalationRawValue.isActive, {
        validators: [Validators.required],
      }),
      createdBy: new FormControl(ticketEscalationRawValue.createdBy, {
        validators: [Validators.required],
      }),
      modifiedBy: new FormControl(ticketEscalationRawValue.modifiedBy),
      escalatedByUser: new FormControl(ticketEscalationRawValue.escalatedByUser),
      acknowledgedByUser: new FormControl(ticketEscalationRawValue.acknowledgedByUser),
      ticket: new FormControl(ticketEscalationRawValue.ticket),
    });
  }

  getTicketEscalation(form: TicketEscalationFormGroup): ITicketEscalation | NewTicketEscalation {
    return this.convertTicketEscalationRawValueToTicketEscalation(
      form.getRawValue() as TicketEscalationFormRawValue | NewTicketEscalationFormRawValue
    );
  }

  resetForm(form: TicketEscalationFormGroup, ticketEscalation: TicketEscalationFormGroupInput): void {
    const ticketEscalationRawValue = this.convertTicketEscalationToTicketEscalationRawValue({
      ...this.getFormDefaults(),
      ...ticketEscalation,
    });
    form.reset(
      {
        ...ticketEscalationRawValue,
        id: { value: ticketEscalationRawValue.id, disabled: true },
      } as any /* cast to workaround https://github.com/angular/angular/issues/46458 */
    );
  }

  private getFormDefaults(): TicketEscalationFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      escalatedDate: currentTime,
      acknowledgedDate: currentTime,
      resolvedDate: currentTime,
      isActive: false,
    };
  }

  private convertTicketEscalationRawValueToTicketEscalation(
    rawTicketEscalation: TicketEscalationFormRawValue | NewTicketEscalationFormRawValue
  ): ITicketEscalation | NewTicketEscalation {
    return {
      ...rawTicketEscalation,
      escalatedDate: dayjs(rawTicketEscalation.escalatedDate, DATE_TIME_FORMAT),
      acknowledgedDate: dayjs(rawTicketEscalation.acknowledgedDate, DATE_TIME_FORMAT),
      resolvedDate: dayjs(rawTicketEscalation.resolvedDate, DATE_TIME_FORMAT),
    };
  }

  private convertTicketEscalationToTicketEscalationRawValue(
    ticketEscalation: ITicketEscalation | (Partial<NewTicketEscalation> & TicketEscalationFormDefaults)
  ): TicketEscalationFormRawValue | PartialWithRequiredKeyOf<NewTicketEscalationFormRawValue> {
    return {
      ...ticketEscalation,
      escalatedDate: ticketEscalation.escalatedDate ? ticketEscalation.escalatedDate.format(DATE_TIME_FORMAT) : undefined,
      acknowledgedDate: ticketEscalation.acknowledgedDate ? ticketEscalation.acknowledgedDate.format(DATE_TIME_FORMAT) : undefined,
      resolvedDate: ticketEscalation.resolvedDate ? ticketEscalation.resolvedDate.format(DATE_TIME_FORMAT) : undefined,
    };
  }
}
