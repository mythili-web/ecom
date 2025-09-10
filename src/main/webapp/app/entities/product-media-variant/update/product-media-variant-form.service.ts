import { Injectable } from '@angular/core';
import { FormGroup, FormControl, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';
import { DATE_TIME_FORMAT } from 'app/config/input.constants';
import { IProductMediaVariant, NewProductMediaVariant } from '../product-media-variant.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IProductMediaVariant for edit and NewProductMediaVariantFormGroupInput for create.
 */
type ProductMediaVariantFormGroupInput = IProductMediaVariant | PartialWithRequiredKeyOf<NewProductMediaVariant>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends IProductMediaVariant | NewProductMediaVariant> = Omit<T, 'createdDate' | 'modifiedDate'> & {
  createdDate?: string | null;
  modifiedDate?: string | null;
};

type ProductMediaVariantFormRawValue = FormValueOf<IProductMediaVariant>;

type NewProductMediaVariantFormRawValue = FormValueOf<NewProductMediaVariant>;

type ProductMediaVariantFormDefaults = Pick<NewProductMediaVariant, 'id' | 'isMain' | 'createdDate' | 'modifiedDate'>;

type ProductMediaVariantFormGroupContent = {
  id: FormControl<ProductMediaVariantFormRawValue['id'] | NewProductMediaVariant['id']>;
  variantAttributeValues: FormControl<ProductMediaVariantFormRawValue['variantAttributeValues']>;
  isMain: FormControl<ProductMediaVariantFormRawValue['isMain']>;
  sortOrder: FormControl<ProductMediaVariantFormRawValue['sortOrder']>;
  createdDate: FormControl<ProductMediaVariantFormRawValue['createdDate']>;
  modifiedDate: FormControl<ProductMediaVariantFormRawValue['modifiedDate']>;
  createdBy: FormControl<ProductMediaVariantFormRawValue['createdBy']>;
  modifiedBy: FormControl<ProductMediaVariantFormRawValue['modifiedBy']>;
  media: FormControl<ProductMediaVariantFormRawValue['media']>;
  variant: FormControl<ProductMediaVariantFormRawValue['variant']>;
};

export type ProductMediaVariantFormGroup = FormGroup<ProductMediaVariantFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class ProductMediaVariantFormService {
  createProductMediaVariantFormGroup(productMediaVariant: ProductMediaVariantFormGroupInput = { id: null }): ProductMediaVariantFormGroup {
    const productMediaVariantRawValue = this.convertProductMediaVariantToProductMediaVariantRawValue({
      ...this.getFormDefaults(),
      ...productMediaVariant,
    });
    return new FormGroup<ProductMediaVariantFormGroupContent>({
      id: new FormControl(
        { value: productMediaVariantRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        }
      ),
      variantAttributeValues: new FormControl(productMediaVariantRawValue.variantAttributeValues, {
        validators: [Validators.required],
      }),
      isMain: new FormControl(productMediaVariantRawValue.isMain),
      sortOrder: new FormControl(productMediaVariantRawValue.sortOrder),
      createdDate: new FormControl(productMediaVariantRawValue.createdDate, {
        validators: [Validators.required],
      }),
      modifiedDate: new FormControl(productMediaVariantRawValue.modifiedDate),
      createdBy: new FormControl(productMediaVariantRawValue.createdBy, {
        validators: [Validators.required],
      }),
      modifiedBy: new FormControl(productMediaVariantRawValue.modifiedBy),
      media: new FormControl(productMediaVariantRawValue.media),
      variant: new FormControl(productMediaVariantRawValue.variant),
    });
  }

  getProductMediaVariant(form: ProductMediaVariantFormGroup): IProductMediaVariant | NewProductMediaVariant {
    return this.convertProductMediaVariantRawValueToProductMediaVariant(
      form.getRawValue() as ProductMediaVariantFormRawValue | NewProductMediaVariantFormRawValue
    );
  }

  resetForm(form: ProductMediaVariantFormGroup, productMediaVariant: ProductMediaVariantFormGroupInput): void {
    const productMediaVariantRawValue = this.convertProductMediaVariantToProductMediaVariantRawValue({
      ...this.getFormDefaults(),
      ...productMediaVariant,
    });
    form.reset(
      {
        ...productMediaVariantRawValue,
        id: { value: productMediaVariantRawValue.id, disabled: true },
      } as any /* cast to workaround https://github.com/angular/angular/issues/46458 */
    );
  }

  private getFormDefaults(): ProductMediaVariantFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      isMain: false,
      createdDate: currentTime,
      modifiedDate: currentTime,
    };
  }

  private convertProductMediaVariantRawValueToProductMediaVariant(
    rawProductMediaVariant: ProductMediaVariantFormRawValue | NewProductMediaVariantFormRawValue
  ): IProductMediaVariant | NewProductMediaVariant {
    return {
      ...rawProductMediaVariant,
      createdDate: dayjs(rawProductMediaVariant.createdDate, DATE_TIME_FORMAT),
      modifiedDate: dayjs(rawProductMediaVariant.modifiedDate, DATE_TIME_FORMAT),
    };
  }

  private convertProductMediaVariantToProductMediaVariantRawValue(
    productMediaVariant: IProductMediaVariant | (Partial<NewProductMediaVariant> & ProductMediaVariantFormDefaults)
  ): ProductMediaVariantFormRawValue | PartialWithRequiredKeyOf<NewProductMediaVariantFormRawValue> {
    return {
      ...productMediaVariant,
      createdDate: productMediaVariant.createdDate ? productMediaVariant.createdDate.format(DATE_TIME_FORMAT) : undefined,
      modifiedDate: productMediaVariant.modifiedDate ? productMediaVariant.modifiedDate.format(DATE_TIME_FORMAT) : undefined,
    };
  }
}
