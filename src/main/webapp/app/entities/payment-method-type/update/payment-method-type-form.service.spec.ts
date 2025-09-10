import { TestBed } from '@angular/core/testing';

import { sampleWithRequiredData, sampleWithNewData } from '../payment-method-type.test-samples';

import { PaymentMethodTypeFormService } from './payment-method-type-form.service';

describe('PaymentMethodType Form Service', () => {
  let service: PaymentMethodTypeFormService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(PaymentMethodTypeFormService);
  });

  describe('Service methods', () => {
    describe('createPaymentMethodTypeFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createPaymentMethodTypeFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            code: expect.any(Object),
            name: expect.any(Object),
            displayName: expect.any(Object),
            description: expect.any(Object),
            isDigital: expect.any(Object),
            requiresKyc: expect.any(Object),
            isInstant: expect.any(Object),
            logoUrl: expect.any(Object),
            iconUrl: expect.any(Object),
            isActive: expect.any(Object),
            supportedCurrencies: expect.any(Object),
            minimumAmount: expect.any(Object),
            maximumAmount: expect.any(Object),
            processingTime: expect.any(Object),
            fees: expect.any(Object),
            popularity: expect.any(Object),
            ageRestriction: expect.any(Object),
            sortOrder: expect.any(Object),
            createdAt: expect.any(Object),
            updatedAt: expect.any(Object),
            createdBy: expect.any(Object),
            modifiedBy: expect.any(Object),
            category: expect.any(Object),
            securityLevel: expect.any(Object),
          })
        );
      });

      it('passing IPaymentMethodType should create a new form with FormGroup', () => {
        const formGroup = service.createPaymentMethodTypeFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            code: expect.any(Object),
            name: expect.any(Object),
            displayName: expect.any(Object),
            description: expect.any(Object),
            isDigital: expect.any(Object),
            requiresKyc: expect.any(Object),
            isInstant: expect.any(Object),
            logoUrl: expect.any(Object),
            iconUrl: expect.any(Object),
            isActive: expect.any(Object),
            supportedCurrencies: expect.any(Object),
            minimumAmount: expect.any(Object),
            maximumAmount: expect.any(Object),
            processingTime: expect.any(Object),
            fees: expect.any(Object),
            popularity: expect.any(Object),
            ageRestriction: expect.any(Object),
            sortOrder: expect.any(Object),
            createdAt: expect.any(Object),
            updatedAt: expect.any(Object),
            createdBy: expect.any(Object),
            modifiedBy: expect.any(Object),
            category: expect.any(Object),
            securityLevel: expect.any(Object),
          })
        );
      });
    });

    describe('getPaymentMethodType', () => {
      it('should return NewPaymentMethodType for default PaymentMethodType initial value', () => {
        // eslint-disable-next-line @typescript-eslint/no-unused-vars
        const formGroup = service.createPaymentMethodTypeFormGroup(sampleWithNewData);

        const paymentMethodType = service.getPaymentMethodType(formGroup) as any;

        expect(paymentMethodType).toMatchObject(sampleWithNewData);
      });

      it('should return NewPaymentMethodType for empty PaymentMethodType initial value', () => {
        const formGroup = service.createPaymentMethodTypeFormGroup();

        const paymentMethodType = service.getPaymentMethodType(formGroup) as any;

        expect(paymentMethodType).toMatchObject({});
      });

      it('should return IPaymentMethodType', () => {
        const formGroup = service.createPaymentMethodTypeFormGroup(sampleWithRequiredData);

        const paymentMethodType = service.getPaymentMethodType(formGroup) as any;

        expect(paymentMethodType).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing IPaymentMethodType should not enable id FormControl', () => {
        const formGroup = service.createPaymentMethodTypeFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewPaymentMethodType should disable id FormControl', () => {
        const formGroup = service.createPaymentMethodTypeFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
