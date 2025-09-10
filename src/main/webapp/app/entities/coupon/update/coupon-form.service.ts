import { Injectable } from '@angular/core';
import { FormGroup, FormControl, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';
import { DATE_TIME_FORMAT } from 'app/config/input.constants';
import { ICoupon, NewCoupon } from '../coupon.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts ICoupon for edit and NewCouponFormGroupInput for create.
 */
type CouponFormGroupInput = ICoupon | PartialWithRequiredKeyOf<NewCoupon>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends ICoupon | NewCoupon> = Omit<T, 'startDate' | 'endDate'> & {
  startDate?: string | null;
  endDate?: string | null;
};

type CouponFormRawValue = FormValueOf<ICoupon>;

type NewCouponFormRawValue = FormValueOf<NewCoupon>;

type CouponFormDefaults = Pick<NewCoupon, 'id' | 'startDate' | 'endDate' | 'isActive' | 'firstTimeOnly' | 'stackable'>;

type CouponFormGroupContent = {
  id: FormControl<CouponFormRawValue['id'] | NewCoupon['id']>;
  code: FormControl<CouponFormRawValue['code']>;
  name: FormControl<CouponFormRawValue['name']>;
  description: FormControl<CouponFormRawValue['description']>;
  discountType: FormControl<CouponFormRawValue['discountType']>;
  discountValue: FormControl<CouponFormRawValue['discountValue']>;
  minimumAmount: FormControl<CouponFormRawValue['minimumAmount']>;
  maximumDiscount: FormControl<CouponFormRawValue['maximumDiscount']>;
  usageLimit: FormControl<CouponFormRawValue['usageLimit']>;
  usageCount: FormControl<CouponFormRawValue['usageCount']>;
  userUsageLimit: FormControl<CouponFormRawValue['userUsageLimit']>;
  startDate: FormControl<CouponFormRawValue['startDate']>;
  endDate: FormControl<CouponFormRawValue['endDate']>;
  isActive: FormControl<CouponFormRawValue['isActive']>;
  applicableProducts: FormControl<CouponFormRawValue['applicableProducts']>;
  applicableCategories: FormControl<CouponFormRawValue['applicableCategories']>;
  excludedProducts: FormControl<CouponFormRawValue['excludedProducts']>;
  customerType: FormControl<CouponFormRawValue['customerType']>;
  firstTimeOnly: FormControl<CouponFormRawValue['firstTimeOnly']>;
  stackable: FormControl<CouponFormRawValue['stackable']>;
};

export type CouponFormGroup = FormGroup<CouponFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class CouponFormService {
  createCouponFormGroup(coupon: CouponFormGroupInput = { id: null }): CouponFormGroup {
    const couponRawValue = this.convertCouponToCouponRawValue({
      ...this.getFormDefaults(),
      ...coupon,
    });
    return new FormGroup<CouponFormGroupContent>({
      id: new FormControl(
        { value: couponRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        }
      ),
      code: new FormControl(couponRawValue.code, {
        validators: [Validators.required, Validators.maxLength(50)],
      }),
      name: new FormControl(couponRawValue.name, {
        validators: [Validators.required, Validators.maxLength(200)],
      }),
      description: new FormControl(couponRawValue.description, {
        validators: [Validators.maxLength(500)],
      }),
      discountType: new FormControl(couponRawValue.discountType, {
        validators: [Validators.required],
      }),
      discountValue: new FormControl(couponRawValue.discountValue, {
        validators: [Validators.required, Validators.min(0)],
      }),
      minimumAmount: new FormControl(couponRawValue.minimumAmount, {
        validators: [Validators.min(0)],
      }),
      maximumDiscount: new FormControl(couponRawValue.maximumDiscount, {
        validators: [Validators.min(0)],
      }),
      usageLimit: new FormControl(couponRawValue.usageLimit),
      usageCount: new FormControl(couponRawValue.usageCount, {
        validators: [Validators.min(0)],
      }),
      userUsageLimit: new FormControl(couponRawValue.userUsageLimit),
      startDate: new FormControl(couponRawValue.startDate, {
        validators: [Validators.required],
      }),
      endDate: new FormControl(couponRawValue.endDate, {
        validators: [Validators.required],
      }),
      isActive: new FormControl(couponRawValue.isActive, {
        validators: [Validators.required],
      }),
      applicableProducts: new FormControl(couponRawValue.applicableProducts),
      applicableCategories: new FormControl(couponRawValue.applicableCategories),
      excludedProducts: new FormControl(couponRawValue.excludedProducts),
      customerType: new FormControl(couponRawValue.customerType),
      firstTimeOnly: new FormControl(couponRawValue.firstTimeOnly),
      stackable: new FormControl(couponRawValue.stackable),
    });
  }

  getCoupon(form: CouponFormGroup): ICoupon | NewCoupon {
    return this.convertCouponRawValueToCoupon(form.getRawValue() as CouponFormRawValue | NewCouponFormRawValue);
  }

  resetForm(form: CouponFormGroup, coupon: CouponFormGroupInput): void {
    const couponRawValue = this.convertCouponToCouponRawValue({ ...this.getFormDefaults(), ...coupon });
    form.reset(
      {
        ...couponRawValue,
        id: { value: couponRawValue.id, disabled: true },
      } as any /* cast to workaround https://github.com/angular/angular/issues/46458 */
    );
  }

  private getFormDefaults(): CouponFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      startDate: currentTime,
      endDate: currentTime,
      isActive: false,
      firstTimeOnly: false,
      stackable: false,
    };
  }

  private convertCouponRawValueToCoupon(rawCoupon: CouponFormRawValue | NewCouponFormRawValue): ICoupon | NewCoupon {
    return {
      ...rawCoupon,
      startDate: dayjs(rawCoupon.startDate, DATE_TIME_FORMAT),
      endDate: dayjs(rawCoupon.endDate, DATE_TIME_FORMAT),
    };
  }

  private convertCouponToCouponRawValue(
    coupon: ICoupon | (Partial<NewCoupon> & CouponFormDefaults)
  ): CouponFormRawValue | PartialWithRequiredKeyOf<NewCouponFormRawValue> {
    return {
      ...coupon,
      startDate: coupon.startDate ? coupon.startDate.format(DATE_TIME_FORMAT) : undefined,
      endDate: coupon.endDate ? coupon.endDate.format(DATE_TIME_FORMAT) : undefined,
    };
  }
}
