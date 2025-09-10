import { Injectable } from '@angular/core';
import { FormGroup, FormControl, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';
import { DATE_TIME_FORMAT } from 'app/config/input.constants';
import { IProductVariant, NewProductVariant } from '../product-variant.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IProductVariant for edit and NewProductVariantFormGroupInput for create.
 */
type ProductVariantFormGroupInput = IProductVariant | PartialWithRequiredKeyOf<NewProductVariant>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends IProductVariant | NewProductVariant> = Omit<T, 'createdDate' | 'modifiedDate'> & {
  createdDate?: string | null;
  modifiedDate?: string | null;
};

type ProductVariantFormRawValue = FormValueOf<IProductVariant>;

type NewProductVariantFormRawValue = FormValueOf<NewProductVariant>;

type ProductVariantFormDefaults = Pick<NewProductVariant, 'id' | 'isActive' | 'createdDate' | 'modifiedDate'>;

type ProductVariantFormGroupContent = {
  id: FormControl<ProductVariantFormRawValue['id'] | NewProductVariant['id']>;
  sku: FormControl<ProductVariantFormRawValue['sku']>;
  price: FormControl<ProductVariantFormRawValue['price']>;
  discountPrice: FormControl<ProductVariantFormRawValue['discountPrice']>;
  stockQuantity: FormControl<ProductVariantFormRawValue['stockQuantity']>;
  isActive: FormControl<ProductVariantFormRawValue['isActive']>;
  variantValues: FormControl<ProductVariantFormRawValue['variantValues']>;
  createdDate: FormControl<ProductVariantFormRawValue['createdDate']>;
  modifiedDate: FormControl<ProductVariantFormRawValue['modifiedDate']>;
  createdBy: FormControl<ProductVariantFormRawValue['createdBy']>;
  modifiedBy: FormControl<ProductVariantFormRawValue['modifiedBy']>;
  product: FormControl<ProductVariantFormRawValue['product']>;
};

export type ProductVariantFormGroup = FormGroup<ProductVariantFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class ProductVariantFormService {
  createProductVariantFormGroup(productVariant: ProductVariantFormGroupInput = { id: null }): ProductVariantFormGroup {
    const productVariantRawValue = this.convertProductVariantToProductVariantRawValue({
      ...this.getFormDefaults(),
      ...productVariant,
    });
    return new FormGroup<ProductVariantFormGroupContent>({
      id: new FormControl(
        { value: productVariantRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        }
      ),
      sku: new FormControl(productVariantRawValue.sku, {
        validators: [Validators.required, Validators.maxLength(50)],
      }),
      price: new FormControl(productVariantRawValue.price, {
        validators: [Validators.required, Validators.min(0)],
      }),
      discountPrice: new FormControl(productVariantRawValue.discountPrice, {
        validators: [Validators.min(0)],
      }),
      stockQuantity: new FormControl(productVariantRawValue.stockQuantity, {
        validators: [Validators.min(0)],
      }),
      isActive: new FormControl(productVariantRawValue.isActive, {
        validators: [Validators.required],
      }),
      variantValues: new FormControl(productVariantRawValue.variantValues),
      createdDate: new FormControl(productVariantRawValue.createdDate, {
        validators: [Validators.required],
      }),
      modifiedDate: new FormControl(productVariantRawValue.modifiedDate),
      createdBy: new FormControl(productVariantRawValue.createdBy, {
        validators: [Validators.required],
      }),
      modifiedBy: new FormControl(productVariantRawValue.modifiedBy),
      product: new FormControl(productVariantRawValue.product),
    });
  }

  getProductVariant(form: ProductVariantFormGroup): IProductVariant | NewProductVariant {
    return this.convertProductVariantRawValueToProductVariant(
      form.getRawValue() as ProductVariantFormRawValue | NewProductVariantFormRawValue
    );
  }

  resetForm(form: ProductVariantFormGroup, productVariant: ProductVariantFormGroupInput): void {
    const productVariantRawValue = this.convertProductVariantToProductVariantRawValue({ ...this.getFormDefaults(), ...productVariant });
    form.reset(
      {
        ...productVariantRawValue,
        id: { value: productVariantRawValue.id, disabled: true },
      } as any /* cast to workaround https://github.com/angular/angular/issues/46458 */
    );
  }

  private getFormDefaults(): ProductVariantFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      isActive: false,
      createdDate: currentTime,
      modifiedDate: currentTime,
    };
  }

  private convertProductVariantRawValueToProductVariant(
    rawProductVariant: ProductVariantFormRawValue | NewProductVariantFormRawValue
  ): IProductVariant | NewProductVariant {
    return {
      ...rawProductVariant,
      createdDate: dayjs(rawProductVariant.createdDate, DATE_TIME_FORMAT),
      modifiedDate: dayjs(rawProductVariant.modifiedDate, DATE_TIME_FORMAT),
    };
  }

  private convertProductVariantToProductVariantRawValue(
    productVariant: IProductVariant | (Partial<NewProductVariant> & ProductVariantFormDefaults)
  ): ProductVariantFormRawValue | PartialWithRequiredKeyOf<NewProductVariantFormRawValue> {
    return {
      ...productVariant,
      createdDate: productVariant.createdDate ? productVariant.createdDate.format(DATE_TIME_FORMAT) : undefined,
      modifiedDate: productVariant.modifiedDate ? productVariant.modifiedDate.format(DATE_TIME_FORMAT) : undefined,
    };
  }
}
