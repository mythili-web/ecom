import { Injectable } from '@angular/core';
import { FormGroup, FormControl, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';
import { DATE_TIME_FORMAT } from 'app/config/input.constants';
import { IProductMedia, NewProductMedia } from '../product-media.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IProductMedia for edit and NewProductMediaFormGroupInput for create.
 */
type ProductMediaFormGroupInput = IProductMedia | PartialWithRequiredKeyOf<NewProductMedia>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends IProductMedia | NewProductMedia> = Omit<T, 'createdDate' | 'modifiedDate'> & {
  createdDate?: string | null;
  modifiedDate?: string | null;
};

type ProductMediaFormRawValue = FormValueOf<IProductMedia>;

type NewProductMediaFormRawValue = FormValueOf<NewProductMedia>;

type ProductMediaFormDefaults = Pick<NewProductMedia, 'id' | 'isMain' | 'isActive' | 'isVariantSpecific' | 'createdDate' | 'modifiedDate'>;

type ProductMediaFormGroupContent = {
  id: FormControl<ProductMediaFormRawValue['id'] | NewProductMedia['id']>;
  mediaUrl: FormControl<ProductMediaFormRawValue['mediaUrl']>;
  mediaType: FormControl<ProductMediaFormRawValue['mediaType']>;
  altText: FormControl<ProductMediaFormRawValue['altText']>;
  title: FormControl<ProductMediaFormRawValue['title']>;
  description: FormControl<ProductMediaFormRawValue['description']>;
  isMain: FormControl<ProductMediaFormRawValue['isMain']>;
  sortOrder: FormControl<ProductMediaFormRawValue['sortOrder']>;
  fileSize: FormControl<ProductMediaFormRawValue['fileSize']>;
  mimeType: FormControl<ProductMediaFormRawValue['mimeType']>;
  width: FormControl<ProductMediaFormRawValue['width']>;
  height: FormControl<ProductMediaFormRawValue['height']>;
  duration: FormControl<ProductMediaFormRawValue['duration']>;
  thumbnailUrl: FormControl<ProductMediaFormRawValue['thumbnailUrl']>;
  isActive: FormControl<ProductMediaFormRawValue['isActive']>;
  isVariantSpecific: FormControl<ProductMediaFormRawValue['isVariantSpecific']>;
  createdDate: FormControl<ProductMediaFormRawValue['createdDate']>;
  modifiedDate: FormControl<ProductMediaFormRawValue['modifiedDate']>;
  createdBy: FormControl<ProductMediaFormRawValue['createdBy']>;
  modifiedBy: FormControl<ProductMediaFormRawValue['modifiedBy']>;
  product: FormControl<ProductMediaFormRawValue['product']>;
};

export type ProductMediaFormGroup = FormGroup<ProductMediaFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class ProductMediaFormService {
  createProductMediaFormGroup(productMedia: ProductMediaFormGroupInput = { id: null }): ProductMediaFormGroup {
    const productMediaRawValue = this.convertProductMediaToProductMediaRawValue({
      ...this.getFormDefaults(),
      ...productMedia,
    });
    return new FormGroup<ProductMediaFormGroupContent>({
      id: new FormControl(
        { value: productMediaRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        }
      ),
      mediaUrl: new FormControl(productMediaRawValue.mediaUrl, {
        validators: [Validators.required],
      }),
      mediaType: new FormControl(productMediaRawValue.mediaType, {
        validators: [Validators.required],
      }),
      altText: new FormControl(productMediaRawValue.altText, {
        validators: [Validators.maxLength(200)],
      }),
      title: new FormControl(productMediaRawValue.title, {
        validators: [Validators.maxLength(100)],
      }),
      description: new FormControl(productMediaRawValue.description, {
        validators: [Validators.maxLength(500)],
      }),
      isMain: new FormControl(productMediaRawValue.isMain),
      sortOrder: new FormControl(productMediaRawValue.sortOrder),
      fileSize: new FormControl(productMediaRawValue.fileSize),
      mimeType: new FormControl(productMediaRawValue.mimeType, {
        validators: [Validators.maxLength(100)],
      }),
      width: new FormControl(productMediaRawValue.width),
      height: new FormControl(productMediaRawValue.height),
      duration: new FormControl(productMediaRawValue.duration),
      thumbnailUrl: new FormControl(productMediaRawValue.thumbnailUrl),
      isActive: new FormControl(productMediaRawValue.isActive, {
        validators: [Validators.required],
      }),
      isVariantSpecific: new FormControl(productMediaRawValue.isVariantSpecific),
      createdDate: new FormControl(productMediaRawValue.createdDate, {
        validators: [Validators.required],
      }),
      modifiedDate: new FormControl(productMediaRawValue.modifiedDate),
      createdBy: new FormControl(productMediaRawValue.createdBy, {
        validators: [Validators.required],
      }),
      modifiedBy: new FormControl(productMediaRawValue.modifiedBy),
      product: new FormControl(productMediaRawValue.product),
    });
  }

  getProductMedia(form: ProductMediaFormGroup): IProductMedia | NewProductMedia {
    return this.convertProductMediaRawValueToProductMedia(form.getRawValue() as ProductMediaFormRawValue | NewProductMediaFormRawValue);
  }

  resetForm(form: ProductMediaFormGroup, productMedia: ProductMediaFormGroupInput): void {
    const productMediaRawValue = this.convertProductMediaToProductMediaRawValue({ ...this.getFormDefaults(), ...productMedia });
    form.reset(
      {
        ...productMediaRawValue,
        id: { value: productMediaRawValue.id, disabled: true },
      } as any /* cast to workaround https://github.com/angular/angular/issues/46458 */
    );
  }

  private getFormDefaults(): ProductMediaFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      isMain: false,
      isActive: false,
      isVariantSpecific: false,
      createdDate: currentTime,
      modifiedDate: currentTime,
    };
  }

  private convertProductMediaRawValueToProductMedia(
    rawProductMedia: ProductMediaFormRawValue | NewProductMediaFormRawValue
  ): IProductMedia | NewProductMedia {
    return {
      ...rawProductMedia,
      createdDate: dayjs(rawProductMedia.createdDate, DATE_TIME_FORMAT),
      modifiedDate: dayjs(rawProductMedia.modifiedDate, DATE_TIME_FORMAT),
    };
  }

  private convertProductMediaToProductMediaRawValue(
    productMedia: IProductMedia | (Partial<NewProductMedia> & ProductMediaFormDefaults)
  ): ProductMediaFormRawValue | PartialWithRequiredKeyOf<NewProductMediaFormRawValue> {
    return {
      ...productMedia,
      createdDate: productMedia.createdDate ? productMedia.createdDate.format(DATE_TIME_FORMAT) : undefined,
      modifiedDate: productMedia.modifiedDate ? productMedia.modifiedDate.format(DATE_TIME_FORMAT) : undefined,
    };
  }
}
