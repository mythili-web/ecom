import { TestBed } from '@angular/core/testing';

import { sampleWithRequiredData, sampleWithNewData } from '../shipping-method.test-samples';

import { ShippingMethodFormService } from './shipping-method-form.service';

describe('ShippingMethod Form Service', () => {
  let service: ShippingMethodFormService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(ShippingMethodFormService);
  });

  describe('Service methods', () => {
    describe('createShippingMethodFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createShippingMethodFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            name: expect.any(Object),
            code: expect.any(Object),
            description: expect.any(Object),
            carrier: expect.any(Object),
            deliveryTime: expect.any(Object),
            trackingRequired: expect.any(Object),
            signatureRequired: expect.any(Object),
            insuranceAvailable: expect.any(Object),
            isActive: expect.any(Object),
            sortOrder: expect.any(Object),
            estimatedMinDays: expect.any(Object),
            estimatedMaxDays: expect.any(Object),
            isDefault: expect.any(Object),
            availableForCod: expect.any(Object),
            maxWeight: expect.any(Object),
            maxDimensions: expect.any(Object),
            serviceLevel: expect.any(Object),
            createdAt: expect.any(Object),
            updatedAt: expect.any(Object),
            country: expect.any(Object),
          })
        );
      });

      it('passing IShippingMethod should create a new form with FormGroup', () => {
        const formGroup = service.createShippingMethodFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            name: expect.any(Object),
            code: expect.any(Object),
            description: expect.any(Object),
            carrier: expect.any(Object),
            deliveryTime: expect.any(Object),
            trackingRequired: expect.any(Object),
            signatureRequired: expect.any(Object),
            insuranceAvailable: expect.any(Object),
            isActive: expect.any(Object),
            sortOrder: expect.any(Object),
            estimatedMinDays: expect.any(Object),
            estimatedMaxDays: expect.any(Object),
            isDefault: expect.any(Object),
            availableForCod: expect.any(Object),
            maxWeight: expect.any(Object),
            maxDimensions: expect.any(Object),
            serviceLevel: expect.any(Object),
            createdAt: expect.any(Object),
            updatedAt: expect.any(Object),
            country: expect.any(Object),
          })
        );
      });
    });

    describe('getShippingMethod', () => {
      it('should return NewShippingMethod for default ShippingMethod initial value', () => {
        // eslint-disable-next-line @typescript-eslint/no-unused-vars
        const formGroup = service.createShippingMethodFormGroup(sampleWithNewData);

        const shippingMethod = service.getShippingMethod(formGroup) as any;

        expect(shippingMethod).toMatchObject(sampleWithNewData);
      });

      it('should return NewShippingMethod for empty ShippingMethod initial value', () => {
        const formGroup = service.createShippingMethodFormGroup();

        const shippingMethod = service.getShippingMethod(formGroup) as any;

        expect(shippingMethod).toMatchObject({});
      });

      it('should return IShippingMethod', () => {
        const formGroup = service.createShippingMethodFormGroup(sampleWithRequiredData);

        const shippingMethod = service.getShippingMethod(formGroup) as any;

        expect(shippingMethod).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing IShippingMethod should not enable id FormControl', () => {
        const formGroup = service.createShippingMethodFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewShippingMethod should disable id FormControl', () => {
        const formGroup = service.createShippingMethodFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
