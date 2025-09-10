import { Injectable } from '@angular/core';
import { FormGroup, FormControl, Validators } from '@angular/forms';

import { IFAQ, NewFAQ } from '../faq.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IFAQ for edit and NewFAQFormGroupInput for create.
 */
type FAQFormGroupInput = IFAQ | PartialWithRequiredKeyOf<NewFAQ>;

type FAQFormDefaults = Pick<NewFAQ, 'id' | 'isActive'>;

type FAQFormGroupContent = {
  id: FormControl<IFAQ['id'] | NewFAQ['id']>;
  question: FormControl<IFAQ['question']>;
  answer: FormControl<IFAQ['answer']>;
  category: FormControl<IFAQ['category']>;
  tags: FormControl<IFAQ['tags']>;
  isActive: FormControl<IFAQ['isActive']>;
  viewCount: FormControl<IFAQ['viewCount']>;
  helpfulCount: FormControl<IFAQ['helpfulCount']>;
  sortOrder: FormControl<IFAQ['sortOrder']>;
  language: FormControl<IFAQ['language']>;
};

export type FAQFormGroup = FormGroup<FAQFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class FAQFormService {
  createFAQFormGroup(fAQ: FAQFormGroupInput = { id: null }): FAQFormGroup {
    const fAQRawValue = {
      ...this.getFormDefaults(),
      ...fAQ,
    };
    return new FormGroup<FAQFormGroupContent>({
      id: new FormControl(
        { value: fAQRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        }
      ),
      question: new FormControl(fAQRawValue.question, {
        validators: [Validators.required, Validators.maxLength(500)],
      }),
      answer: new FormControl(fAQRawValue.answer, {
        validators: [Validators.required],
      }),
      category: new FormControl(fAQRawValue.category, {
        validators: [Validators.maxLength(100)],
      }),
      tags: new FormControl(fAQRawValue.tags),
      isActive: new FormControl(fAQRawValue.isActive, {
        validators: [Validators.required],
      }),
      viewCount: new FormControl(fAQRawValue.viewCount, {
        validators: [Validators.min(0)],
      }),
      helpfulCount: new FormControl(fAQRawValue.helpfulCount, {
        validators: [Validators.min(0)],
      }),
      sortOrder: new FormControl(fAQRawValue.sortOrder),
      language: new FormControl(fAQRawValue.language, {
        validators: [Validators.maxLength(5)],
      }),
    });
  }

  getFAQ(form: FAQFormGroup): IFAQ | NewFAQ {
    return form.getRawValue() as IFAQ | NewFAQ;
  }

  resetForm(form: FAQFormGroup, fAQ: FAQFormGroupInput): void {
    const fAQRawValue = { ...this.getFormDefaults(), ...fAQ };
    form.reset(
      {
        ...fAQRawValue,
        id: { value: fAQRawValue.id, disabled: true },
      } as any /* cast to workaround https://github.com/angular/angular/issues/46458 */
    );
  }

  private getFormDefaults(): FAQFormDefaults {
    return {
      id: null,
      isActive: false,
    };
  }
}
