import { TestBed } from '@angular/core/testing';

import { sampleWithRequiredData, sampleWithNewData } from '../product-availability.test-samples';

import { ProductAvailabilityFormService } from './product-availability-form.service';

describe('ProductAvailability Form Service', () => {
  let service: ProductAvailabilityFormService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(ProductAvailabilityFormService);
  });

  describe('Service methods', () => {
    describe('createProductAvailabilityFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createProductAvailabilityFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            isAvailable: expect.any(Object),
            availableFromDate: expect.any(Object),
            availableToDate: expect.any(Object),
            isShippingAllowed: expect.any(Object),
            isCodAllowed: expect.any(Object),
            deliveryTime: expect.any(Object),
            shippingCost: expect.any(Object),
            freeShippingThreshold: expect.any(Object),
            taxRate: expect.any(Object),
            customDuty: expect.any(Object),
            importRestrictions: expect.any(Object),
            createdDate: expect.any(Object),
            modifiedDate: expect.any(Object),
            variant: expect.any(Object),
            createdBy: expect.any(Object),
            modifiedBy: expect.any(Object),
            product: expect.any(Object),
            country: expect.any(Object),
            state: expect.any(Object),
            city: expect.any(Object),
          })
        );
      });

      it('passing IProductAvailability should create a new form with FormGroup', () => {
        const formGroup = service.createProductAvailabilityFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            isAvailable: expect.any(Object),
            availableFromDate: expect.any(Object),
            availableToDate: expect.any(Object),
            isShippingAllowed: expect.any(Object),
            isCodAllowed: expect.any(Object),
            deliveryTime: expect.any(Object),
            shippingCost: expect.any(Object),
            freeShippingThreshold: expect.any(Object),
            taxRate: expect.any(Object),
            customDuty: expect.any(Object),
            importRestrictions: expect.any(Object),
            createdDate: expect.any(Object),
            modifiedDate: expect.any(Object),
            variant: expect.any(Object),
            createdBy: expect.any(Object),
            modifiedBy: expect.any(Object),
            product: expect.any(Object),
            country: expect.any(Object),
            state: expect.any(Object),
            city: expect.any(Object),
          })
        );
      });
    });

    describe('getProductAvailability', () => {
      it('should return NewProductAvailability for default ProductAvailability initial value', () => {
        // eslint-disable-next-line @typescript-eslint/no-unused-vars
        const formGroup = service.createProductAvailabilityFormGroup(sampleWithNewData);

        const productAvailability = service.getProductAvailability(formGroup) as any;

        expect(productAvailability).toMatchObject(sampleWithNewData);
      });

      it('should return NewProductAvailability for empty ProductAvailability initial value', () => {
        const formGroup = service.createProductAvailabilityFormGroup();

        const productAvailability = service.getProductAvailability(formGroup) as any;

        expect(productAvailability).toMatchObject({});
      });

      it('should return IProductAvailability', () => {
        const formGroup = service.createProductAvailabilityFormGroup(sampleWithRequiredData);

        const productAvailability = service.getProductAvailability(formGroup) as any;

        expect(productAvailability).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing IProductAvailability should not enable id FormControl', () => {
        const formGroup = service.createProductAvailabilityFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewProductAvailability should disable id FormControl', () => {
        const formGroup = service.createProductAvailabilityFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
