import { TestBed } from '@angular/core/testing';

import { sampleWithRequiredData, sampleWithNewData } from '../gift-card-design.test-samples';

import { GiftCardDesignFormService } from './gift-card-design-form.service';

describe('GiftCardDesign Form Service', () => {
  let service: GiftCardDesignFormService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(GiftCardDesignFormService);
  });

  describe('Service methods', () => {
    describe('createGiftCardDesignFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createGiftCardDesignFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            name: expect.any(Object),
            description: expect.any(Object),
            imageUrl: expect.any(Object),
            thumbnailUrl: expect.any(Object),
            category: expect.any(Object),
            isActive: expect.any(Object),
            isDefault: expect.any(Object),
            sortOrder: expect.any(Object),
            occasionTags: expect.any(Object),
            colorScheme: expect.any(Object),
            designTemplate: expect.any(Object),
            createdAt: expect.any(Object),
            giftCard: expect.any(Object),
          })
        );
      });

      it('passing IGiftCardDesign should create a new form with FormGroup', () => {
        const formGroup = service.createGiftCardDesignFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            name: expect.any(Object),
            description: expect.any(Object),
            imageUrl: expect.any(Object),
            thumbnailUrl: expect.any(Object),
            category: expect.any(Object),
            isActive: expect.any(Object),
            isDefault: expect.any(Object),
            sortOrder: expect.any(Object),
            occasionTags: expect.any(Object),
            colorScheme: expect.any(Object),
            designTemplate: expect.any(Object),
            createdAt: expect.any(Object),
            giftCard: expect.any(Object),
          })
        );
      });
    });

    describe('getGiftCardDesign', () => {
      it('should return NewGiftCardDesign for default GiftCardDesign initial value', () => {
        // eslint-disable-next-line @typescript-eslint/no-unused-vars
        const formGroup = service.createGiftCardDesignFormGroup(sampleWithNewData);

        const giftCardDesign = service.getGiftCardDesign(formGroup) as any;

        expect(giftCardDesign).toMatchObject(sampleWithNewData);
      });

      it('should return NewGiftCardDesign for empty GiftCardDesign initial value', () => {
        const formGroup = service.createGiftCardDesignFormGroup();

        const giftCardDesign = service.getGiftCardDesign(formGroup) as any;

        expect(giftCardDesign).toMatchObject({});
      });

      it('should return IGiftCardDesign', () => {
        const formGroup = service.createGiftCardDesignFormGroup(sampleWithRequiredData);

        const giftCardDesign = service.getGiftCardDesign(formGroup) as any;

        expect(giftCardDesign).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing IGiftCardDesign should not enable id FormControl', () => {
        const formGroup = service.createGiftCardDesignFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewGiftCardDesign should disable id FormControl', () => {
        const formGroup = service.createGiftCardDesignFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
