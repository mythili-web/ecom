import { TestBed } from '@angular/core/testing';

import { sampleWithRequiredData, sampleWithNewData } from '../payment.test-samples';

import { PaymentFormService } from './payment-form.service';

describe('Payment Form Service', () => {
  let service: PaymentFormService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(PaymentFormService);
  });

  describe('Service methods', () => {
    describe('createPaymentFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createPaymentFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            gatewayTransactionId: expect.any(Object),
            amount: expect.any(Object),
            currency: expect.any(Object),
            status: expect.any(Object),
            paymentDate: expect.any(Object),
            gatewayResponse: expect.any(Object),
            failureReason: expect.any(Object),
            refundAmount: expect.any(Object),
            refundDate: expect.any(Object),
            processingFee: expect.any(Object),
            netAmount: expect.any(Object),
            regionCode: expect.any(Object),
            customerIpAddress: expect.any(Object),
            deviceType: expect.any(Object),
            paymentMetadata: expect.any(Object),
            riskScore: expect.any(Object),
            fraudFlags: expect.any(Object),
            verificationLevel: expect.any(Object),
            createdDate: expect.any(Object),
            modifiedDate: expect.any(Object),
            createdBy: expect.any(Object),
            modifiedBy: expect.any(Object),
            order: expect.any(Object),
            gateway: expect.any(Object),
            paymentMethodType: expect.any(Object),
          })
        );
      });

      it('passing IPayment should create a new form with FormGroup', () => {
        const formGroup = service.createPaymentFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            gatewayTransactionId: expect.any(Object),
            amount: expect.any(Object),
            currency: expect.any(Object),
            status: expect.any(Object),
            paymentDate: expect.any(Object),
            gatewayResponse: expect.any(Object),
            failureReason: expect.any(Object),
            refundAmount: expect.any(Object),
            refundDate: expect.any(Object),
            processingFee: expect.any(Object),
            netAmount: expect.any(Object),
            regionCode: expect.any(Object),
            customerIpAddress: expect.any(Object),
            deviceType: expect.any(Object),
            paymentMetadata: expect.any(Object),
            riskScore: expect.any(Object),
            fraudFlags: expect.any(Object),
            verificationLevel: expect.any(Object),
            createdDate: expect.any(Object),
            modifiedDate: expect.any(Object),
            createdBy: expect.any(Object),
            modifiedBy: expect.any(Object),
            order: expect.any(Object),
            gateway: expect.any(Object),
            paymentMethodType: expect.any(Object),
          })
        );
      });
    });

    describe('getPayment', () => {
      it('should return NewPayment for default Payment initial value', () => {
        // eslint-disable-next-line @typescript-eslint/no-unused-vars
        const formGroup = service.createPaymentFormGroup(sampleWithNewData);

        const payment = service.getPayment(formGroup) as any;

        expect(payment).toMatchObject(sampleWithNewData);
      });

      it('should return NewPayment for empty Payment initial value', () => {
        const formGroup = service.createPaymentFormGroup();

        const payment = service.getPayment(formGroup) as any;

        expect(payment).toMatchObject({});
      });

      it('should return IPayment', () => {
        const formGroup = service.createPaymentFormGroup(sampleWithRequiredData);

        const payment = service.getPayment(formGroup) as any;

        expect(payment).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing IPayment should not enable id FormControl', () => {
        const formGroup = service.createPaymentFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewPayment should disable id FormControl', () => {
        const formGroup = service.createPaymentFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
