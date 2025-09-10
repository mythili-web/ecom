import { Injectable } from '@angular/core';
import { FormGroup, FormControl, Validators } from '@angular/forms';

import { INotificationTemplate, NewNotificationTemplate } from '../notification-template.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts INotificationTemplate for edit and NewNotificationTemplateFormGroupInput for create.
 */
type NotificationTemplateFormGroupInput = INotificationTemplate | PartialWithRequiredKeyOf<NewNotificationTemplate>;

type NotificationTemplateFormDefaults = Pick<NewNotificationTemplate, 'id' | 'isActive'>;

type NotificationTemplateFormGroupContent = {
  id: FormControl<INotificationTemplate['id'] | NewNotificationTemplate['id']>;
  name: FormControl<INotificationTemplate['name']>;
  type: FormControl<INotificationTemplate['type']>;
  channel: FormControl<INotificationTemplate['channel']>;
  subject: FormControl<INotificationTemplate['subject']>;
  content: FormControl<INotificationTemplate['content']>;
  variables: FormControl<INotificationTemplate['variables']>;
  isActive: FormControl<INotificationTemplate['isActive']>;
  language: FormControl<INotificationTemplate['language']>;
};

export type NotificationTemplateFormGroup = FormGroup<NotificationTemplateFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class NotificationTemplateFormService {
  createNotificationTemplateFormGroup(
    notificationTemplate: NotificationTemplateFormGroupInput = { id: null }
  ): NotificationTemplateFormGroup {
    const notificationTemplateRawValue = {
      ...this.getFormDefaults(),
      ...notificationTemplate,
    };
    return new FormGroup<NotificationTemplateFormGroupContent>({
      id: new FormControl(
        { value: notificationTemplateRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        }
      ),
      name: new FormControl(notificationTemplateRawValue.name, {
        validators: [Validators.required, Validators.maxLength(100)],
      }),
      type: new FormControl(notificationTemplateRawValue.type, {
        validators: [Validators.required],
      }),
      channel: new FormControl(notificationTemplateRawValue.channel, {
        validators: [Validators.required],
      }),
      subject: new FormControl(notificationTemplateRawValue.subject, {
        validators: [Validators.maxLength(200)],
      }),
      content: new FormControl(notificationTemplateRawValue.content, {
        validators: [Validators.required],
      }),
      variables: new FormControl(notificationTemplateRawValue.variables),
      isActive: new FormControl(notificationTemplateRawValue.isActive, {
        validators: [Validators.required],
      }),
      language: new FormControl(notificationTemplateRawValue.language, {
        validators: [Validators.maxLength(5)],
      }),
    });
  }

  getNotificationTemplate(form: NotificationTemplateFormGroup): INotificationTemplate | NewNotificationTemplate {
    return form.getRawValue() as INotificationTemplate | NewNotificationTemplate;
  }

  resetForm(form: NotificationTemplateFormGroup, notificationTemplate: NotificationTemplateFormGroupInput): void {
    const notificationTemplateRawValue = { ...this.getFormDefaults(), ...notificationTemplate };
    form.reset(
      {
        ...notificationTemplateRawValue,
        id: { value: notificationTemplateRawValue.id, disabled: true },
      } as any /* cast to workaround https://github.com/angular/angular/issues/46458 */
    );
  }

  private getFormDefaults(): NotificationTemplateFormDefaults {
    return {
      id: null,
      isActive: false,
    };
  }
}
