import { Injectable } from '@angular/core';
import { FormGroup, FormControl, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';
import { DATE_TIME_FORMAT } from 'app/config/input.constants';
import { INotification, NewNotification } from '../notification.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts INotification for edit and NewNotificationFormGroupInput for create.
 */
type NotificationFormGroupInput = INotification | PartialWithRequiredKeyOf<NewNotification>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends INotification | NewNotification> = Omit<T, 'scheduledAt' | 'sentAt' | 'readAt'> & {
  scheduledAt?: string | null;
  sentAt?: string | null;
  readAt?: string | null;
};

type NotificationFormRawValue = FormValueOf<INotification>;

type NewNotificationFormRawValue = FormValueOf<NewNotification>;

type NotificationFormDefaults = Pick<NewNotification, 'id' | 'scheduledAt' | 'sentAt' | 'readAt'>;

type NotificationFormGroupContent = {
  id: FormControl<NotificationFormRawValue['id'] | NewNotification['id']>;
  type: FormControl<NotificationFormRawValue['type']>;
  channel: FormControl<NotificationFormRawValue['channel']>;
  recipientType: FormControl<NotificationFormRawValue['recipientType']>;
  title: FormControl<NotificationFormRawValue['title']>;
  message: FormControl<NotificationFormRawValue['message']>;
  data: FormControl<NotificationFormRawValue['data']>;
  status: FormControl<NotificationFormRawValue['status']>;
  scheduledAt: FormControl<NotificationFormRawValue['scheduledAt']>;
  sentAt: FormControl<NotificationFormRawValue['sentAt']>;
  readAt: FormControl<NotificationFormRawValue['readAt']>;
  retryCount: FormControl<NotificationFormRawValue['retryCount']>;
  errorMessage: FormControl<NotificationFormRawValue['errorMessage']>;
  user: FormControl<NotificationFormRawValue['user']>;
  vendor: FormControl<NotificationFormRawValue['vendor']>;
};

export type NotificationFormGroup = FormGroup<NotificationFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class NotificationFormService {
  createNotificationFormGroup(notification: NotificationFormGroupInput = { id: null }): NotificationFormGroup {
    const notificationRawValue = this.convertNotificationToNotificationRawValue({
      ...this.getFormDefaults(),
      ...notification,
    });
    return new FormGroup<NotificationFormGroupContent>({
      id: new FormControl(
        { value: notificationRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        }
      ),
      type: new FormControl(notificationRawValue.type, {
        validators: [Validators.required],
      }),
      channel: new FormControl(notificationRawValue.channel, {
        validators: [Validators.required],
      }),
      recipientType: new FormControl(notificationRawValue.recipientType, {
        validators: [Validators.required],
      }),
      title: new FormControl(notificationRawValue.title, {
        validators: [Validators.required, Validators.maxLength(200)],
      }),
      message: new FormControl(notificationRawValue.message, {
        validators: [Validators.required],
      }),
      data: new FormControl(notificationRawValue.data),
      status: new FormControl(notificationRawValue.status, {
        validators: [Validators.required],
      }),
      scheduledAt: new FormControl(notificationRawValue.scheduledAt),
      sentAt: new FormControl(notificationRawValue.sentAt),
      readAt: new FormControl(notificationRawValue.readAt),
      retryCount: new FormControl(notificationRawValue.retryCount, {
        validators: [Validators.min(0)],
      }),
      errorMessage: new FormControl(notificationRawValue.errorMessage, {
        validators: [Validators.maxLength(500)],
      }),
      user: new FormControl(notificationRawValue.user),
      vendor: new FormControl(notificationRawValue.vendor),
    });
  }

  getNotification(form: NotificationFormGroup): INotification | NewNotification {
    return this.convertNotificationRawValueToNotification(form.getRawValue() as NotificationFormRawValue | NewNotificationFormRawValue);
  }

  resetForm(form: NotificationFormGroup, notification: NotificationFormGroupInput): void {
    const notificationRawValue = this.convertNotificationToNotificationRawValue({ ...this.getFormDefaults(), ...notification });
    form.reset(
      {
        ...notificationRawValue,
        id: { value: notificationRawValue.id, disabled: true },
      } as any /* cast to workaround https://github.com/angular/angular/issues/46458 */
    );
  }

  private getFormDefaults(): NotificationFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      scheduledAt: currentTime,
      sentAt: currentTime,
      readAt: currentTime,
    };
  }

  private convertNotificationRawValueToNotification(
    rawNotification: NotificationFormRawValue | NewNotificationFormRawValue
  ): INotification | NewNotification {
    return {
      ...rawNotification,
      scheduledAt: dayjs(rawNotification.scheduledAt, DATE_TIME_FORMAT),
      sentAt: dayjs(rawNotification.sentAt, DATE_TIME_FORMAT),
      readAt: dayjs(rawNotification.readAt, DATE_TIME_FORMAT),
    };
  }

  private convertNotificationToNotificationRawValue(
    notification: INotification | (Partial<NewNotification> & NotificationFormDefaults)
  ): NotificationFormRawValue | PartialWithRequiredKeyOf<NewNotificationFormRawValue> {
    return {
      ...notification,
      scheduledAt: notification.scheduledAt ? notification.scheduledAt.format(DATE_TIME_FORMAT) : undefined,
      sentAt: notification.sentAt ? notification.sentAt.format(DATE_TIME_FORMAT) : undefined,
      readAt: notification.readAt ? notification.readAt.format(DATE_TIME_FORMAT) : undefined,
    };
  }
}
