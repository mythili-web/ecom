import { TestBed } from '@angular/core/testing';

import { sampleWithRequiredData, sampleWithNewData } from '../shipping-rate.test-samples';

import { ShippingRateFormService } from './shipping-rate-form.service';

describe('ShippingRate Form Service', () => {
  let service: ShippingRateFormService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(ShippingRateFormService);
  });

  describe('Service methods', () => {
    describe('createShippingRateFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createShippingRateFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            minWeight: expect.any(Object),
            maxWeight: expect.any(Object),
            minOrderValue: expect.any(Object),
            maxOrderValue: expect.any(Object),
            rate: expect.any(Object),
            freeShippingThreshold: expect.any(Object),
            additionalItemRate: expect.any(Object),
            handlingFee: expect.any(Object),
            fuelSurcharge: expect.any(Object),
            isActive: expect.any(Object),
            priority: expect.any(Object),
            conditions: expect.any(Object),
            validFrom: expect.any(Object),
            validUntil: expect.any(Object),
            createdAt: expect.any(Object),
            country: expect.any(Object),
            state: expect.any(Object),
            city: expect.any(Object),
            shippingMethod: expect.any(Object),
          })
        );
      });

      it('passing IShippingRate should create a new form with FormGroup', () => {
        const formGroup = service.createShippingRateFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            minWeight: expect.any(Object),
            maxWeight: expect.any(Object),
            minOrderValue: expect.any(Object),
            maxOrderValue: expect.any(Object),
            rate: expect.any(Object),
            freeShippingThreshold: expect.any(Object),
            additionalItemRate: expect.any(Object),
            handlingFee: expect.any(Object),
            fuelSurcharge: expect.any(Object),
            isActive: expect.any(Object),
            priority: expect.any(Object),
            conditions: expect.any(Object),
            validFrom: expect.any(Object),
            validUntil: expect.any(Object),
            createdAt: expect.any(Object),
            country: expect.any(Object),
            state: expect.any(Object),
            city: expect.any(Object),
            shippingMethod: expect.any(Object),
          })
        );
      });
    });

    describe('getShippingRate', () => {
      it('should return NewShippingRate for default ShippingRate initial value', () => {
        // eslint-disable-next-line @typescript-eslint/no-unused-vars
        const formGroup = service.createShippingRateFormGroup(sampleWithNewData);

        const shippingRate = service.getShippingRate(formGroup) as any;

        expect(shippingRate).toMatchObject(sampleWithNewData);
      });

      it('should return NewShippingRate for empty ShippingRate initial value', () => {
        const formGroup = service.createShippingRateFormGroup();

        const shippingRate = service.getShippingRate(formGroup) as any;

        expect(shippingRate).toMatchObject({});
      });

      it('should return IShippingRate', () => {
        const formGroup = service.createShippingRateFormGroup(sampleWithRequiredData);

        const shippingRate = service.getShippingRate(formGroup) as any;

        expect(shippingRate).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing IShippingRate should not enable id FormControl', () => {
        const formGroup = service.createShippingRateFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewShippingRate should disable id FormControl', () => {
        const formGroup = service.createShippingRateFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
