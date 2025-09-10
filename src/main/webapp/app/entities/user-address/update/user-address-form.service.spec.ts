import { TestBed } from '@angular/core/testing';

import { sampleWithRequiredData, sampleWithNewData } from '../user-address.test-samples';

import { UserAddressFormService } from './user-address-form.service';

describe('UserAddress Form Service', () => {
  let service: UserAddressFormService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(UserAddressFormService);
  });

  describe('Service methods', () => {
    describe('createUserAddressFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createUserAddressFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            addressType: expect.any(Object),
            addressLine1: expect.any(Object),
            addressLine2: expect.any(Object),
            landmark: expect.any(Object),
            latitude: expect.any(Object),
            longitude: expect.any(Object),
            isDefault: expect.any(Object),
            isActive: expect.any(Object),
            createdDate: expect.any(Object),
            modifiedDate: expect.any(Object),
            city: expect.any(Object),
            state: expect.any(Object),
            country: expect.any(Object),
            pincode: expect.any(Object),
            createdBy: expect.any(Object),
            modifiedBy: expect.any(Object),
            user: expect.any(Object),
          })
        );
      });

      it('passing IUserAddress should create a new form with FormGroup', () => {
        const formGroup = service.createUserAddressFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            addressType: expect.any(Object),
            addressLine1: expect.any(Object),
            addressLine2: expect.any(Object),
            landmark: expect.any(Object),
            latitude: expect.any(Object),
            longitude: expect.any(Object),
            isDefault: expect.any(Object),
            isActive: expect.any(Object),
            createdDate: expect.any(Object),
            modifiedDate: expect.any(Object),
            city: expect.any(Object),
            state: expect.any(Object),
            country: expect.any(Object),
            pincode: expect.any(Object),
            createdBy: expect.any(Object),
            modifiedBy: expect.any(Object),
            user: expect.any(Object),
          })
        );
      });
    });

    describe('getUserAddress', () => {
      it('should return NewUserAddress for default UserAddress initial value', () => {
        // eslint-disable-next-line @typescript-eslint/no-unused-vars
        const formGroup = service.createUserAddressFormGroup(sampleWithNewData);

        const userAddress = service.getUserAddress(formGroup) as any;

        expect(userAddress).toMatchObject(sampleWithNewData);
      });

      it('should return NewUserAddress for empty UserAddress initial value', () => {
        const formGroup = service.createUserAddressFormGroup();

        const userAddress = service.getUserAddress(formGroup) as any;

        expect(userAddress).toMatchObject({});
      });

      it('should return IUserAddress', () => {
        const formGroup = service.createUserAddressFormGroup(sampleWithRequiredData);

        const userAddress = service.getUserAddress(formGroup) as any;

        expect(userAddress).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing IUserAddress should not enable id FormControl', () => {
        const formGroup = service.createUserAddressFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewUserAddress should disable id FormControl', () => {
        const formGroup = service.createUserAddressFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
