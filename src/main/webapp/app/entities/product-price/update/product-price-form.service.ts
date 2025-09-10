import { Injectable } from '@angular/core';
import { FormGroup, FormControl, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';
import { DATE_TIME_FORMAT } from 'app/config/input.constants';
import { IProductPrice, NewProductPrice } from '../product-price.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IProductPrice for edit and NewProductPriceFormGroupInput for create.
 */
type ProductPriceFormGroupInput = IProductPrice | PartialWithRequiredKeyOf<NewProductPrice>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends IProductPrice | NewProductPrice> = Omit<T, 'startDate' | 'endDate' | 'createdDate' | 'modifiedDate'> & {
  startDate?: string | null;
  endDate?: string | null;
  createdDate?: string | null;
  modifiedDate?: string | null;
};

type ProductPriceFormRawValue = FormValueOf<IProductPrice>;

type NewProductPriceFormRawValue = FormValueOf<NewProductPrice>;

type ProductPriceFormDefaults = Pick<NewProductPrice, 'id' | 'isActive' | 'startDate' | 'endDate' | 'createdDate' | 'modifiedDate'>;

type ProductPriceFormGroupContent = {
  id: FormControl<ProductPriceFormRawValue['id'] | NewProductPrice['id']>;
  basePrice: FormControl<ProductPriceFormRawValue['basePrice']>;
  salePrice: FormControl<ProductPriceFormRawValue['salePrice']>;
  currency: FormControl<ProductPriceFormRawValue['currency']>;
  isActive: FormControl<ProductPriceFormRawValue['isActive']>;
  startDate: FormControl<ProductPriceFormRawValue['startDate']>;
  endDate: FormControl<ProductPriceFormRawValue['endDate']>;
  priceType: FormControl<ProductPriceFormRawValue['priceType']>;
  minimumQuantity: FormControl<ProductPriceFormRawValue['minimumQuantity']>;
  maximumQuantity: FormControl<ProductPriceFormRawValue['maximumQuantity']>;
  createdDate: FormControl<ProductPriceFormRawValue['createdDate']>;
  modifiedDate: FormControl<ProductPriceFormRawValue['modifiedDate']>;
  variant: FormControl<ProductPriceFormRawValue['variant']>;
  createdBy: FormControl<ProductPriceFormRawValue['createdBy']>;
  modifiedBy: FormControl<ProductPriceFormRawValue['modifiedBy']>;
  product: FormControl<ProductPriceFormRawValue['product']>;
  country: FormControl<ProductPriceFormRawValue['country']>;
  state: FormControl<ProductPriceFormRawValue['state']>;
};

export type ProductPriceFormGroup = FormGroup<ProductPriceFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class ProductPriceFormService {
  createProductPriceFormGroup(productPrice: ProductPriceFormGroupInput = { id: null }): ProductPriceFormGroup {
    const productPriceRawValue = this.convertProductPriceToProductPriceRawValue({
      ...this.getFormDefaults(),
      ...productPrice,
    });
    return new FormGroup<ProductPriceFormGroupContent>({
      id: new FormControl(
        { value: productPriceRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        }
      ),
      basePrice: new FormControl(productPriceRawValue.basePrice, {
        validators: [Validators.required, Validators.min(0)],
      }),
      salePrice: new FormControl(productPriceRawValue.salePrice, {
        validators: [Validators.min(0)],
      }),
      currency: new FormControl(productPriceRawValue.currency, {
        validators: [Validators.required, Validators.maxLength(3)],
      }),
      isActive: new FormControl(productPriceRawValue.isActive, {
        validators: [Validators.required],
      }),
      startDate: new FormControl(productPriceRawValue.startDate),
      endDate: new FormControl(productPriceRawValue.endDate),
      priceType: new FormControl(productPriceRawValue.priceType, {
        validators: [Validators.required],
      }),
      minimumQuantity: new FormControl(productPriceRawValue.minimumQuantity, {
        validators: [Validators.min(1)],
      }),
      maximumQuantity: new FormControl(productPriceRawValue.maximumQuantity),
      createdDate: new FormControl(productPriceRawValue.createdDate, {
        validators: [Validators.required],
      }),
      modifiedDate: new FormControl(productPriceRawValue.modifiedDate),
      variant: new FormControl(productPriceRawValue.variant),
      createdBy: new FormControl(productPriceRawValue.createdBy, {
        validators: [Validators.required],
      }),
      modifiedBy: new FormControl(productPriceRawValue.modifiedBy),
      product: new FormControl(productPriceRawValue.product),
      country: new FormControl(productPriceRawValue.country),
      state: new FormControl(productPriceRawValue.state),
    });
  }

  getProductPrice(form: ProductPriceFormGroup): IProductPrice | NewProductPrice {
    return this.convertProductPriceRawValueToProductPrice(form.getRawValue() as ProductPriceFormRawValue | NewProductPriceFormRawValue);
  }

  resetForm(form: ProductPriceFormGroup, productPrice: ProductPriceFormGroupInput): void {
    const productPriceRawValue = this.convertProductPriceToProductPriceRawValue({ ...this.getFormDefaults(), ...productPrice });
    form.reset(
      {
        ...productPriceRawValue,
        id: { value: productPriceRawValue.id, disabled: true },
      } as any /* cast to workaround https://github.com/angular/angular/issues/46458 */
    );
  }

  private getFormDefaults(): ProductPriceFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      isActive: false,
      startDate: currentTime,
      endDate: currentTime,
      createdDate: currentTime,
      modifiedDate: currentTime,
    };
  }

  private convertProductPriceRawValueToProductPrice(
    rawProductPrice: ProductPriceFormRawValue | NewProductPriceFormRawValue
  ): IProductPrice | NewProductPrice {
    return {
      ...rawProductPrice,
      startDate: dayjs(rawProductPrice.startDate, DATE_TIME_FORMAT),
      endDate: dayjs(rawProductPrice.endDate, DATE_TIME_FORMAT),
      createdDate: dayjs(rawProductPrice.createdDate, DATE_TIME_FORMAT),
      modifiedDate: dayjs(rawProductPrice.modifiedDate, DATE_TIME_FORMAT),
    };
  }

  private convertProductPriceToProductPriceRawValue(
    productPrice: IProductPrice | (Partial<NewProductPrice> & ProductPriceFormDefaults)
  ): ProductPriceFormRawValue | PartialWithRequiredKeyOf<NewProductPriceFormRawValue> {
    return {
      ...productPrice,
      startDate: productPrice.startDate ? productPrice.startDate.format(DATE_TIME_FORMAT) : undefined,
      endDate: productPrice.endDate ? productPrice.endDate.format(DATE_TIME_FORMAT) : undefined,
      createdDate: productPrice.createdDate ? productPrice.createdDate.format(DATE_TIME_FORMAT) : undefined,
      modifiedDate: productPrice.modifiedDate ? productPrice.modifiedDate.format(DATE_TIME_FORMAT) : undefined,
    };
  }
}
