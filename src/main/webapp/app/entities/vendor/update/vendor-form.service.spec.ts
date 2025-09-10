import { TestBed } from '@angular/core/testing';

import { sampleWithRequiredData, sampleWithNewData } from '../vendor.test-samples';

import { VendorFormService } from './vendor-form.service';

describe('Vendor Form Service', () => {
  let service: VendorFormService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(VendorFormService);
  });

  describe('Service methods', () => {
    describe('createVendorFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createVendorFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            name: expect.any(Object),
            companyName: expect.any(Object),
            email: expect.any(Object),
            phone: expect.any(Object),
            website: expect.any(Object),
            description: expect.any(Object),
            logo: expect.any(Object),
            rating: expect.any(Object),
            isActive: expect.any(Object),
            isVerified: expect.any(Object),
            verificationDate: expect.any(Object),
            commissionRate: expect.any(Object),
            businessType: expect.any(Object),
            taxNumber: expect.any(Object),
            businessLicense: expect.any(Object),
            bankAccountDetails: expect.any(Object),
            joinedDate: expect.any(Object),
            lastActiveDate: expect.any(Object),
          })
        );
      });

      it('passing IVendor should create a new form with FormGroup', () => {
        const formGroup = service.createVendorFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            name: expect.any(Object),
            companyName: expect.any(Object),
            email: expect.any(Object),
            phone: expect.any(Object),
            website: expect.any(Object),
            description: expect.any(Object),
            logo: expect.any(Object),
            rating: expect.any(Object),
            isActive: expect.any(Object),
            isVerified: expect.any(Object),
            verificationDate: expect.any(Object),
            commissionRate: expect.any(Object),
            businessType: expect.any(Object),
            taxNumber: expect.any(Object),
            businessLicense: expect.any(Object),
            bankAccountDetails: expect.any(Object),
            joinedDate: expect.any(Object),
            lastActiveDate: expect.any(Object),
          })
        );
      });
    });

    describe('getVendor', () => {
      it('should return NewVendor for default Vendor initial value', () => {
        // eslint-disable-next-line @typescript-eslint/no-unused-vars
        const formGroup = service.createVendorFormGroup(sampleWithNewData);

        const vendor = service.getVendor(formGroup) as any;

        expect(vendor).toMatchObject(sampleWithNewData);
      });

      it('should return NewVendor for empty Vendor initial value', () => {
        const formGroup = service.createVendorFormGroup();

        const vendor = service.getVendor(formGroup) as any;

        expect(vendor).toMatchObject({});
      });

      it('should return IVendor', () => {
        const formGroup = service.createVendorFormGroup(sampleWithRequiredData);

        const vendor = service.getVendor(formGroup) as any;

        expect(vendor).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing IVendor should not enable id FormControl', () => {
        const formGroup = service.createVendorFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewVendor should disable id FormControl', () => {
        const formGroup = service.createVendorFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
