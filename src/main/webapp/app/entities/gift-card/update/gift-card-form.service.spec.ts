import { TestBed } from '@angular/core/testing';

import { sampleWithRequiredData, sampleWithNewData } from '../gift-card.test-samples';

import { GiftCardFormService } from './gift-card-form.service';

describe('GiftCard Form Service', () => {
  let service: GiftCardFormService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(GiftCardFormService);
  });

  describe('Service methods', () => {
    describe('createGiftCardFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createGiftCardFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            code: expect.any(Object),
            balance: expect.any(Object),
            originalAmount: expect.any(Object),
            issuedDate: expect.any(Object),
            activationDate: expect.any(Object),
            expiryDate: expect.any(Object),
            isActive: expect.any(Object),
            recipientEmail: expect.any(Object),
            recipientName: expect.any(Object),
            recipientPhone: expect.any(Object),
            message: expect.any(Object),
            purchaserEmail: expect.any(Object),
            purchaserName: expect.any(Object),
            purchaserPhone: expect.any(Object),
            deliveryMethod: expect.any(Object),
            scheduledDeliveryDate: expect.any(Object),
            isDelivered: expect.any(Object),
            deliveredAt: expect.any(Object),
            lastUsedAt: expect.any(Object),
            usageCount: expect.any(Object),
            pin: expect.any(Object),
            isRedeemable: expect.any(Object),
            restrictedCategories: expect.any(Object),
            minimumOrderValue: expect.any(Object),
            createdAt: expect.any(Object),
            updatedAt: expect.any(Object),
            purchaser: expect.any(Object),
          })
        );
      });

      it('passing IGiftCard should create a new form with FormGroup', () => {
        const formGroup = service.createGiftCardFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            code: expect.any(Object),
            balance: expect.any(Object),
            originalAmount: expect.any(Object),
            issuedDate: expect.any(Object),
            activationDate: expect.any(Object),
            expiryDate: expect.any(Object),
            isActive: expect.any(Object),
            recipientEmail: expect.any(Object),
            recipientName: expect.any(Object),
            recipientPhone: expect.any(Object),
            message: expect.any(Object),
            purchaserEmail: expect.any(Object),
            purchaserName: expect.any(Object),
            purchaserPhone: expect.any(Object),
            deliveryMethod: expect.any(Object),
            scheduledDeliveryDate: expect.any(Object),
            isDelivered: expect.any(Object),
            deliveredAt: expect.any(Object),
            lastUsedAt: expect.any(Object),
            usageCount: expect.any(Object),
            pin: expect.any(Object),
            isRedeemable: expect.any(Object),
            restrictedCategories: expect.any(Object),
            minimumOrderValue: expect.any(Object),
            createdAt: expect.any(Object),
            updatedAt: expect.any(Object),
            purchaser: expect.any(Object),
          })
        );
      });
    });

    describe('getGiftCard', () => {
      it('should return NewGiftCard for default GiftCard initial value', () => {
        // eslint-disable-next-line @typescript-eslint/no-unused-vars
        const formGroup = service.createGiftCardFormGroup(sampleWithNewData);

        const giftCard = service.getGiftCard(formGroup) as any;

        expect(giftCard).toMatchObject(sampleWithNewData);
      });

      it('should return NewGiftCard for empty GiftCard initial value', () => {
        const formGroup = service.createGiftCardFormGroup();

        const giftCard = service.getGiftCard(formGroup) as any;

        expect(giftCard).toMatchObject({});
      });

      it('should return IGiftCard', () => {
        const formGroup = service.createGiftCardFormGroup(sampleWithRequiredData);

        const giftCard = service.getGiftCard(formGroup) as any;

        expect(giftCard).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing IGiftCard should not enable id FormControl', () => {
        const formGroup = service.createGiftCardFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewGiftCard should disable id FormControl', () => {
        const formGroup = service.createGiftCardFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
