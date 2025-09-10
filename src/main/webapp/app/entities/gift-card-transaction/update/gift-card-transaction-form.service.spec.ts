import { TestBed } from '@angular/core/testing';

import { sampleWithRequiredData, sampleWithNewData } from '../gift-card-transaction.test-samples';

import { GiftCardTransactionFormService } from './gift-card-transaction-form.service';

describe('GiftCardTransaction Form Service', () => {
  let service: GiftCardTransactionFormService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(GiftCardTransactionFormService);
  });

  describe('Service methods', () => {
    describe('createGiftCardTransactionFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createGiftCardTransactionFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            transactionType: expect.any(Object),
            amount: expect.any(Object),
            balanceAfter: expect.any(Object),
            transactionDate: expect.any(Object),
            description: expect.any(Object),
            referenceNumber: expect.any(Object),
            notes: expect.any(Object),
            reversalReason: expect.any(Object),
            isReversed: expect.any(Object),
            reversedAt: expect.any(Object),
            authorizationCode: expect.any(Object),
            merchantReference: expect.any(Object),
            order: expect.any(Object),
            user: expect.any(Object),
            reversedBy: expect.any(Object),
            giftCard: expect.any(Object),
          })
        );
      });

      it('passing IGiftCardTransaction should create a new form with FormGroup', () => {
        const formGroup = service.createGiftCardTransactionFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            transactionType: expect.any(Object),
            amount: expect.any(Object),
            balanceAfter: expect.any(Object),
            transactionDate: expect.any(Object),
            description: expect.any(Object),
            referenceNumber: expect.any(Object),
            notes: expect.any(Object),
            reversalReason: expect.any(Object),
            isReversed: expect.any(Object),
            reversedAt: expect.any(Object),
            authorizationCode: expect.any(Object),
            merchantReference: expect.any(Object),
            order: expect.any(Object),
            user: expect.any(Object),
            reversedBy: expect.any(Object),
            giftCard: expect.any(Object),
          })
        );
      });
    });

    describe('getGiftCardTransaction', () => {
      it('should return NewGiftCardTransaction for default GiftCardTransaction initial value', () => {
        // eslint-disable-next-line @typescript-eslint/no-unused-vars
        const formGroup = service.createGiftCardTransactionFormGroup(sampleWithNewData);

        const giftCardTransaction = service.getGiftCardTransaction(formGroup) as any;

        expect(giftCardTransaction).toMatchObject(sampleWithNewData);
      });

      it('should return NewGiftCardTransaction for empty GiftCardTransaction initial value', () => {
        const formGroup = service.createGiftCardTransactionFormGroup();

        const giftCardTransaction = service.getGiftCardTransaction(formGroup) as any;

        expect(giftCardTransaction).toMatchObject({});
      });

      it('should return IGiftCardTransaction', () => {
        const formGroup = service.createGiftCardTransactionFormGroup(sampleWithRequiredData);

        const giftCardTransaction = service.getGiftCardTransaction(formGroup) as any;

        expect(giftCardTransaction).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing IGiftCardTransaction should not enable id FormControl', () => {
        const formGroup = service.createGiftCardTransactionFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewGiftCardTransaction should disable id FormControl', () => {
        const formGroup = service.createGiftCardTransactionFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
