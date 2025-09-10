import { Injectable } from '@angular/core';
import { FormGroup, FormControl, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';
import { DATE_TIME_FORMAT } from 'app/config/input.constants';
import { ISupportTicket, NewSupportTicket } from '../support-ticket.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts ISupportTicket for edit and NewSupportTicketFormGroupInput for create.
 */
type SupportTicketFormGroupInput = ISupportTicket | PartialWithRequiredKeyOf<NewSupportTicket>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends ISupportTicket | NewSupportTicket> = Omit<
  T,
  'estimatedResolutionTime' | 'actualResolutionTime' | 'lastActivity' | 'createdDate' | 'updatedDate' | 'resolvedDate' | 'closedDate'
> & {
  estimatedResolutionTime?: string | null;
  actualResolutionTime?: string | null;
  lastActivity?: string | null;
  createdDate?: string | null;
  updatedDate?: string | null;
  resolvedDate?: string | null;
  closedDate?: string | null;
};

type SupportTicketFormRawValue = FormValueOf<ISupportTicket>;

type NewSupportTicketFormRawValue = FormValueOf<NewSupportTicket>;

type SupportTicketFormDefaults = Pick<
  NewSupportTicket,
  | 'id'
  | 'estimatedResolutionTime'
  | 'actualResolutionTime'
  | 'isEscalated'
  | 'lastActivity'
  | 'createdDate'
  | 'updatedDate'
  | 'resolvedDate'
  | 'closedDate'
  | 'isActive'
>;

type SupportTicketFormGroupContent = {
  id: FormControl<SupportTicketFormRawValue['id'] | NewSupportTicket['id']>;
  ticketNumber: FormControl<SupportTicketFormRawValue['ticketNumber']>;
  subject: FormControl<SupportTicketFormRawValue['subject']>;
  description: FormControl<SupportTicketFormRawValue['description']>;
  priority: FormControl<SupportTicketFormRawValue['priority']>;
  status: FormControl<SupportTicketFormRawValue['status']>;
  category: FormControl<SupportTicketFormRawValue['category']>;
  subCategory: FormControl<SupportTicketFormRawValue['subCategory']>;
  source: FormControl<SupportTicketFormRawValue['source']>;
  estimatedResolutionTime: FormControl<SupportTicketFormRawValue['estimatedResolutionTime']>;
  actualResolutionTime: FormControl<SupportTicketFormRawValue['actualResolutionTime']>;
  customerSatisfactionRating: FormControl<SupportTicketFormRawValue['customerSatisfactionRating']>;
  customerFeedback: FormControl<SupportTicketFormRawValue['customerFeedback']>;
  internalNotes: FormControl<SupportTicketFormRawValue['internalNotes']>;
  tags: FormControl<SupportTicketFormRawValue['tags']>;
  attachments: FormControl<SupportTicketFormRawValue['attachments']>;
  escalationLevel: FormControl<SupportTicketFormRawValue['escalationLevel']>;
  isEscalated: FormControl<SupportTicketFormRawValue['isEscalated']>;
  lastActivity: FormControl<SupportTicketFormRawValue['lastActivity']>;
  createdDate: FormControl<SupportTicketFormRawValue['createdDate']>;
  updatedDate: FormControl<SupportTicketFormRawValue['updatedDate']>;
  resolvedDate: FormControl<SupportTicketFormRawValue['resolvedDate']>;
  closedDate: FormControl<SupportTicketFormRawValue['closedDate']>;
  isActive: FormControl<SupportTicketFormRawValue['isActive']>;
  geoLocationId: FormControl<SupportTicketFormRawValue['geoLocationId']>;
  createdBy: FormControl<SupportTicketFormRawValue['createdBy']>;
  assignedAgent: FormControl<SupportTicketFormRawValue['assignedAgent']>;
  assignedTeam: FormControl<SupportTicketFormRawValue['assignedTeam']>;
  customer: FormControl<SupportTicketFormRawValue['customer']>;
  product: FormControl<SupportTicketFormRawValue['product']>;
  order: FormControl<SupportTicketFormRawValue['order']>;
};

export type SupportTicketFormGroup = FormGroup<SupportTicketFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class SupportTicketFormService {
  createSupportTicketFormGroup(supportTicket: SupportTicketFormGroupInput = { id: null }): SupportTicketFormGroup {
    const supportTicketRawValue = this.convertSupportTicketToSupportTicketRawValue({
      ...this.getFormDefaults(),
      ...supportTicket,
    });
    return new FormGroup<SupportTicketFormGroupContent>({
      id: new FormControl(
        { value: supportTicketRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        }
      ),
      ticketNumber: new FormControl(supportTicketRawValue.ticketNumber, {
        validators: [Validators.required, Validators.maxLength(20)],
      }),
      subject: new FormControl(supportTicketRawValue.subject, {
        validators: [Validators.required, Validators.maxLength(255)],
      }),
      description: new FormControl(supportTicketRawValue.description, {
        validators: [Validators.required, Validators.maxLength(2000)],
      }),
      priority: new FormControl(supportTicketRawValue.priority, {
        validators: [Validators.required],
      }),
      status: new FormControl(supportTicketRawValue.status, {
        validators: [Validators.required],
      }),
      category: new FormControl(supportTicketRawValue.category, {
        validators: [Validators.required],
      }),
      subCategory: new FormControl(supportTicketRawValue.subCategory, {
        validators: [Validators.maxLength(100)],
      }),
      source: new FormControl(supportTicketRawValue.source, {
        validators: [Validators.required],
      }),
      estimatedResolutionTime: new FormControl(supportTicketRawValue.estimatedResolutionTime),
      actualResolutionTime: new FormControl(supportTicketRawValue.actualResolutionTime),
      customerSatisfactionRating: new FormControl(supportTicketRawValue.customerSatisfactionRating, {
        validators: [Validators.min(1), Validators.max(5)],
      }),
      customerFeedback: new FormControl(supportTicketRawValue.customerFeedback, {
        validators: [Validators.maxLength(1000)],
      }),
      internalNotes: new FormControl(supportTicketRawValue.internalNotes, {
        validators: [Validators.maxLength(2000)],
      }),
      tags: new FormControl(supportTicketRawValue.tags),
      attachments: new FormControl(supportTicketRawValue.attachments),
      escalationLevel: new FormControl(supportTicketRawValue.escalationLevel, {
        validators: [Validators.min(1), Validators.max(5)],
      }),
      isEscalated: new FormControl(supportTicketRawValue.isEscalated, {
        validators: [Validators.required],
      }),
      lastActivity: new FormControl(supportTicketRawValue.lastActivity),
      createdDate: new FormControl(supportTicketRawValue.createdDate, {
        validators: [Validators.required],
      }),
      updatedDate: new FormControl(supportTicketRawValue.updatedDate),
      resolvedDate: new FormControl(supportTicketRawValue.resolvedDate),
      closedDate: new FormControl(supportTicketRawValue.closedDate),
      isActive: new FormControl(supportTicketRawValue.isActive, {
        validators: [Validators.required],
      }),
      geoLocationId: new FormControl(supportTicketRawValue.geoLocationId),
      createdBy: new FormControl(supportTicketRawValue.createdBy, {
        validators: [Validators.required],
      }),
      assignedAgent: new FormControl(supportTicketRawValue.assignedAgent),
      assignedTeam: new FormControl(supportTicketRawValue.assignedTeam),
      customer: new FormControl(supportTicketRawValue.customer),
      product: new FormControl(supportTicketRawValue.product),
      order: new FormControl(supportTicketRawValue.order),
    });
  }

  getSupportTicket(form: SupportTicketFormGroup): ISupportTicket | NewSupportTicket {
    return this.convertSupportTicketRawValueToSupportTicket(form.getRawValue() as SupportTicketFormRawValue | NewSupportTicketFormRawValue);
  }

  resetForm(form: SupportTicketFormGroup, supportTicket: SupportTicketFormGroupInput): void {
    const supportTicketRawValue = this.convertSupportTicketToSupportTicketRawValue({ ...this.getFormDefaults(), ...supportTicket });
    form.reset(
      {
        ...supportTicketRawValue,
        id: { value: supportTicketRawValue.id, disabled: true },
      } as any /* cast to workaround https://github.com/angular/angular/issues/46458 */
    );
  }

  private getFormDefaults(): SupportTicketFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      estimatedResolutionTime: currentTime,
      actualResolutionTime: currentTime,
      isEscalated: false,
      lastActivity: currentTime,
      createdDate: currentTime,
      updatedDate: currentTime,
      resolvedDate: currentTime,
      closedDate: currentTime,
      isActive: false,
    };
  }

  private convertSupportTicketRawValueToSupportTicket(
    rawSupportTicket: SupportTicketFormRawValue | NewSupportTicketFormRawValue
  ): ISupportTicket | NewSupportTicket {
    return {
      ...rawSupportTicket,
      estimatedResolutionTime: dayjs(rawSupportTicket.estimatedResolutionTime, DATE_TIME_FORMAT),
      actualResolutionTime: dayjs(rawSupportTicket.actualResolutionTime, DATE_TIME_FORMAT),
      lastActivity: dayjs(rawSupportTicket.lastActivity, DATE_TIME_FORMAT),
      createdDate: dayjs(rawSupportTicket.createdDate, DATE_TIME_FORMAT),
      updatedDate: dayjs(rawSupportTicket.updatedDate, DATE_TIME_FORMAT),
      resolvedDate: dayjs(rawSupportTicket.resolvedDate, DATE_TIME_FORMAT),
      closedDate: dayjs(rawSupportTicket.closedDate, DATE_TIME_FORMAT),
    };
  }

  private convertSupportTicketToSupportTicketRawValue(
    supportTicket: ISupportTicket | (Partial<NewSupportTicket> & SupportTicketFormDefaults)
  ): SupportTicketFormRawValue | PartialWithRequiredKeyOf<NewSupportTicketFormRawValue> {
    return {
      ...supportTicket,
      estimatedResolutionTime: supportTicket.estimatedResolutionTime
        ? supportTicket.estimatedResolutionTime.format(DATE_TIME_FORMAT)
        : undefined,
      actualResolutionTime: supportTicket.actualResolutionTime ? supportTicket.actualResolutionTime.format(DATE_TIME_FORMAT) : undefined,
      lastActivity: supportTicket.lastActivity ? supportTicket.lastActivity.format(DATE_TIME_FORMAT) : undefined,
      createdDate: supportTicket.createdDate ? supportTicket.createdDate.format(DATE_TIME_FORMAT) : undefined,
      updatedDate: supportTicket.updatedDate ? supportTicket.updatedDate.format(DATE_TIME_FORMAT) : undefined,
      resolvedDate: supportTicket.resolvedDate ? supportTicket.resolvedDate.format(DATE_TIME_FORMAT) : undefined,
      closedDate: supportTicket.closedDate ? supportTicket.closedDate.format(DATE_TIME_FORMAT) : undefined,
    };
  }
}
