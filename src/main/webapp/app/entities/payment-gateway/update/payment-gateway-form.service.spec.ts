import { TestBed } from '@angular/core/testing';

import { sampleWithRequiredData, sampleWithNewData } from '../payment-gateway.test-samples';

import { PaymentGatewayFormService } from './payment-gateway-form.service';

describe('PaymentGateway Form Service', () => {
  let service: PaymentGatewayFormService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(PaymentGatewayFormService);
  });

  describe('Service methods', () => {
    describe('createPaymentGatewayFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createPaymentGatewayFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            name: expect.any(Object),
            code: expect.any(Object),
            description: expect.any(Object),
            isActive: expect.any(Object),
            supportedCurrencies: expect.any(Object),
            supportedCountries: expect.any(Object),
            logoUrl: expect.any(Object),
            websiteUrl: expect.any(Object),
            apiVersion: expect.any(Object),
            testMode: expect.any(Object),
            configuration: expect.any(Object),
            processingTime: expect.any(Object),
            sortOrder: expect.any(Object),
            globalFees: expect.any(Object),
            requiresSsl: expect.any(Object),
            webhookUrl: expect.any(Object),
            supportEmail: expect.any(Object),
            supportPhone: expect.any(Object),
            createdDate: expect.any(Object),
            modifiedDate: expect.any(Object),
            createdBy: expect.any(Object),
            modifiedBy: expect.any(Object),
            country: expect.any(Object),
          })
        );
      });

      it('passing IPaymentGateway should create a new form with FormGroup', () => {
        const formGroup = service.createPaymentGatewayFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            name: expect.any(Object),
            code: expect.any(Object),
            description: expect.any(Object),
            isActive: expect.any(Object),
            supportedCurrencies: expect.any(Object),
            supportedCountries: expect.any(Object),
            logoUrl: expect.any(Object),
            websiteUrl: expect.any(Object),
            apiVersion: expect.any(Object),
            testMode: expect.any(Object),
            configuration: expect.any(Object),
            processingTime: expect.any(Object),
            sortOrder: expect.any(Object),
            globalFees: expect.any(Object),
            requiresSsl: expect.any(Object),
            webhookUrl: expect.any(Object),
            supportEmail: expect.any(Object),
            supportPhone: expect.any(Object),
            createdDate: expect.any(Object),
            modifiedDate: expect.any(Object),
            createdBy: expect.any(Object),
            modifiedBy: expect.any(Object),
            country: expect.any(Object),
          })
        );
      });
    });

    describe('getPaymentGateway', () => {
      it('should return NewPaymentGateway for default PaymentGateway initial value', () => {
        // eslint-disable-next-line @typescript-eslint/no-unused-vars
        const formGroup = service.createPaymentGatewayFormGroup(sampleWithNewData);

        const paymentGateway = service.getPaymentGateway(formGroup) as any;

        expect(paymentGateway).toMatchObject(sampleWithNewData);
      });

      it('should return NewPaymentGateway for empty PaymentGateway initial value', () => {
        const formGroup = service.createPaymentGatewayFormGroup();

        const paymentGateway = service.getPaymentGateway(formGroup) as any;

        expect(paymentGateway).toMatchObject({});
      });

      it('should return IPaymentGateway', () => {
        const formGroup = service.createPaymentGatewayFormGroup(sampleWithRequiredData);

        const paymentGateway = service.getPaymentGateway(formGroup) as any;

        expect(paymentGateway).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing IPaymentGateway should not enable id FormControl', () => {
        const formGroup = service.createPaymentGatewayFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewPaymentGateway should disable id FormControl', () => {
        const formGroup = service.createPaymentGatewayFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
