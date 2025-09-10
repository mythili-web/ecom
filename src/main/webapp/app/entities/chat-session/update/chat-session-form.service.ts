import { Injectable } from '@angular/core';
import { FormGroup, FormControl, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';
import { DATE_TIME_FORMAT } from 'app/config/input.constants';
import { IChatSession, NewChatSession } from '../chat-session.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IChatSession for edit and NewChatSessionFormGroupInput for create.
 */
type ChatSessionFormGroupInput = IChatSession | PartialWithRequiredKeyOf<NewChatSession>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends IChatSession | NewChatSession> = Omit<T, 'startTime' | 'endTime' | 'createdDate' | 'updatedDate'> & {
  startTime?: string | null;
  endTime?: string | null;
  createdDate?: string | null;
  updatedDate?: string | null;
};

type ChatSessionFormRawValue = FormValueOf<IChatSession>;

type NewChatSessionFormRawValue = FormValueOf<NewChatSession>;

type ChatSessionFormDefaults = Pick<
  NewChatSession,
  'id' | 'startTime' | 'endTime' | 'isProactive' | 'isActive' | 'createdDate' | 'updatedDate'
>;

type ChatSessionFormGroupContent = {
  id: FormControl<ChatSessionFormRawValue['id'] | NewChatSession['id']>;
  sessionId: FormControl<ChatSessionFormRawValue['sessionId']>;
  sessionStatus: FormControl<ChatSessionFormRawValue['sessionStatus']>;
  startTime: FormControl<ChatSessionFormRawValue['startTime']>;
  endTime: FormControl<ChatSessionFormRawValue['endTime']>;
  waitTime: FormControl<ChatSessionFormRawValue['waitTime']>;
  responseTime: FormControl<ChatSessionFormRawValue['responseTime']>;
  customerSatisfactionRating: FormControl<ChatSessionFormRawValue['customerSatisfactionRating']>;
  chatTranscript: FormControl<ChatSessionFormRawValue['chatTranscript']>;
  tags: FormControl<ChatSessionFormRawValue['tags']>;
  transferCount: FormControl<ChatSessionFormRawValue['transferCount']>;
  transferReason: FormControl<ChatSessionFormRawValue['transferReason']>;
  isProactive: FormControl<ChatSessionFormRawValue['isProactive']>;
  source: FormControl<ChatSessionFormRawValue['source']>;
  ipAddress: FormControl<ChatSessionFormRawValue['ipAddress']>;
  userAgent: FormControl<ChatSessionFormRawValue['userAgent']>;
  referrerUrl: FormControl<ChatSessionFormRawValue['referrerUrl']>;
  geoLocationId: FormControl<ChatSessionFormRawValue['geoLocationId']>;
  language: FormControl<ChatSessionFormRawValue['language']>;
  isActive: FormControl<ChatSessionFormRawValue['isActive']>;
  createdDate: FormControl<ChatSessionFormRawValue['createdDate']>;
  updatedDate: FormControl<ChatSessionFormRawValue['updatedDate']>;
  createdBy: FormControl<ChatSessionFormRawValue['createdBy']>;
  modifiedBy: FormControl<ChatSessionFormRawValue['modifiedBy']>;
  customer: FormControl<ChatSessionFormRawValue['customer']>;
  agent: FormControl<ChatSessionFormRawValue['agent']>;
};

export type ChatSessionFormGroup = FormGroup<ChatSessionFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class ChatSessionFormService {
  createChatSessionFormGroup(chatSession: ChatSessionFormGroupInput = { id: null }): ChatSessionFormGroup {
    const chatSessionRawValue = this.convertChatSessionToChatSessionRawValue({
      ...this.getFormDefaults(),
      ...chatSession,
    });
    return new FormGroup<ChatSessionFormGroupContent>({
      id: new FormControl(
        { value: chatSessionRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        }
      ),
      sessionId: new FormControl(chatSessionRawValue.sessionId, {
        validators: [Validators.required, Validators.maxLength(50)],
      }),
      sessionStatus: new FormControl(chatSessionRawValue.sessionStatus, {
        validators: [Validators.required],
      }),
      startTime: new FormControl(chatSessionRawValue.startTime, {
        validators: [Validators.required],
      }),
      endTime: new FormControl(chatSessionRawValue.endTime),
      waitTime: new FormControl(chatSessionRawValue.waitTime, {
        validators: [Validators.min(0)],
      }),
      responseTime: new FormControl(chatSessionRawValue.responseTime, {
        validators: [Validators.min(0)],
      }),
      customerSatisfactionRating: new FormControl(chatSessionRawValue.customerSatisfactionRating, {
        validators: [Validators.min(1), Validators.max(5)],
      }),
      chatTranscript: new FormControl(chatSessionRawValue.chatTranscript, {
        validators: [Validators.maxLength(20000)],
      }),
      tags: new FormControl(chatSessionRawValue.tags),
      transferCount: new FormControl(chatSessionRawValue.transferCount, {
        validators: [Validators.min(0)],
      }),
      transferReason: new FormControl(chatSessionRawValue.transferReason, {
        validators: [Validators.maxLength(500)],
      }),
      isProactive: new FormControl(chatSessionRawValue.isProactive, {
        validators: [Validators.required],
      }),
      source: new FormControl(chatSessionRawValue.source, {
        validators: [Validators.required],
      }),
      ipAddress: new FormControl(chatSessionRawValue.ipAddress, {
        validators: [Validators.maxLength(45)],
      }),
      userAgent: new FormControl(chatSessionRawValue.userAgent, {
        validators: [Validators.maxLength(500)],
      }),
      referrerUrl: new FormControl(chatSessionRawValue.referrerUrl, {
        validators: [Validators.maxLength(1000)],
      }),
      geoLocationId: new FormControl(chatSessionRawValue.geoLocationId),
      language: new FormControl(chatSessionRawValue.language, {
        validators: [Validators.maxLength(10)],
      }),
      isActive: new FormControl(chatSessionRawValue.isActive, {
        validators: [Validators.required],
      }),
      createdDate: new FormControl(chatSessionRawValue.createdDate, {
        validators: [Validators.required],
      }),
      updatedDate: new FormControl(chatSessionRawValue.updatedDate),
      createdBy: new FormControl(chatSessionRawValue.createdBy, {
        validators: [Validators.required],
      }),
      modifiedBy: new FormControl(chatSessionRawValue.modifiedBy),
      customer: new FormControl(chatSessionRawValue.customer),
      agent: new FormControl(chatSessionRawValue.agent),
    });
  }

  getChatSession(form: ChatSessionFormGroup): IChatSession | NewChatSession {
    return this.convertChatSessionRawValueToChatSession(form.getRawValue() as ChatSessionFormRawValue | NewChatSessionFormRawValue);
  }

  resetForm(form: ChatSessionFormGroup, chatSession: ChatSessionFormGroupInput): void {
    const chatSessionRawValue = this.convertChatSessionToChatSessionRawValue({ ...this.getFormDefaults(), ...chatSession });
    form.reset(
      {
        ...chatSessionRawValue,
        id: { value: chatSessionRawValue.id, disabled: true },
      } as any /* cast to workaround https://github.com/angular/angular/issues/46458 */
    );
  }

  private getFormDefaults(): ChatSessionFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      startTime: currentTime,
      endTime: currentTime,
      isProactive: false,
      isActive: false,
      createdDate: currentTime,
      updatedDate: currentTime,
    };
  }

  private convertChatSessionRawValueToChatSession(
    rawChatSession: ChatSessionFormRawValue | NewChatSessionFormRawValue
  ): IChatSession | NewChatSession {
    return {
      ...rawChatSession,
      startTime: dayjs(rawChatSession.startTime, DATE_TIME_FORMAT),
      endTime: dayjs(rawChatSession.endTime, DATE_TIME_FORMAT),
      createdDate: dayjs(rawChatSession.createdDate, DATE_TIME_FORMAT),
      updatedDate: dayjs(rawChatSession.updatedDate, DATE_TIME_FORMAT),
    };
  }

  private convertChatSessionToChatSessionRawValue(
    chatSession: IChatSession | (Partial<NewChatSession> & ChatSessionFormDefaults)
  ): ChatSessionFormRawValue | PartialWithRequiredKeyOf<NewChatSessionFormRawValue> {
    return {
      ...chatSession,
      startTime: chatSession.startTime ? chatSession.startTime.format(DATE_TIME_FORMAT) : undefined,
      endTime: chatSession.endTime ? chatSession.endTime.format(DATE_TIME_FORMAT) : undefined,
      createdDate: chatSession.createdDate ? chatSession.createdDate.format(DATE_TIME_FORMAT) : undefined,
      updatedDate: chatSession.updatedDate ? chatSession.updatedDate.format(DATE_TIME_FORMAT) : undefined,
    };
  }
}
