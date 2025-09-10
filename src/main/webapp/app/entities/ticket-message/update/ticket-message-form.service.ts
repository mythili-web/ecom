import { Injectable } from '@angular/core';
import { FormGroup, FormControl, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';
import { DATE_TIME_FORMAT } from 'app/config/input.constants';
import { ITicketMessage, NewTicketMessage } from '../ticket-message.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts ITicketMessage for edit and NewTicketMessageFormGroupInput for create.
 */
type TicketMessageFormGroupInput = ITicketMessage | PartialWithRequiredKeyOf<NewTicketMessage>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends ITicketMessage | NewTicketMessage> = Omit<T, 'readDate' | 'editedDate' | 'createdDate'> & {
  readDate?: string | null;
  editedDate?: string | null;
  createdDate?: string | null;
};

type TicketMessageFormRawValue = FormValueOf<ITicketMessage>;

type NewTicketMessageFormRawValue = FormValueOf<NewTicketMessage>;

type TicketMessageFormDefaults = Pick<
  NewTicketMessage,
  'id' | 'isInternal' | 'readByCustomer' | 'readByAgent' | 'readDate' | 'isEdited' | 'editedDate' | 'createdDate' | 'isActive'
>;

type TicketMessageFormGroupContent = {
  id: FormControl<TicketMessageFormRawValue['id'] | NewTicketMessage['id']>;
  messageText: FormControl<TicketMessageFormRawValue['messageText']>;
  messageType: FormControl<TicketMessageFormRawValue['messageType']>;
  senderType: FormControl<TicketMessageFormRawValue['senderType']>;
  senderName: FormControl<TicketMessageFormRawValue['senderName']>;
  isInternal: FormControl<TicketMessageFormRawValue['isInternal']>;
  attachments: FormControl<TicketMessageFormRawValue['attachments']>;
  readByCustomer: FormControl<TicketMessageFormRawValue['readByCustomer']>;
  readByAgent: FormControl<TicketMessageFormRawValue['readByAgent']>;
  readDate: FormControl<TicketMessageFormRawValue['readDate']>;
  isEdited: FormControl<TicketMessageFormRawValue['isEdited']>;
  editedDate: FormControl<TicketMessageFormRawValue['editedDate']>;
  createdDate: FormControl<TicketMessageFormRawValue['createdDate']>;
  isActive: FormControl<TicketMessageFormRawValue['isActive']>;
  createdBy: FormControl<TicketMessageFormRawValue['createdBy']>;
  modifiedBy: FormControl<TicketMessageFormRawValue['modifiedBy']>;
  sender: FormControl<TicketMessageFormRawValue['sender']>;
  editedByUser: FormControl<TicketMessageFormRawValue['editedByUser']>;
  ticket: FormControl<TicketMessageFormRawValue['ticket']>;
};

export type TicketMessageFormGroup = FormGroup<TicketMessageFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class TicketMessageFormService {
  createTicketMessageFormGroup(ticketMessage: TicketMessageFormGroupInput = { id: null }): TicketMessageFormGroup {
    const ticketMessageRawValue = this.convertTicketMessageToTicketMessageRawValue({
      ...this.getFormDefaults(),
      ...ticketMessage,
    });
    return new FormGroup<TicketMessageFormGroupContent>({
      id: new FormControl(
        { value: ticketMessageRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        }
      ),
      messageText: new FormControl(ticketMessageRawValue.messageText, {
        validators: [Validators.required, Validators.maxLength(2000)],
      }),
      messageType: new FormControl(ticketMessageRawValue.messageType, {
        validators: [Validators.required],
      }),
      senderType: new FormControl(ticketMessageRawValue.senderType, {
        validators: [Validators.required],
      }),
      senderName: new FormControl(ticketMessageRawValue.senderName, {
        validators: [Validators.maxLength(100)],
      }),
      isInternal: new FormControl(ticketMessageRawValue.isInternal, {
        validators: [Validators.required],
      }),
      attachments: new FormControl(ticketMessageRawValue.attachments),
      readByCustomer: new FormControl(ticketMessageRawValue.readByCustomer, {
        validators: [Validators.required],
      }),
      readByAgent: new FormControl(ticketMessageRawValue.readByAgent, {
        validators: [Validators.required],
      }),
      readDate: new FormControl(ticketMessageRawValue.readDate),
      isEdited: new FormControl(ticketMessageRawValue.isEdited, {
        validators: [Validators.required],
      }),
      editedDate: new FormControl(ticketMessageRawValue.editedDate),
      createdDate: new FormControl(ticketMessageRawValue.createdDate, {
        validators: [Validators.required],
      }),
      isActive: new FormControl(ticketMessageRawValue.isActive, {
        validators: [Validators.required],
      }),
      createdBy: new FormControl(ticketMessageRawValue.createdBy, {
        validators: [Validators.required],
      }),
      modifiedBy: new FormControl(ticketMessageRawValue.modifiedBy),
      sender: new FormControl(ticketMessageRawValue.sender),
      editedByUser: new FormControl(ticketMessageRawValue.editedByUser),
      ticket: new FormControl(ticketMessageRawValue.ticket),
    });
  }

  getTicketMessage(form: TicketMessageFormGroup): ITicketMessage | NewTicketMessage {
    return this.convertTicketMessageRawValueToTicketMessage(form.getRawValue() as TicketMessageFormRawValue | NewTicketMessageFormRawValue);
  }

  resetForm(form: TicketMessageFormGroup, ticketMessage: TicketMessageFormGroupInput): void {
    const ticketMessageRawValue = this.convertTicketMessageToTicketMessageRawValue({ ...this.getFormDefaults(), ...ticketMessage });
    form.reset(
      {
        ...ticketMessageRawValue,
        id: { value: ticketMessageRawValue.id, disabled: true },
      } as any /* cast to workaround https://github.com/angular/angular/issues/46458 */
    );
  }

  private getFormDefaults(): TicketMessageFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      isInternal: false,
      readByCustomer: false,
      readByAgent: false,
      readDate: currentTime,
      isEdited: false,
      editedDate: currentTime,
      createdDate: currentTime,
      isActive: false,
    };
  }

  private convertTicketMessageRawValueToTicketMessage(
    rawTicketMessage: TicketMessageFormRawValue | NewTicketMessageFormRawValue
  ): ITicketMessage | NewTicketMessage {
    return {
      ...rawTicketMessage,
      readDate: dayjs(rawTicketMessage.readDate, DATE_TIME_FORMAT),
      editedDate: dayjs(rawTicketMessage.editedDate, DATE_TIME_FORMAT),
      createdDate: dayjs(rawTicketMessage.createdDate, DATE_TIME_FORMAT),
    };
  }

  private convertTicketMessageToTicketMessageRawValue(
    ticketMessage: ITicketMessage | (Partial<NewTicketMessage> & TicketMessageFormDefaults)
  ): TicketMessageFormRawValue | PartialWithRequiredKeyOf<NewTicketMessageFormRawValue> {
    return {
      ...ticketMessage,
      readDate: ticketMessage.readDate ? ticketMessage.readDate.format(DATE_TIME_FORMAT) : undefined,
      editedDate: ticketMessage.editedDate ? ticketMessage.editedDate.format(DATE_TIME_FORMAT) : undefined,
      createdDate: ticketMessage.createdDate ? ticketMessage.createdDate.format(DATE_TIME_FORMAT) : undefined,
    };
  }
}
