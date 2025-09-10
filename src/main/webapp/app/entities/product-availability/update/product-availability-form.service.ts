import { Injectable } from '@angular/core';
import { FormGroup, FormControl, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';
import { DATE_TIME_FORMAT } from 'app/config/input.constants';
import { IProductAvailability, NewProductAvailability } from '../product-availability.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IProductAvailability for edit and NewProductAvailabilityFormGroupInput for create.
 */
type ProductAvailabilityFormGroupInput = IProductAvailability | PartialWithRequiredKeyOf<NewProductAvailability>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends IProductAvailability | NewProductAvailability> = Omit<
  T,
  'availableFromDate' | 'availableToDate' | 'createdDate' | 'modifiedDate'
> & {
  availableFromDate?: string | null;
  availableToDate?: string | null;
  createdDate?: string | null;
  modifiedDate?: string | null;
};

type ProductAvailabilityFormRawValue = FormValueOf<IProductAvailability>;

type NewProductAvailabilityFormRawValue = FormValueOf<NewProductAvailability>;

type ProductAvailabilityFormDefaults = Pick<
  NewProductAvailability,
  'id' | 'isAvailable' | 'availableFromDate' | 'availableToDate' | 'isShippingAllowed' | 'isCodAllowed' | 'createdDate' | 'modifiedDate'
>;

type ProductAvailabilityFormGroupContent = {
  id: FormControl<ProductAvailabilityFormRawValue['id'] | NewProductAvailability['id']>;
  isAvailable: FormControl<ProductAvailabilityFormRawValue['isAvailable']>;
  availableFromDate: FormControl<ProductAvailabilityFormRawValue['availableFromDate']>;
  availableToDate: FormControl<ProductAvailabilityFormRawValue['availableToDate']>;
  isShippingAllowed: FormControl<ProductAvailabilityFormRawValue['isShippingAllowed']>;
  isCodAllowed: FormControl<ProductAvailabilityFormRawValue['isCodAllowed']>;
  deliveryTime: FormControl<ProductAvailabilityFormRawValue['deliveryTime']>;
  shippingCost: FormControl<ProductAvailabilityFormRawValue['shippingCost']>;
  freeShippingThreshold: FormControl<ProductAvailabilityFormRawValue['freeShippingThreshold']>;
  taxRate: FormControl<ProductAvailabilityFormRawValue['taxRate']>;
  customDuty: FormControl<ProductAvailabilityFormRawValue['customDuty']>;
  importRestrictions: FormControl<ProductAvailabilityFormRawValue['importRestrictions']>;
  createdDate: FormControl<ProductAvailabilityFormRawValue['createdDate']>;
  modifiedDate: FormControl<ProductAvailabilityFormRawValue['modifiedDate']>;
  variant: FormControl<ProductAvailabilityFormRawValue['variant']>;
  createdBy: FormControl<ProductAvailabilityFormRawValue['createdBy']>;
  modifiedBy: FormControl<ProductAvailabilityFormRawValue['modifiedBy']>;
  product: FormControl<ProductAvailabilityFormRawValue['product']>;
  country: FormControl<ProductAvailabilityFormRawValue['country']>;
  state: FormControl<ProductAvailabilityFormRawValue['state']>;
  city: FormControl<ProductAvailabilityFormRawValue['city']>;
};

export type ProductAvailabilityFormGroup = FormGroup<ProductAvailabilityFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class ProductAvailabilityFormService {
  createProductAvailabilityFormGroup(productAvailability: ProductAvailabilityFormGroupInput = { id: null }): ProductAvailabilityFormGroup {
    const productAvailabilityRawValue = this.convertProductAvailabilityToProductAvailabilityRawValue({
      ...this.getFormDefaults(),
      ...productAvailability,
    });
    return new FormGroup<ProductAvailabilityFormGroupContent>({
      id: new FormControl(
        { value: productAvailabilityRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        }
      ),
      isAvailable: new FormControl(productAvailabilityRawValue.isAvailable, {
        validators: [Validators.required],
      }),
      availableFromDate: new FormControl(productAvailabilityRawValue.availableFromDate),
      availableToDate: new FormControl(productAvailabilityRawValue.availableToDate),
      isShippingAllowed: new FormControl(productAvailabilityRawValue.isShippingAllowed),
      isCodAllowed: new FormControl(productAvailabilityRawValue.isCodAllowed),
      deliveryTime: new FormControl(productAvailabilityRawValue.deliveryTime),
      shippingCost: new FormControl(productAvailabilityRawValue.shippingCost, {
        validators: [Validators.min(0)],
      }),
      freeShippingThreshold: new FormControl(productAvailabilityRawValue.freeShippingThreshold, {
        validators: [Validators.min(0)],
      }),
      taxRate: new FormControl(productAvailabilityRawValue.taxRate, {
        validators: [Validators.min(0), Validators.max(100)],
      }),
      customDuty: new FormControl(productAvailabilityRawValue.customDuty, {
        validators: [Validators.min(0), Validators.max(100)],
      }),
      importRestrictions: new FormControl(productAvailabilityRawValue.importRestrictions, {
        validators: [Validators.maxLength(1000)],
      }),
      createdDate: new FormControl(productAvailabilityRawValue.createdDate, {
        validators: [Validators.required],
      }),
      modifiedDate: new FormControl(productAvailabilityRawValue.modifiedDate),
      variant: new FormControl(productAvailabilityRawValue.variant),
      createdBy: new FormControl(productAvailabilityRawValue.createdBy, {
        validators: [Validators.required],
      }),
      modifiedBy: new FormControl(productAvailabilityRawValue.modifiedBy),
      product: new FormControl(productAvailabilityRawValue.product),
      country: new FormControl(productAvailabilityRawValue.country),
      state: new FormControl(productAvailabilityRawValue.state),
      city: new FormControl(productAvailabilityRawValue.city),
    });
  }

  getProductAvailability(form: ProductAvailabilityFormGroup): IProductAvailability | NewProductAvailability {
    return this.convertProductAvailabilityRawValueToProductAvailability(
      form.getRawValue() as ProductAvailabilityFormRawValue | NewProductAvailabilityFormRawValue
    );
  }

  resetForm(form: ProductAvailabilityFormGroup, productAvailability: ProductAvailabilityFormGroupInput): void {
    const productAvailabilityRawValue = this.convertProductAvailabilityToProductAvailabilityRawValue({
      ...this.getFormDefaults(),
      ...productAvailability,
    });
    form.reset(
      {
        ...productAvailabilityRawValue,
        id: { value: productAvailabilityRawValue.id, disabled: true },
      } as any /* cast to workaround https://github.com/angular/angular/issues/46458 */
    );
  }

  private getFormDefaults(): ProductAvailabilityFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      isAvailable: false,
      availableFromDate: currentTime,
      availableToDate: currentTime,
      isShippingAllowed: false,
      isCodAllowed: false,
      createdDate: currentTime,
      modifiedDate: currentTime,
    };
  }

  private convertProductAvailabilityRawValueToProductAvailability(
    rawProductAvailability: ProductAvailabilityFormRawValue | NewProductAvailabilityFormRawValue
  ): IProductAvailability | NewProductAvailability {
    return {
      ...rawProductAvailability,
      availableFromDate: dayjs(rawProductAvailability.availableFromDate, DATE_TIME_FORMAT),
      availableToDate: dayjs(rawProductAvailability.availableToDate, DATE_TIME_FORMAT),
      createdDate: dayjs(rawProductAvailability.createdDate, DATE_TIME_FORMAT),
      modifiedDate: dayjs(rawProductAvailability.modifiedDate, DATE_TIME_FORMAT),
    };
  }

  private convertProductAvailabilityToProductAvailabilityRawValue(
    productAvailability: IProductAvailability | (Partial<NewProductAvailability> & ProductAvailabilityFormDefaults)
  ): ProductAvailabilityFormRawValue | PartialWithRequiredKeyOf<NewProductAvailabilityFormRawValue> {
    return {
      ...productAvailability,
      availableFromDate: productAvailability.availableFromDate ? productAvailability.availableFromDate.format(DATE_TIME_FORMAT) : undefined,
      availableToDate: productAvailability.availableToDate ? productAvailability.availableToDate.format(DATE_TIME_FORMAT) : undefined,
      createdDate: productAvailability.createdDate ? productAvailability.createdDate.format(DATE_TIME_FORMAT) : undefined,
      modifiedDate: productAvailability.modifiedDate ? productAvailability.modifiedDate.format(DATE_TIME_FORMAT) : undefined,
    };
  }
}
