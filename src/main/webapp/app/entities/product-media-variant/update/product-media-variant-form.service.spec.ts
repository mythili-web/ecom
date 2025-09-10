import { TestBed } from '@angular/core/testing';

import { sampleWithRequiredData, sampleWithNewData } from '../product-media-variant.test-samples';

import { ProductMediaVariantFormService } from './product-media-variant-form.service';

describe('ProductMediaVariant Form Service', () => {
  let service: ProductMediaVariantFormService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(ProductMediaVariantFormService);
  });

  describe('Service methods', () => {
    describe('createProductMediaVariantFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createProductMediaVariantFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            variantAttributeValues: expect.any(Object),
            isMain: expect.any(Object),
            sortOrder: expect.any(Object),
            createdDate: expect.any(Object),
            modifiedDate: expect.any(Object),
            createdBy: expect.any(Object),
            modifiedBy: expect.any(Object),
            media: expect.any(Object),
            variant: expect.any(Object),
          })
        );
      });

      it('passing IProductMediaVariant should create a new form with FormGroup', () => {
        const formGroup = service.createProductMediaVariantFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            variantAttributeValues: expect.any(Object),
            isMain: expect.any(Object),
            sortOrder: expect.any(Object),
            createdDate: expect.any(Object),
            modifiedDate: expect.any(Object),
            createdBy: expect.any(Object),
            modifiedBy: expect.any(Object),
            media: expect.any(Object),
            variant: expect.any(Object),
          })
        );
      });
    });

    describe('getProductMediaVariant', () => {
      it('should return NewProductMediaVariant for default ProductMediaVariant initial value', () => {
        // eslint-disable-next-line @typescript-eslint/no-unused-vars
        const formGroup = service.createProductMediaVariantFormGroup(sampleWithNewData);

        const productMediaVariant = service.getProductMediaVariant(formGroup) as any;

        expect(productMediaVariant).toMatchObject(sampleWithNewData);
      });

      it('should return NewProductMediaVariant for empty ProductMediaVariant initial value', () => {
        const formGroup = service.createProductMediaVariantFormGroup();

        const productMediaVariant = service.getProductMediaVariant(formGroup) as any;

        expect(productMediaVariant).toMatchObject({});
      });

      it('should return IProductMediaVariant', () => {
        const formGroup = service.createProductMediaVariantFormGroup(sampleWithRequiredData);

        const productMediaVariant = service.getProductMediaVariant(formGroup) as any;

        expect(productMediaVariant).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing IProductMediaVariant should not enable id FormControl', () => {
        const formGroup = service.createProductMediaVariantFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewProductMediaVariant should disable id FormControl', () => {
        const formGroup = service.createProductMediaVariantFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
