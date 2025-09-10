import { Injectable } from '@angular/core';
import { FormGroup, FormControl, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';
import { DATE_TIME_FORMAT } from 'app/config/input.constants';
import { IChatMessage, NewChatMessage } from '../chat-message.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IChatMessage for edit and NewChatMessageFormGroupInput for create.
 */
type ChatMessageFormGroupInput = IChatMessage | PartialWithRequiredKeyOf<NewChatMessage>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends IChatMessage | NewChatMessage> = Omit<T, 'messageTime' | 'readTime'> & {
  messageTime?: string | null;
  readTime?: string | null;
};

type ChatMessageFormRawValue = FormValueOf<IChatMessage>;

type NewChatMessageFormRawValue = FormValueOf<NewChatMessage>;

type ChatMessageFormDefaults = Pick<NewChatMessage, 'id' | 'messageTime' | 'isRead' | 'readTime' | 'isSystemMessage' | 'isActive'>;

type ChatMessageFormGroupContent = {
  id: FormControl<ChatMessageFormRawValue['id'] | NewChatMessage['id']>;
  messageText: FormControl<ChatMessageFormRawValue['messageText']>;
  senderType: FormControl<ChatMessageFormRawValue['senderType']>;
  senderName: FormControl<ChatMessageFormRawValue['senderName']>;
  messageTime: FormControl<ChatMessageFormRawValue['messageTime']>;
  isRead: FormControl<ChatMessageFormRawValue['isRead']>;
  readTime: FormControl<ChatMessageFormRawValue['readTime']>;
  attachments: FormControl<ChatMessageFormRawValue['attachments']>;
  isSystemMessage: FormControl<ChatMessageFormRawValue['isSystemMessage']>;
  messageSequence: FormControl<ChatMessageFormRawValue['messageSequence']>;
  isActive: FormControl<ChatMessageFormRawValue['isActive']>;
  createdBy: FormControl<ChatMessageFormRawValue['createdBy']>;
  modifiedBy: FormControl<ChatMessageFormRawValue['modifiedBy']>;
  sender: FormControl<ChatMessageFormRawValue['sender']>;
  session: FormControl<ChatMessageFormRawValue['session']>;
};

export type ChatMessageFormGroup = FormGroup<ChatMessageFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class ChatMessageFormService {
  createChatMessageFormGroup(chatMessage: ChatMessageFormGroupInput = { id: null }): ChatMessageFormGroup {
    const chatMessageRawValue = this.convertChatMessageToChatMessageRawValue({
      ...this.getFormDefaults(),
      ...chatMessage,
    });
    return new FormGroup<ChatMessageFormGroupContent>({
      id: new FormControl(
        { value: chatMessageRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        }
      ),
      messageText: new FormControl(chatMessageRawValue.messageText, {
        validators: [Validators.required, Validators.maxLength(1000)],
      }),
      senderType: new FormControl(chatMessageRawValue.senderType, {
        validators: [Validators.required],
      }),
      senderName: new FormControl(chatMessageRawValue.senderName, {
        validators: [Validators.maxLength(100)],
      }),
      messageTime: new FormControl(chatMessageRawValue.messageTime, {
        validators: [Validators.required],
      }),
      isRead: new FormControl(chatMessageRawValue.isRead, {
        validators: [Validators.required],
      }),
      readTime: new FormControl(chatMessageRawValue.readTime),
      attachments: new FormControl(chatMessageRawValue.attachments),
      isSystemMessage: new FormControl(chatMessageRawValue.isSystemMessage, {
        validators: [Validators.required],
      }),
      messageSequence: new FormControl(chatMessageRawValue.messageSequence, {
        validators: [Validators.min(1)],
      }),
      isActive: new FormControl(chatMessageRawValue.isActive, {
        validators: [Validators.required],
      }),
      createdBy: new FormControl(chatMessageRawValue.createdBy, {
        validators: [Validators.required],
      }),
      modifiedBy: new FormControl(chatMessageRawValue.modifiedBy),
      sender: new FormControl(chatMessageRawValue.sender),
      session: new FormControl(chatMessageRawValue.session),
    });
  }

  getChatMessage(form: ChatMessageFormGroup): IChatMessage | NewChatMessage {
    return this.convertChatMessageRawValueToChatMessage(form.getRawValue() as ChatMessageFormRawValue | NewChatMessageFormRawValue);
  }

  resetForm(form: ChatMessageFormGroup, chatMessage: ChatMessageFormGroupInput): void {
    const chatMessageRawValue = this.convertChatMessageToChatMessageRawValue({ ...this.getFormDefaults(), ...chatMessage });
    form.reset(
      {
        ...chatMessageRawValue,
        id: { value: chatMessageRawValue.id, disabled: true },
      } as any /* cast to workaround https://github.com/angular/angular/issues/46458 */
    );
  }

  private getFormDefaults(): ChatMessageFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      messageTime: currentTime,
      isRead: false,
      readTime: currentTime,
      isSystemMessage: false,
      isActive: false,
    };
  }

  private convertChatMessageRawValueToChatMessage(
    rawChatMessage: ChatMessageFormRawValue | NewChatMessageFormRawValue
  ): IChatMessage | NewChatMessage {
    return {
      ...rawChatMessage,
      messageTime: dayjs(rawChatMessage.messageTime, DATE_TIME_FORMAT),
      readTime: dayjs(rawChatMessage.readTime, DATE_TIME_FORMAT),
    };
  }

  private convertChatMessageToChatMessageRawValue(
    chatMessage: IChatMessage | (Partial<NewChatMessage> & ChatMessageFormDefaults)
  ): ChatMessageFormRawValue | PartialWithRequiredKeyOf<NewChatMessageFormRawValue> {
    return {
      ...chatMessage,
      messageTime: chatMessage.messageTime ? chatMessage.messageTime.format(DATE_TIME_FORMAT) : undefined,
      readTime: chatMessage.readTime ? chatMessage.readTime.format(DATE_TIME_FORMAT) : undefined,
    };
  }
}
