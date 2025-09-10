import { Injectable } from '@angular/core';
import { FormGroup, FormControl, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';
import { DATE_TIME_FORMAT } from 'app/config/input.constants';
import { IContactForm, NewContactForm } from '../contact-form.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IContactForm for edit and NewContactFormFormGroupInput for create.
 */
type ContactFormFormGroupInput = IContactForm | PartialWithRequiredKeyOf<NewContactForm>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends IContactForm | NewContactForm> = Omit<T, 'submittedAt' | 'respondedAt' | 'createdDate' | 'modifiedDate'> & {
  submittedAt?: string | null;
  respondedAt?: string | null;
  createdDate?: string | null;
  modifiedDate?: string | null;
};

type ContactFormFormRawValue = FormValueOf<IContactForm>;

type NewContactFormFormRawValue = FormValueOf<NewContactForm>;

type ContactFormFormDefaults = Pick<NewContactForm, 'id' | 'submittedAt' | 'respondedAt' | 'createdDate' | 'modifiedDate'>;

type ContactFormFormGroupContent = {
  id: FormControl<ContactFormFormRawValue['id'] | NewContactForm['id']>;
  name: FormControl<ContactFormFormRawValue['name']>;
  email: FormControl<ContactFormFormRawValue['email']>;
  phone: FormControl<ContactFormFormRawValue['phone']>;
  subject: FormControl<ContactFormFormRawValue['subject']>;
  message: FormControl<ContactFormFormRawValue['message']>;
  type: FormControl<ContactFormFormRawValue['type']>;
  status: FormControl<ContactFormFormRawValue['status']>;
  priority: FormControl<ContactFormFormRawValue['priority']>;
  submittedAt: FormControl<ContactFormFormRawValue['submittedAt']>;
  respondedAt: FormControl<ContactFormFormRawValue['respondedAt']>;
  response: FormControl<ContactFormFormRawValue['response']>;
  ipAddress: FormControl<ContactFormFormRawValue['ipAddress']>;
  userAgent: FormControl<ContactFormFormRawValue['userAgent']>;
  source: FormControl<ContactFormFormRawValue['source']>;
  createdDate: FormControl<ContactFormFormRawValue['createdDate']>;
  modifiedDate: FormControl<ContactFormFormRawValue['modifiedDate']>;
  createdBy: FormControl<ContactFormFormRawValue['createdBy']>;
  modifiedBy: FormControl<ContactFormFormRawValue['modifiedBy']>;
  user: FormControl<ContactFormFormRawValue['user']>;
  assignedToUser: FormControl<ContactFormFormRawValue['assignedToUser']>;
};

export type ContactFormFormGroup = FormGroup<ContactFormFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class ContactFormFormService {
  createContactFormFormGroup(contactForm: ContactFormFormGroupInput = { id: null }): ContactFormFormGroup {
    const contactFormRawValue = this.convertContactFormToContactFormRawValue({
      ...this.getFormDefaults(),
      ...contactForm,
    });
    return new FormGroup<ContactFormFormGroupContent>({
      id: new FormControl(
        { value: contactFormRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        }
      ),
      name: new FormControl(contactFormRawValue.name, {
        validators: [Validators.required, Validators.maxLength(100)],
      }),
      email: new FormControl(contactFormRawValue.email, {
        validators: [Validators.required, Validators.maxLength(255)],
      }),
      phone: new FormControl(contactFormRawValue.phone, {
        validators: [Validators.maxLength(20)],
      }),
      subject: new FormControl(contactFormRawValue.subject, {
        validators: [Validators.required, Validators.maxLength(200)],
      }),
      message: new FormControl(contactFormRawValue.message, {
        validators: [Validators.required],
      }),
      type: new FormControl(contactFormRawValue.type, {
        validators: [Validators.required],
      }),
      status: new FormControl(contactFormRawValue.status, {
        validators: [Validators.required],
      }),
      priority: new FormControl(contactFormRawValue.priority),
      submittedAt: new FormControl(contactFormRawValue.submittedAt, {
        validators: [Validators.required],
      }),
      respondedAt: new FormControl(contactFormRawValue.respondedAt),
      response: new FormControl(contactFormRawValue.response),
      ipAddress: new FormControl(contactFormRawValue.ipAddress, {
        validators: [Validators.maxLength(45)],
      }),
      userAgent: new FormControl(contactFormRawValue.userAgent, {
        validators: [Validators.maxLength(500)],
      }),
      source: new FormControl(contactFormRawValue.source, {
        validators: [Validators.maxLength(50)],
      }),
      createdDate: new FormControl(contactFormRawValue.createdDate, {
        validators: [Validators.required],
      }),
      modifiedDate: new FormControl(contactFormRawValue.modifiedDate),
      createdBy: new FormControl(contactFormRawValue.createdBy, {
        validators: [Validators.required],
      }),
      modifiedBy: new FormControl(contactFormRawValue.modifiedBy),
      user: new FormControl(contactFormRawValue.user),
      assignedToUser: new FormControl(contactFormRawValue.assignedToUser),
    });
  }

  getContactForm(form: ContactFormFormGroup): IContactForm | NewContactForm {
    return this.convertContactFormRawValueToContactForm(form.getRawValue() as ContactFormFormRawValue | NewContactFormFormRawValue);
  }

  resetForm(form: ContactFormFormGroup, contactForm: ContactFormFormGroupInput): void {
    const contactFormRawValue = this.convertContactFormToContactFormRawValue({ ...this.getFormDefaults(), ...contactForm });
    form.reset(
      {
        ...contactFormRawValue,
        id: { value: contactFormRawValue.id, disabled: true },
      } as any /* cast to workaround https://github.com/angular/angular/issues/46458 */
    );
  }

  private getFormDefaults(): ContactFormFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      submittedAt: currentTime,
      respondedAt: currentTime,
      createdDate: currentTime,
      modifiedDate: currentTime,
    };
  }

  private convertContactFormRawValueToContactForm(
    rawContactForm: ContactFormFormRawValue | NewContactFormFormRawValue
  ): IContactForm | NewContactForm {
    return {
      ...rawContactForm,
      submittedAt: dayjs(rawContactForm.submittedAt, DATE_TIME_FORMAT),
      respondedAt: dayjs(rawContactForm.respondedAt, DATE_TIME_FORMAT),
      createdDate: dayjs(rawContactForm.createdDate, DATE_TIME_FORMAT),
      modifiedDate: dayjs(rawContactForm.modifiedDate, DATE_TIME_FORMAT),
    };
  }

  private convertContactFormToContactFormRawValue(
    contactForm: IContactForm | (Partial<NewContactForm> & ContactFormFormDefaults)
  ): ContactFormFormRawValue | PartialWithRequiredKeyOf<NewContactFormFormRawValue> {
    return {
      ...contactForm,
      submittedAt: contactForm.submittedAt ? contactForm.submittedAt.format(DATE_TIME_FORMAT) : undefined,
      respondedAt: contactForm.respondedAt ? contactForm.respondedAt.format(DATE_TIME_FORMAT) : undefined,
      createdDate: contactForm.createdDate ? contactForm.createdDate.format(DATE_TIME_FORMAT) : undefined,
      modifiedDate: contactForm.modifiedDate ? contactForm.modifiedDate.format(DATE_TIME_FORMAT) : undefined,
    };
  }
}
