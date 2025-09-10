import { TestBed } from '@angular/core/testing';

import { sampleWithRequiredData, sampleWithNewData } from '../regional-payment-method.test-samples';

import { RegionalPaymentMethodFormService } from './regional-payment-method-form.service';

describe('RegionalPaymentMethod Form Service', () => {
  let service: RegionalPaymentMethodFormService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(RegionalPaymentMethodFormService);
  });

  describe('Service methods', () => {
    describe('createRegionalPaymentMethodFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createRegionalPaymentMethodFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            isActive: expect.any(Object),
            isDefault: expect.any(Object),
            isPopular: expect.any(Object),
            displayOrder: expect.any(Object),
            localName: expect.any(Object),
            localDescription: expect.any(Object),
            minimumAmount: expect.any(Object),
            maximumAmount: expect.any(Object),
            dailyLimit: expect.any(Object),
            monthlyLimit: expect.any(Object),
            fees: expect.any(Object),
            promotionalOffer: expect.any(Object),
            complianceNotes: expect.any(Object),
            kycRequired: expect.any(Object),
            taxApplicable: expect.any(Object),
            holidayRestrictions: expect.any(Object),
            country: expect.any(Object),
            state: expect.any(Object),
            city: expect.any(Object),
            paymentMethodType: expect.any(Object),
            gateway: expect.any(Object),
          })
        );
      });

      it('passing IRegionalPaymentMethod should create a new form with FormGroup', () => {
        const formGroup = service.createRegionalPaymentMethodFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            isActive: expect.any(Object),
            isDefault: expect.any(Object),
            isPopular: expect.any(Object),
            displayOrder: expect.any(Object),
            localName: expect.any(Object),
            localDescription: expect.any(Object),
            minimumAmount: expect.any(Object),
            maximumAmount: expect.any(Object),
            dailyLimit: expect.any(Object),
            monthlyLimit: expect.any(Object),
            fees: expect.any(Object),
            promotionalOffer: expect.any(Object),
            complianceNotes: expect.any(Object),
            kycRequired: expect.any(Object),
            taxApplicable: expect.any(Object),
            holidayRestrictions: expect.any(Object),
            country: expect.any(Object),
            state: expect.any(Object),
            city: expect.any(Object),
            paymentMethodType: expect.any(Object),
            gateway: expect.any(Object),
          })
        );
      });
    });

    describe('getRegionalPaymentMethod', () => {
      it('should return NewRegionalPaymentMethod for default RegionalPaymentMethod initial value', () => {
        // eslint-disable-next-line @typescript-eslint/no-unused-vars
        const formGroup = service.createRegionalPaymentMethodFormGroup(sampleWithNewData);

        const regionalPaymentMethod = service.getRegionalPaymentMethod(formGroup) as any;

        expect(regionalPaymentMethod).toMatchObject(sampleWithNewData);
      });

      it('should return NewRegionalPaymentMethod for empty RegionalPaymentMethod initial value', () => {
        const formGroup = service.createRegionalPaymentMethodFormGroup();

        const regionalPaymentMethod = service.getRegionalPaymentMethod(formGroup) as any;

        expect(regionalPaymentMethod).toMatchObject({});
      });

      it('should return IRegionalPaymentMethod', () => {
        const formGroup = service.createRegionalPaymentMethodFormGroup(sampleWithRequiredData);

        const regionalPaymentMethod = service.getRegionalPaymentMethod(formGroup) as any;

        expect(regionalPaymentMethod).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing IRegionalPaymentMethod should not enable id FormControl', () => {
        const formGroup = service.createRegionalPaymentMethodFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewRegionalPaymentMethod should disable id FormControl', () => {
        const formGroup = service.createRegionalPaymentMethodFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
