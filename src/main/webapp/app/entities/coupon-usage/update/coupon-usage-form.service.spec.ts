import { TestBed } from '@angular/core/testing';

import { sampleWithRequiredData, sampleWithNewData } from '../coupon-usage.test-samples';

import { CouponUsageFormService } from './coupon-usage-form.service';

describe('CouponUsage Form Service', () => {
  let service: CouponUsageFormService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(CouponUsageFormService);
  });

  describe('Service methods', () => {
    describe('createCouponUsageFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createCouponUsageFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            usageDate: expect.any(Object),
            discountAmount: expect.any(Object),
            orderAmount: expect.any(Object),
            user: expect.any(Object),
            order: expect.any(Object),
            coupon: expect.any(Object),
          })
        );
      });

      it('passing ICouponUsage should create a new form with FormGroup', () => {
        const formGroup = service.createCouponUsageFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            usageDate: expect.any(Object),
            discountAmount: expect.any(Object),
            orderAmount: expect.any(Object),
            user: expect.any(Object),
            order: expect.any(Object),
            coupon: expect.any(Object),
          })
        );
      });
    });

    describe('getCouponUsage', () => {
      it('should return NewCouponUsage for default CouponUsage initial value', () => {
        // eslint-disable-next-line @typescript-eslint/no-unused-vars
        const formGroup = service.createCouponUsageFormGroup(sampleWithNewData);

        const couponUsage = service.getCouponUsage(formGroup) as any;

        expect(couponUsage).toMatchObject(sampleWithNewData);
      });

      it('should return NewCouponUsage for empty CouponUsage initial value', () => {
        const formGroup = service.createCouponUsageFormGroup();

        const couponUsage = service.getCouponUsage(formGroup) as any;

        expect(couponUsage).toMatchObject({});
      });

      it('should return ICouponUsage', () => {
        const formGroup = service.createCouponUsageFormGroup(sampleWithRequiredData);

        const couponUsage = service.getCouponUsage(formGroup) as any;

        expect(couponUsage).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing ICouponUsage should not enable id FormControl', () => {
        const formGroup = service.createCouponUsageFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewCouponUsage should disable id FormControl', () => {
        const formGroup = service.createCouponUsageFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
