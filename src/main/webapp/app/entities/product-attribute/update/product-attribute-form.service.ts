import { Injectable } from '@angular/core';
import { FormGroup, FormControl, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';
import { DATE_TIME_FORMAT } from 'app/config/input.constants';
import { IProductAttribute, NewProductAttribute } from '../product-attribute.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IProductAttribute for edit and NewProductAttributeFormGroupInput for create.
 */
type ProductAttributeFormGroupInput = IProductAttribute | PartialWithRequiredKeyOf<NewProductAttribute>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends IProductAttribute | NewProductAttribute> = Omit<T, 'createdDate' | 'modifiedDate'> & {
  createdDate?: string | null;
  modifiedDate?: string | null;
};

type ProductAttributeFormRawValue = FormValueOf<IProductAttribute>;

type NewProductAttributeFormRawValue = FormValueOf<NewProductAttribute>;

type ProductAttributeFormDefaults = Pick<NewProductAttribute, 'id' | 'isSearchable' | 'isFilterable' | 'createdDate' | 'modifiedDate'>;

type ProductAttributeFormGroupContent = {
  id: FormControl<ProductAttributeFormRawValue['id'] | NewProductAttribute['id']>;
  name: FormControl<ProductAttributeFormRawValue['name']>;
  value: FormControl<ProductAttributeFormRawValue['value']>;
  type: FormControl<ProductAttributeFormRawValue['type']>;
  isSearchable: FormControl<ProductAttributeFormRawValue['isSearchable']>;
  isFilterable: FormControl<ProductAttributeFormRawValue['isFilterable']>;
  sortOrder: FormControl<ProductAttributeFormRawValue['sortOrder']>;
  createdDate: FormControl<ProductAttributeFormRawValue['createdDate']>;
  modifiedDate: FormControl<ProductAttributeFormRawValue['modifiedDate']>;
  createdBy: FormControl<ProductAttributeFormRawValue['createdBy']>;
  modifiedBy: FormControl<ProductAttributeFormRawValue['modifiedBy']>;
  product: FormControl<ProductAttributeFormRawValue['product']>;
};

export type ProductAttributeFormGroup = FormGroup<ProductAttributeFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class ProductAttributeFormService {
  createProductAttributeFormGroup(productAttribute: ProductAttributeFormGroupInput = { id: null }): ProductAttributeFormGroup {
    const productAttributeRawValue = this.convertProductAttributeToProductAttributeRawValue({
      ...this.getFormDefaults(),
      ...productAttribute,
    });
    return new FormGroup<ProductAttributeFormGroupContent>({
      id: new FormControl(
        { value: productAttributeRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        }
      ),
      name: new FormControl(productAttributeRawValue.name, {
        validators: [Validators.required, Validators.maxLength(100)],
      }),
      value: new FormControl(productAttributeRawValue.value, {
        validators: [Validators.required, Validators.maxLength(500)],
      }),
      type: new FormControl(productAttributeRawValue.type, {
        validators: [Validators.required],
      }),
      isSearchable: new FormControl(productAttributeRawValue.isSearchable),
      isFilterable: new FormControl(productAttributeRawValue.isFilterable),
      sortOrder: new FormControl(productAttributeRawValue.sortOrder),
      createdDate: new FormControl(productAttributeRawValue.createdDate, {
        validators: [Validators.required],
      }),
      modifiedDate: new FormControl(productAttributeRawValue.modifiedDate),
      createdBy: new FormControl(productAttributeRawValue.createdBy, {
        validators: [Validators.required],
      }),
      modifiedBy: new FormControl(productAttributeRawValue.modifiedBy),
      product: new FormControl(productAttributeRawValue.product),
    });
  }

  getProductAttribute(form: ProductAttributeFormGroup): IProductAttribute | NewProductAttribute {
    return this.convertProductAttributeRawValueToProductAttribute(
      form.getRawValue() as ProductAttributeFormRawValue | NewProductAttributeFormRawValue
    );
  }

  resetForm(form: ProductAttributeFormGroup, productAttribute: ProductAttributeFormGroupInput): void {
    const productAttributeRawValue = this.convertProductAttributeToProductAttributeRawValue({
      ...this.getFormDefaults(),
      ...productAttribute,
    });
    form.reset(
      {
        ...productAttributeRawValue,
        id: { value: productAttributeRawValue.id, disabled: true },
      } as any /* cast to workaround https://github.com/angular/angular/issues/46458 */
    );
  }

  private getFormDefaults(): ProductAttributeFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      isSearchable: false,
      isFilterable: false,
      createdDate: currentTime,
      modifiedDate: currentTime,
    };
  }

  private convertProductAttributeRawValueToProductAttribute(
    rawProductAttribute: ProductAttributeFormRawValue | NewProductAttributeFormRawValue
  ): IProductAttribute | NewProductAttribute {
    return {
      ...rawProductAttribute,
      createdDate: dayjs(rawProductAttribute.createdDate, DATE_TIME_FORMAT),
      modifiedDate: dayjs(rawProductAttribute.modifiedDate, DATE_TIME_FORMAT),
    };
  }

  private convertProductAttributeToProductAttributeRawValue(
    productAttribute: IProductAttribute | (Partial<NewProductAttribute> & ProductAttributeFormDefaults)
  ): ProductAttributeFormRawValue | PartialWithRequiredKeyOf<NewProductAttributeFormRawValue> {
    return {
      ...productAttribute,
      createdDate: productAttribute.createdDate ? productAttribute.createdDate.format(DATE_TIME_FORMAT) : undefined,
      modifiedDate: productAttribute.modifiedDate ? productAttribute.modifiedDate.format(DATE_TIME_FORMAT) : undefined,
    };
  }
}
