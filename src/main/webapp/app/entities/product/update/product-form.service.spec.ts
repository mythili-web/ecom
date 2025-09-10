import { TestBed } from '@angular/core/testing';

import { sampleWithRequiredData, sampleWithNewData } from '../product.test-samples';

import { ProductFormService } from './product-form.service';

describe('Product Form Service', () => {
  let service: ProductFormService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(ProductFormService);
  });

  describe('Service methods', () => {
    describe('createProductFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createProductFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            name: expect.any(Object),
            description: expect.any(Object),
            shortDescription: expect.any(Object),
            sku: expect.any(Object),
            barcode: expect.any(Object),
            price: expect.any(Object),
            discountPrice: expect.any(Object),
            weight: expect.any(Object),
            dimensions: expect.any(Object),
            isActive: expect.any(Object),
            isFeatured: expect.any(Object),
            isDigital: expect.any(Object),
            isVirtual: expect.any(Object),
            allowBackorder: expect.any(Object),
            trackQuantity: expect.any(Object),
            minimumQuantity: expect.any(Object),
            maximumQuantity: expect.any(Object),
            stockStatus: expect.any(Object),
            visibility: expect.any(Object),
            metaTitle: expect.any(Object),
            metaDescription: expect.any(Object),
            metaKeywords: expect.any(Object),
            tags: expect.any(Object),
            averageRating: expect.any(Object),
            totalReviews: expect.any(Object),
            totalSales: expect.any(Object),
            createdDate: expect.any(Object),
            modifiedDate: expect.any(Object),
            createdBy: expect.any(Object),
            modifiedBy: expect.any(Object),
            category: expect.any(Object),
            vendor: expect.any(Object),
          })
        );
      });

      it('passing IProduct should create a new form with FormGroup', () => {
        const formGroup = service.createProductFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            name: expect.any(Object),
            description: expect.any(Object),
            shortDescription: expect.any(Object),
            sku: expect.any(Object),
            barcode: expect.any(Object),
            price: expect.any(Object),
            discountPrice: expect.any(Object),
            weight: expect.any(Object),
            dimensions: expect.any(Object),
            isActive: expect.any(Object),
            isFeatured: expect.any(Object),
            isDigital: expect.any(Object),
            isVirtual: expect.any(Object),
            allowBackorder: expect.any(Object),
            trackQuantity: expect.any(Object),
            minimumQuantity: expect.any(Object),
            maximumQuantity: expect.any(Object),
            stockStatus: expect.any(Object),
            visibility: expect.any(Object),
            metaTitle: expect.any(Object),
            metaDescription: expect.any(Object),
            metaKeywords: expect.any(Object),
            tags: expect.any(Object),
            averageRating: expect.any(Object),
            totalReviews: expect.any(Object),
            totalSales: expect.any(Object),
            createdDate: expect.any(Object),
            modifiedDate: expect.any(Object),
            createdBy: expect.any(Object),
            modifiedBy: expect.any(Object),
            category: expect.any(Object),
            vendor: expect.any(Object),
          })
        );
      });
    });

    describe('getProduct', () => {
      it('should return NewProduct for default Product initial value', () => {
        // eslint-disable-next-line @typescript-eslint/no-unused-vars
        const formGroup = service.createProductFormGroup(sampleWithNewData);

        const product = service.getProduct(formGroup) as any;

        expect(product).toMatchObject(sampleWithNewData);
      });

      it('should return NewProduct for empty Product initial value', () => {
        const formGroup = service.createProductFormGroup();

        const product = service.getProduct(formGroup) as any;

        expect(product).toMatchObject({});
      });

      it('should return IProduct', () => {
        const formGroup = service.createProductFormGroup(sampleWithRequiredData);

        const product = service.getProduct(formGroup) as any;

        expect(product).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing IProduct should not enable id FormControl', () => {
        const formGroup = service.createProductFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewProduct should disable id FormControl', () => {
        const formGroup = service.createProductFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
