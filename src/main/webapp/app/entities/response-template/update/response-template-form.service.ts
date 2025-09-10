import { Injectable } from '@angular/core';
import { FormGroup, FormControl, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';
import { DATE_TIME_FORMAT } from 'app/config/input.constants';
import { IResponseTemplate, NewResponseTemplate } from '../response-template.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IResponseTemplate for edit and NewResponseTemplateFormGroupInput for create.
 */
type ResponseTemplateFormGroupInput = IResponseTemplate | PartialWithRequiredKeyOf<NewResponseTemplate>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends IResponseTemplate | NewResponseTemplate> = Omit<T, 'lastUsedDate' | 'createdDate' | 'updatedDate'> & {
  lastUsedDate?: string | null;
  createdDate?: string | null;
  updatedDate?: string | null;
};

type ResponseTemplateFormRawValue = FormValueOf<IResponseTemplate>;

type NewResponseTemplateFormRawValue = FormValueOf<NewResponseTemplate>;

type ResponseTemplateFormDefaults = Pick<
  NewResponseTemplate,
  'id' | 'isPublic' | 'lastUsedDate' | 'isActive' | 'createdDate' | 'updatedDate'
>;

type ResponseTemplateFormGroupContent = {
  id: FormControl<ResponseTemplateFormRawValue['id'] | NewResponseTemplate['id']>;
  templateName: FormControl<ResponseTemplateFormRawValue['templateName']>;
  subject: FormControl<ResponseTemplateFormRawValue['subject']>;
  content: FormControl<ResponseTemplateFormRawValue['content']>;
  templateType: FormControl<ResponseTemplateFormRawValue['templateType']>;
  category: FormControl<ResponseTemplateFormRawValue['category']>;
  language: FormControl<ResponseTemplateFormRawValue['language']>;
  isPublic: FormControl<ResponseTemplateFormRawValue['isPublic']>;
  usageCount: FormControl<ResponseTemplateFormRawValue['usageCount']>;
  lastUsedDate: FormControl<ResponseTemplateFormRawValue['lastUsedDate']>;
  tags: FormControl<ResponseTemplateFormRawValue['tags']>;
  variables: FormControl<ResponseTemplateFormRawValue['variables']>;
  isActive: FormControl<ResponseTemplateFormRawValue['isActive']>;
  createdDate: FormControl<ResponseTemplateFormRawValue['createdDate']>;
  updatedDate: FormControl<ResponseTemplateFormRawValue['updatedDate']>;
  createdBy: FormControl<ResponseTemplateFormRawValue['createdBy']>;
  modifiedBy: FormControl<ResponseTemplateFormRawValue['modifiedBy']>;
};

export type ResponseTemplateFormGroup = FormGroup<ResponseTemplateFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class ResponseTemplateFormService {
  createResponseTemplateFormGroup(responseTemplate: ResponseTemplateFormGroupInput = { id: null }): ResponseTemplateFormGroup {
    const responseTemplateRawValue = this.convertResponseTemplateToResponseTemplateRawValue({
      ...this.getFormDefaults(),
      ...responseTemplate,
    });
    return new FormGroup<ResponseTemplateFormGroupContent>({
      id: new FormControl(
        { value: responseTemplateRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        }
      ),
      templateName: new FormControl(responseTemplateRawValue.templateName, {
        validators: [Validators.required, Validators.maxLength(100)],
      }),
      subject: new FormControl(responseTemplateRawValue.subject, {
        validators: [Validators.maxLength(255)],
      }),
      content: new FormControl(responseTemplateRawValue.content, {
        validators: [Validators.required, Validators.maxLength(2000)],
      }),
      templateType: new FormControl(responseTemplateRawValue.templateType, {
        validators: [Validators.required],
      }),
      category: new FormControl(responseTemplateRawValue.category, {
        validators: [Validators.required],
      }),
      language: new FormControl(responseTemplateRawValue.language, {
        validators: [Validators.maxLength(10)],
      }),
      isPublic: new FormControl(responseTemplateRawValue.isPublic, {
        validators: [Validators.required],
      }),
      usageCount: new FormControl(responseTemplateRawValue.usageCount, {
        validators: [Validators.min(0)],
      }),
      lastUsedDate: new FormControl(responseTemplateRawValue.lastUsedDate),
      tags: new FormControl(responseTemplateRawValue.tags),
      variables: new FormControl(responseTemplateRawValue.variables),
      isActive: new FormControl(responseTemplateRawValue.isActive, {
        validators: [Validators.required],
      }),
      createdDate: new FormControl(responseTemplateRawValue.createdDate, {
        validators: [Validators.required],
      }),
      updatedDate: new FormControl(responseTemplateRawValue.updatedDate),
      createdBy: new FormControl(responseTemplateRawValue.createdBy, {
        validators: [Validators.required],
      }),
      modifiedBy: new FormControl(responseTemplateRawValue.modifiedBy),
    });
  }

  getResponseTemplate(form: ResponseTemplateFormGroup): IResponseTemplate | NewResponseTemplate {
    return this.convertResponseTemplateRawValueToResponseTemplate(
      form.getRawValue() as ResponseTemplateFormRawValue | NewResponseTemplateFormRawValue
    );
  }

  resetForm(form: ResponseTemplateFormGroup, responseTemplate: ResponseTemplateFormGroupInput): void {
    const responseTemplateRawValue = this.convertResponseTemplateToResponseTemplateRawValue({
      ...this.getFormDefaults(),
      ...responseTemplate,
    });
    form.reset(
      {
        ...responseTemplateRawValue,
        id: { value: responseTemplateRawValue.id, disabled: true },
      } as any /* cast to workaround https://github.com/angular/angular/issues/46458 */
    );
  }

  private getFormDefaults(): ResponseTemplateFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      isPublic: false,
      lastUsedDate: currentTime,
      isActive: false,
      createdDate: currentTime,
      updatedDate: currentTime,
    };
  }

  private convertResponseTemplateRawValueToResponseTemplate(
    rawResponseTemplate: ResponseTemplateFormRawValue | NewResponseTemplateFormRawValue
  ): IResponseTemplate | NewResponseTemplate {
    return {
      ...rawResponseTemplate,
      lastUsedDate: dayjs(rawResponseTemplate.lastUsedDate, DATE_TIME_FORMAT),
      createdDate: dayjs(rawResponseTemplate.createdDate, DATE_TIME_FORMAT),
      updatedDate: dayjs(rawResponseTemplate.updatedDate, DATE_TIME_FORMAT),
    };
  }

  private convertResponseTemplateToResponseTemplateRawValue(
    responseTemplate: IResponseTemplate | (Partial<NewResponseTemplate> & ResponseTemplateFormDefaults)
  ): ResponseTemplateFormRawValue | PartialWithRequiredKeyOf<NewResponseTemplateFormRawValue> {
    return {
      ...responseTemplate,
      lastUsedDate: responseTemplate.lastUsedDate ? responseTemplate.lastUsedDate.format(DATE_TIME_FORMAT) : undefined,
      createdDate: responseTemplate.createdDate ? responseTemplate.createdDate.format(DATE_TIME_FORMAT) : undefined,
      updatedDate: responseTemplate.updatedDate ? responseTemplate.updatedDate.format(DATE_TIME_FORMAT) : undefined,
    };
  }
}
