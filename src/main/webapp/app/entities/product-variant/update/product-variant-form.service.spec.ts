import { TestBed } from '@angular/core/testing';

import { sampleWithRequiredData, sampleWithNewData } from '../product-variant.test-samples';

import { ProductVariantFormService } from './product-variant-form.service';

describe('ProductVariant Form Service', () => {
  let service: ProductVariantFormService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(ProductVariantFormService);
  });

  describe('Service methods', () => {
    describe('createProductVariantFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createProductVariantFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            sku: expect.any(Object),
            price: expect.any(Object),
            discountPrice: expect.any(Object),
            stockQuantity: expect.any(Object),
            isActive: expect.any(Object),
            variantValues: expect.any(Object),
            createdDate: expect.any(Object),
            modifiedDate: expect.any(Object),
            createdBy: expect.any(Object),
            modifiedBy: expect.any(Object),
            product: expect.any(Object),
          })
        );
      });

      it('passing IProductVariant should create a new form with FormGroup', () => {
        const formGroup = service.createProductVariantFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            sku: expect.any(Object),
            price: expect.any(Object),
            discountPrice: expect.any(Object),
            stockQuantity: expect.any(Object),
            isActive: expect.any(Object),
            variantValues: expect.any(Object),
            createdDate: expect.any(Object),
            modifiedDate: expect.any(Object),
            createdBy: expect.any(Object),
            modifiedBy: expect.any(Object),
            product: expect.any(Object),
          })
        );
      });
    });

    describe('getProductVariant', () => {
      it('should return NewProductVariant for default ProductVariant initial value', () => {
        // eslint-disable-next-line @typescript-eslint/no-unused-vars
        const formGroup = service.createProductVariantFormGroup(sampleWithNewData);

        const productVariant = service.getProductVariant(formGroup) as any;

        expect(productVariant).toMatchObject(sampleWithNewData);
      });

      it('should return NewProductVariant for empty ProductVariant initial value', () => {
        const formGroup = service.createProductVariantFormGroup();

        const productVariant = service.getProductVariant(formGroup) as any;

        expect(productVariant).toMatchObject({});
      });

      it('should return IProductVariant', () => {
        const formGroup = service.createProductVariantFormGroup(sampleWithRequiredData);

        const productVariant = service.getProductVariant(formGroup) as any;

        expect(productVariant).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing IProductVariant should not enable id FormControl', () => {
        const formGroup = service.createProductVariantFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewProductVariant should disable id FormControl', () => {
        const formGroup = service.createProductVariantFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
