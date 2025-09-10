import { Injectable } from '@angular/core';
import { FormGroup, FormControl, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';
import { DATE_TIME_FORMAT } from 'app/config/input.constants';
import { IReviewResponse, NewReviewResponse } from '../review-response.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IReviewResponse for edit and NewReviewResponseFormGroupInput for create.
 */
type ReviewResponseFormGroupInput = IReviewResponse | PartialWithRequiredKeyOf<NewReviewResponse>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends IReviewResponse | NewReviewResponse> = Omit<T, 'responseDate'> & {
  responseDate?: string | null;
};

type ReviewResponseFormRawValue = FormValueOf<IReviewResponse>;

type NewReviewResponseFormRawValue = FormValueOf<NewReviewResponse>;

type ReviewResponseFormDefaults = Pick<NewReviewResponse, 'id' | 'responseDate' | 'isPublic'>;

type ReviewResponseFormGroupContent = {
  id: FormControl<ReviewResponseFormRawValue['id'] | NewReviewResponse['id']>;
  response: FormControl<ReviewResponseFormRawValue['response']>;
  responseDate: FormControl<ReviewResponseFormRawValue['responseDate']>;
  responderType: FormControl<ReviewResponseFormRawValue['responderType']>;
  isPublic: FormControl<ReviewResponseFormRawValue['isPublic']>;
  user: FormControl<ReviewResponseFormRawValue['user']>;
  review: FormControl<ReviewResponseFormRawValue['review']>;
};

export type ReviewResponseFormGroup = FormGroup<ReviewResponseFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class ReviewResponseFormService {
  createReviewResponseFormGroup(reviewResponse: ReviewResponseFormGroupInput = { id: null }): ReviewResponseFormGroup {
    const reviewResponseRawValue = this.convertReviewResponseToReviewResponseRawValue({
      ...this.getFormDefaults(),
      ...reviewResponse,
    });
    return new FormGroup<ReviewResponseFormGroupContent>({
      id: new FormControl(
        { value: reviewResponseRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        }
      ),
      response: new FormControl(reviewResponseRawValue.response, {
        validators: [Validators.required],
      }),
      responseDate: new FormControl(reviewResponseRawValue.responseDate, {
        validators: [Validators.required],
      }),
      responderType: new FormControl(reviewResponseRawValue.responderType, {
        validators: [Validators.required],
      }),
      isPublic: new FormControl(reviewResponseRawValue.isPublic),
      user: new FormControl(reviewResponseRawValue.user),
      review: new FormControl(reviewResponseRawValue.review),
    });
  }

  getReviewResponse(form: ReviewResponseFormGroup): IReviewResponse | NewReviewResponse {
    return this.convertReviewResponseRawValueToReviewResponse(
      form.getRawValue() as ReviewResponseFormRawValue | NewReviewResponseFormRawValue
    );
  }

  resetForm(form: ReviewResponseFormGroup, reviewResponse: ReviewResponseFormGroupInput): void {
    const reviewResponseRawValue = this.convertReviewResponseToReviewResponseRawValue({ ...this.getFormDefaults(), ...reviewResponse });
    form.reset(
      {
        ...reviewResponseRawValue,
        id: { value: reviewResponseRawValue.id, disabled: true },
      } as any /* cast to workaround https://github.com/angular/angular/issues/46458 */
    );
  }

  private getFormDefaults(): ReviewResponseFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      responseDate: currentTime,
      isPublic: false,
    };
  }

  private convertReviewResponseRawValueToReviewResponse(
    rawReviewResponse: ReviewResponseFormRawValue | NewReviewResponseFormRawValue
  ): IReviewResponse | NewReviewResponse {
    return {
      ...rawReviewResponse,
      responseDate: dayjs(rawReviewResponse.responseDate, DATE_TIME_FORMAT),
    };
  }

  private convertReviewResponseToReviewResponseRawValue(
    reviewResponse: IReviewResponse | (Partial<NewReviewResponse> & ReviewResponseFormDefaults)
  ): ReviewResponseFormRawValue | PartialWithRequiredKeyOf<NewReviewResponseFormRawValue> {
    return {
      ...reviewResponse,
      responseDate: reviewResponse.responseDate ? reviewResponse.responseDate.format(DATE_TIME_FORMAT) : undefined,
    };
  }
}
