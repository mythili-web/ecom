import { Injectable } from '@angular/core';
import { FormGroup, FormControl, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';
import { DATE_TIME_FORMAT } from 'app/config/input.constants';
import { IProduct, NewProduct } from '../product.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IProduct for edit and NewProductFormGroupInput for create.
 */
type ProductFormGroupInput = IProduct | PartialWithRequiredKeyOf<NewProduct>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends IProduct | NewProduct> = Omit<T, 'createdDate' | 'modifiedDate'> & {
  createdDate?: string | null;
  modifiedDate?: string | null;
};

type ProductFormRawValue = FormValueOf<IProduct>;

type NewProductFormRawValue = FormValueOf<NewProduct>;

type ProductFormDefaults = Pick<
  NewProduct,
  'id' | 'isActive' | 'isFeatured' | 'isDigital' | 'isVirtual' | 'allowBackorder' | 'trackQuantity' | 'createdDate' | 'modifiedDate'
>;

type ProductFormGroupContent = {
  id: FormControl<ProductFormRawValue['id'] | NewProduct['id']>;
  name: FormControl<ProductFormRawValue['name']>;
  description: FormControl<ProductFormRawValue['description']>;
  shortDescription: FormControl<ProductFormRawValue['shortDescription']>;
  sku: FormControl<ProductFormRawValue['sku']>;
  barcode: FormControl<ProductFormRawValue['barcode']>;
  price: FormControl<ProductFormRawValue['price']>;
  discountPrice: FormControl<ProductFormRawValue['discountPrice']>;
  weight: FormControl<ProductFormRawValue['weight']>;
  dimensions: FormControl<ProductFormRawValue['dimensions']>;
  isActive: FormControl<ProductFormRawValue['isActive']>;
  isFeatured: FormControl<ProductFormRawValue['isFeatured']>;
  isDigital: FormControl<ProductFormRawValue['isDigital']>;
  isVirtual: FormControl<ProductFormRawValue['isVirtual']>;
  allowBackorder: FormControl<ProductFormRawValue['allowBackorder']>;
  trackQuantity: FormControl<ProductFormRawValue['trackQuantity']>;
  minimumQuantity: FormControl<ProductFormRawValue['minimumQuantity']>;
  maximumQuantity: FormControl<ProductFormRawValue['maximumQuantity']>;
  stockStatus: FormControl<ProductFormRawValue['stockStatus']>;
  visibility: FormControl<ProductFormRawValue['visibility']>;
  metaTitle: FormControl<ProductFormRawValue['metaTitle']>;
  metaDescription: FormControl<ProductFormRawValue['metaDescription']>;
  metaKeywords: FormControl<ProductFormRawValue['metaKeywords']>;
  tags: FormControl<ProductFormRawValue['tags']>;
  averageRating: FormControl<ProductFormRawValue['averageRating']>;
  totalReviews: FormControl<ProductFormRawValue['totalReviews']>;
  totalSales: FormControl<ProductFormRawValue['totalSales']>;
  createdDate: FormControl<ProductFormRawValue['createdDate']>;
  modifiedDate: FormControl<ProductFormRawValue['modifiedDate']>;
  createdBy: FormControl<ProductFormRawValue['createdBy']>;
  modifiedBy: FormControl<ProductFormRawValue['modifiedBy']>;
  category: FormControl<ProductFormRawValue['category']>;
  vendor: FormControl<ProductFormRawValue['vendor']>;
};

export type ProductFormGroup = FormGroup<ProductFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class ProductFormService {
  createProductFormGroup(product: ProductFormGroupInput = { id: null }): ProductFormGroup {
    const productRawValue = this.convertProductToProductRawValue({
      ...this.getFormDefaults(),
      ...product,
    });
    return new FormGroup<ProductFormGroupContent>({
      id: new FormControl(
        { value: productRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        }
      ),
      name: new FormControl(productRawValue.name, {
        validators: [Validators.required, Validators.maxLength(200)],
      }),
      description: new FormControl(productRawValue.description),
      shortDescription: new FormControl(productRawValue.shortDescription, {
        validators: [Validators.maxLength(500)],
      }),
      sku: new FormControl(productRawValue.sku, {
        validators: [Validators.required, Validators.maxLength(50)],
      }),
      barcode: new FormControl(productRawValue.barcode, {
        validators: [Validators.maxLength(50)],
      }),
      price: new FormControl(productRawValue.price, {
        validators: [Validators.required, Validators.min(0)],
      }),
      discountPrice: new FormControl(productRawValue.discountPrice, {
        validators: [Validators.min(0)],
      }),
      weight: new FormControl(productRawValue.weight),
      dimensions: new FormControl(productRawValue.dimensions, {
        validators: [Validators.maxLength(50)],
      }),
      isActive: new FormControl(productRawValue.isActive, {
        validators: [Validators.required],
      }),
      isFeatured: new FormControl(productRawValue.isFeatured),
      isDigital: new FormControl(productRawValue.isDigital),
      isVirtual: new FormControl(productRawValue.isVirtual),
      allowBackorder: new FormControl(productRawValue.allowBackorder),
      trackQuantity: new FormControl(productRawValue.trackQuantity),
      minimumQuantity: new FormControl(productRawValue.minimumQuantity, {
        validators: [Validators.min(0)],
      }),
      maximumQuantity: new FormControl(productRawValue.maximumQuantity, {
        validators: [Validators.min(1)],
      }),
      stockStatus: new FormControl(productRawValue.stockStatus),
      visibility: new FormControl(productRawValue.visibility),
      metaTitle: new FormControl(productRawValue.metaTitle, {
        validators: [Validators.maxLength(160)],
      }),
      metaDescription: new FormControl(productRawValue.metaDescription, {
        validators: [Validators.maxLength(320)],
      }),
      metaKeywords: new FormControl(productRawValue.metaKeywords, {
        validators: [Validators.maxLength(500)],
      }),
      tags: new FormControl(productRawValue.tags),
      averageRating: new FormControl(productRawValue.averageRating, {
        validators: [Validators.min(0), Validators.max(5)],
      }),
      totalReviews: new FormControl(productRawValue.totalReviews, {
        validators: [Validators.min(0)],
      }),
      totalSales: new FormControl(productRawValue.totalSales, {
        validators: [Validators.min(0)],
      }),
      createdDate: new FormControl(productRawValue.createdDate, {
        validators: [Validators.required],
      }),
      modifiedDate: new FormControl(productRawValue.modifiedDate),
      createdBy: new FormControl(productRawValue.createdBy, {
        validators: [Validators.required],
      }),
      modifiedBy: new FormControl(productRawValue.modifiedBy),
      category: new FormControl(productRawValue.category),
      vendor: new FormControl(productRawValue.vendor),
    });
  }

  getProduct(form: ProductFormGroup): IProduct | NewProduct {
    return this.convertProductRawValueToProduct(form.getRawValue() as ProductFormRawValue | NewProductFormRawValue);
  }

  resetForm(form: ProductFormGroup, product: ProductFormGroupInput): void {
    const productRawValue = this.convertProductToProductRawValue({ ...this.getFormDefaults(), ...product });
    form.reset(
      {
        ...productRawValue,
        id: { value: productRawValue.id, disabled: true },
      } as any /* cast to workaround https://github.com/angular/angular/issues/46458 */
    );
  }

  private getFormDefaults(): ProductFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      isActive: false,
      isFeatured: false,
      isDigital: false,
      isVirtual: false,
      allowBackorder: false,
      trackQuantity: false,
      createdDate: currentTime,
      modifiedDate: currentTime,
    };
  }

  private convertProductRawValueToProduct(rawProduct: ProductFormRawValue | NewProductFormRawValue): IProduct | NewProduct {
    return {
      ...rawProduct,
      createdDate: dayjs(rawProduct.createdDate, DATE_TIME_FORMAT),
      modifiedDate: dayjs(rawProduct.modifiedDate, DATE_TIME_FORMAT),
    };
  }

  private convertProductToProductRawValue(
    product: IProduct | (Partial<NewProduct> & ProductFormDefaults)
  ): ProductFormRawValue | PartialWithRequiredKeyOf<NewProductFormRawValue> {
    return {
      ...product,
      createdDate: product.createdDate ? product.createdDate.format(DATE_TIME_FORMAT) : undefined,
      modifiedDate: product.modifiedDate ? product.modifiedDate.format(DATE_TIME_FORMAT) : undefined,
    };
  }
}
