import { TestBed } from '@angular/core/testing';

import { sampleWithRequiredData, sampleWithNewData } from '../vendor-address.test-samples';

import { VendorAddressFormService } from './vendor-address-form.service';

describe('VendorAddress Form Service', () => {
  let service: VendorAddressFormService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(VendorAddressFormService);
  });

  describe('Service methods', () => {
    describe('createVendorAddressFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createVendorAddressFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            addressType: expect.any(Object),
            addressLine1: expect.any(Object),
            addressLine2: expect.any(Object),
            isDefault: expect.any(Object),
            city: expect.any(Object),
            state: expect.any(Object),
            country: expect.any(Object),
            pincode: expect.any(Object),
            vendor: expect.any(Object),
          })
        );
      });

      it('passing IVendorAddress should create a new form with FormGroup', () => {
        const formGroup = service.createVendorAddressFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            addressType: expect.any(Object),
            addressLine1: expect.any(Object),
            addressLine2: expect.any(Object),
            isDefault: expect.any(Object),
            city: expect.any(Object),
            state: expect.any(Object),
            country: expect.any(Object),
            pincode: expect.any(Object),
            vendor: expect.any(Object),
          })
        );
      });
    });

    describe('getVendorAddress', () => {
      it('should return NewVendorAddress for default VendorAddress initial value', () => {
        // eslint-disable-next-line @typescript-eslint/no-unused-vars
        const formGroup = service.createVendorAddressFormGroup(sampleWithNewData);

        const vendorAddress = service.getVendorAddress(formGroup) as any;

        expect(vendorAddress).toMatchObject(sampleWithNewData);
      });

      it('should return NewVendorAddress for empty VendorAddress initial value', () => {
        const formGroup = service.createVendorAddressFormGroup();

        const vendorAddress = service.getVendorAddress(formGroup) as any;

        expect(vendorAddress).toMatchObject({});
      });

      it('should return IVendorAddress', () => {
        const formGroup = service.createVendorAddressFormGroup(sampleWithRequiredData);

        const vendorAddress = service.getVendorAddress(formGroup) as any;

        expect(vendorAddress).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing IVendorAddress should not enable id FormControl', () => {
        const formGroup = service.createVendorAddressFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewVendorAddress should disable id FormControl', () => {
        const formGroup = service.createVendorAddressFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
