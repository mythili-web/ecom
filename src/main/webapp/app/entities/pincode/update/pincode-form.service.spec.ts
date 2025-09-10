import { TestBed } from '@angular/core/testing';

import { sampleWithRequiredData, sampleWithNewData } from '../pincode.test-samples';

import { PincodeFormService } from './pincode-form.service';

describe('Pincode Form Service', () => {
  let service: PincodeFormService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(PincodeFormService);
  });

  describe('Service methods', () => {
    describe('createPincodeFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createPincodeFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            code: expect.any(Object),
            area: expect.any(Object),
            district: expect.any(Object),
            isActive: expect.any(Object),
            deliveryAvailable: expect.any(Object),
            expressDeliveryAvailable: expect.any(Object),
            sameDayDeliveryAvailable: expect.any(Object),
            codAvailable: expect.any(Object),
            standardDeliveryDays: expect.any(Object),
            expressDeliveryDays: expect.any(Object),
            sameDayDeliveryCutoff: expect.any(Object),
            isUrban: expect.any(Object),
            serviceLevel: expect.any(Object),
            lastMilePartner: expect.any(Object),
            hubDistance: expect.any(Object),
            standardDeliveryCharge: expect.any(Object),
            expressDeliveryCharge: expect.any(Object),
            sameDayDeliveryCharge: expect.any(Object),
            freeDeliveryThreshold: expect.any(Object),
            codCharge: expect.any(Object),
            latitude: expect.any(Object),
            longitude: expect.any(Object),
            deliveryRestrictions: expect.any(Object),
            specialInstructions: expect.any(Object),
            blacklistedCategories: expect.any(Object),
            holidayDelivery: expect.any(Object),
            weekendDelivery: expect.any(Object),
            deliveryTimeSlots: expect.any(Object),
            highRiskArea: expect.any(Object),
            securityDeposit: expect.any(Object),
            verificationRequired: expect.any(Object),
            averageDeliveryRating: expect.any(Object),
            deliveryAttempts: expect.any(Object),
            successfulDeliveries: expect.any(Object),
            rtoRate: expect.any(Object),
            customerComplaintRate: expect.any(Object),
            createdDate: expect.any(Object),
            modifiedDate: expect.any(Object),
            createdBy: expect.any(Object),
            modifiedBy: expect.any(Object),
            city: expect.any(Object),
          })
        );
      });

      it('passing IPincode should create a new form with FormGroup', () => {
        const formGroup = service.createPincodeFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            code: expect.any(Object),
            area: expect.any(Object),
            district: expect.any(Object),
            isActive: expect.any(Object),
            deliveryAvailable: expect.any(Object),
            expressDeliveryAvailable: expect.any(Object),
            sameDayDeliveryAvailable: expect.any(Object),
            codAvailable: expect.any(Object),
            standardDeliveryDays: expect.any(Object),
            expressDeliveryDays: expect.any(Object),
            sameDayDeliveryCutoff: expect.any(Object),
            isUrban: expect.any(Object),
            serviceLevel: expect.any(Object),
            lastMilePartner: expect.any(Object),
            hubDistance: expect.any(Object),
            standardDeliveryCharge: expect.any(Object),
            expressDeliveryCharge: expect.any(Object),
            sameDayDeliveryCharge: expect.any(Object),
            freeDeliveryThreshold: expect.any(Object),
            codCharge: expect.any(Object),
            latitude: expect.any(Object),
            longitude: expect.any(Object),
            deliveryRestrictions: expect.any(Object),
            specialInstructions: expect.any(Object),
            blacklistedCategories: expect.any(Object),
            holidayDelivery: expect.any(Object),
            weekendDelivery: expect.any(Object),
            deliveryTimeSlots: expect.any(Object),
            highRiskArea: expect.any(Object),
            securityDeposit: expect.any(Object),
            verificationRequired: expect.any(Object),
            averageDeliveryRating: expect.any(Object),
            deliveryAttempts: expect.any(Object),
            successfulDeliveries: expect.any(Object),
            rtoRate: expect.any(Object),
            customerComplaintRate: expect.any(Object),
            createdDate: expect.any(Object),
            modifiedDate: expect.any(Object),
            createdBy: expect.any(Object),
            modifiedBy: expect.any(Object),
            city: expect.any(Object),
          })
        );
      });
    });

    describe('getPincode', () => {
      it('should return NewPincode for default Pincode initial value', () => {
        // eslint-disable-next-line @typescript-eslint/no-unused-vars
        const formGroup = service.createPincodeFormGroup(sampleWithNewData);

        const pincode = service.getPincode(formGroup) as any;

        expect(pincode).toMatchObject(sampleWithNewData);
      });

      it('should return NewPincode for empty Pincode initial value', () => {
        const formGroup = service.createPincodeFormGroup();

        const pincode = service.getPincode(formGroup) as any;

        expect(pincode).toMatchObject({});
      });

      it('should return IPincode', () => {
        const formGroup = service.createPincodeFormGroup(sampleWithRequiredData);

        const pincode = service.getPincode(formGroup) as any;

        expect(pincode).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing IPincode should not enable id FormControl', () => {
        const formGroup = service.createPincodeFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewPincode should disable id FormControl', () => {
        const formGroup = service.createPincodeFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
