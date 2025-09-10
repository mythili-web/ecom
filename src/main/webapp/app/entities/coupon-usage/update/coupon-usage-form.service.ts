import { Injectable } from '@angular/core';
import { FormGroup, FormControl, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';
import { DATE_TIME_FORMAT } from 'app/config/input.constants';
import { ICouponUsage, NewCouponUsage } from '../coupon-usage.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts ICouponUsage for edit and NewCouponUsageFormGroupInput for create.
 */
type CouponUsageFormGroupInput = ICouponUsage | PartialWithRequiredKeyOf<NewCouponUsage>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends ICouponUsage | NewCouponUsage> = Omit<T, 'usageDate'> & {
  usageDate?: string | null;
};

type CouponUsageFormRawValue = FormValueOf<ICouponUsage>;

type NewCouponUsageFormRawValue = FormValueOf<NewCouponUsage>;

type CouponUsageFormDefaults = Pick<NewCouponUsage, 'id' | 'usageDate'>;

type CouponUsageFormGroupContent = {
  id: FormControl<CouponUsageFormRawValue['id'] | NewCouponUsage['id']>;
  usageDate: FormControl<CouponUsageFormRawValue['usageDate']>;
  discountAmount: FormControl<CouponUsageFormRawValue['discountAmount']>;
  orderAmount: FormControl<CouponUsageFormRawValue['orderAmount']>;
  user: FormControl<CouponUsageFormRawValue['user']>;
  order: FormControl<CouponUsageFormRawValue['order']>;
  coupon: FormControl<CouponUsageFormRawValue['coupon']>;
};

export type CouponUsageFormGroup = FormGroup<CouponUsageFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class CouponUsageFormService {
  createCouponUsageFormGroup(couponUsage: CouponUsageFormGroupInput = { id: null }): CouponUsageFormGroup {
    const couponUsageRawValue = this.convertCouponUsageToCouponUsageRawValue({
      ...this.getFormDefaults(),
      ...couponUsage,
    });
    return new FormGroup<CouponUsageFormGroupContent>({
      id: new FormControl(
        { value: couponUsageRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        }
      ),
      usageDate: new FormControl(couponUsageRawValue.usageDate, {
        validators: [Validators.required],
      }),
      discountAmount: new FormControl(couponUsageRawValue.discountAmount, {
        validators: [Validators.required, Validators.min(0)],
      }),
      orderAmount: new FormControl(couponUsageRawValue.orderAmount, {
        validators: [Validators.required, Validators.min(0)],
      }),
      user: new FormControl(couponUsageRawValue.user),
      order: new FormControl(couponUsageRawValue.order),
      coupon: new FormControl(couponUsageRawValue.coupon),
    });
  }

  getCouponUsage(form: CouponUsageFormGroup): ICouponUsage | NewCouponUsage {
    return this.convertCouponUsageRawValueToCouponUsage(form.getRawValue() as CouponUsageFormRawValue | NewCouponUsageFormRawValue);
  }

  resetForm(form: CouponUsageFormGroup, couponUsage: CouponUsageFormGroupInput): void {
    const couponUsageRawValue = this.convertCouponUsageToCouponUsageRawValue({ ...this.getFormDefaults(), ...couponUsage });
    form.reset(
      {
        ...couponUsageRawValue,
        id: { value: couponUsageRawValue.id, disabled: true },
      } as any /* cast to workaround https://github.com/angular/angular/issues/46458 */
    );
  }

  private getFormDefaults(): CouponUsageFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      usageDate: currentTime,
    };
  }

  private convertCouponUsageRawValueToCouponUsage(
    rawCouponUsage: CouponUsageFormRawValue | NewCouponUsageFormRawValue
  ): ICouponUsage | NewCouponUsage {
    return {
      ...rawCouponUsage,
      usageDate: dayjs(rawCouponUsage.usageDate, DATE_TIME_FORMAT),
    };
  }

  private convertCouponUsageToCouponUsageRawValue(
    couponUsage: ICouponUsage | (Partial<NewCouponUsage> & CouponUsageFormDefaults)
  ): CouponUsageFormRawValue | PartialWithRequiredKeyOf<NewCouponUsageFormRawValue> {
    return {
      ...couponUsage,
      usageDate: couponUsage.usageDate ? couponUsage.usageDate.format(DATE_TIME_FORMAT) : undefined,
    };
  }
}
