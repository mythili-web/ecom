import { TestBed } from '@angular/core/testing';

import { sampleWithRequiredData, sampleWithNewData } from '../product-media.test-samples';

import { ProductMediaFormService } from './product-media-form.service';

describe('ProductMedia Form Service', () => {
  let service: ProductMediaFormService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(ProductMediaFormService);
  });

  describe('Service methods', () => {
    describe('createProductMediaFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createProductMediaFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            mediaUrl: expect.any(Object),
            mediaType: expect.any(Object),
            altText: expect.any(Object),
            title: expect.any(Object),
            description: expect.any(Object),
            isMain: expect.any(Object),
            sortOrder: expect.any(Object),
            fileSize: expect.any(Object),
            mimeType: expect.any(Object),
            width: expect.any(Object),
            height: expect.any(Object),
            duration: expect.any(Object),
            thumbnailUrl: expect.any(Object),
            isActive: expect.any(Object),
            isVariantSpecific: expect.any(Object),
            createdDate: expect.any(Object),
            modifiedDate: expect.any(Object),
            createdBy: expect.any(Object),
            modifiedBy: expect.any(Object),
            product: expect.any(Object),
          })
        );
      });

      it('passing IProductMedia should create a new form with FormGroup', () => {
        const formGroup = service.createProductMediaFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            mediaUrl: expect.any(Object),
            mediaType: expect.any(Object),
            altText: expect.any(Object),
            title: expect.any(Object),
            description: expect.any(Object),
            isMain: expect.any(Object),
            sortOrder: expect.any(Object),
            fileSize: expect.any(Object),
            mimeType: expect.any(Object),
            width: expect.any(Object),
            height: expect.any(Object),
            duration: expect.any(Object),
            thumbnailUrl: expect.any(Object),
            isActive: expect.any(Object),
            isVariantSpecific: expect.any(Object),
            createdDate: expect.any(Object),
            modifiedDate: expect.any(Object),
            createdBy: expect.any(Object),
            modifiedBy: expect.any(Object),
            product: expect.any(Object),
          })
        );
      });
    });

    describe('getProductMedia', () => {
      it('should return NewProductMedia for default ProductMedia initial value', () => {
        // eslint-disable-next-line @typescript-eslint/no-unused-vars
        const formGroup = service.createProductMediaFormGroup(sampleWithNewData);

        const productMedia = service.getProductMedia(formGroup) as any;

        expect(productMedia).toMatchObject(sampleWithNewData);
      });

      it('should return NewProductMedia for empty ProductMedia initial value', () => {
        const formGroup = service.createProductMediaFormGroup();

        const productMedia = service.getProductMedia(formGroup) as any;

        expect(productMedia).toMatchObject({});
      });

      it('should return IProductMedia', () => {
        const formGroup = service.createProductMediaFormGroup(sampleWithRequiredData);

        const productMedia = service.getProductMedia(formGroup) as any;

        expect(productMedia).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing IProductMedia should not enable id FormControl', () => {
        const formGroup = service.createProductMediaFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewProductMedia should disable id FormControl', () => {
        const formGroup = service.createProductMediaFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
