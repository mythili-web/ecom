import { TestBed } from '@angular/core/testing';

import { sampleWithRequiredData, sampleWithNewData } from '../order-address.test-samples';

import { OrderAddressFormService } from './order-address-form.service';

describe('OrderAddress Form Service', () => {
  let service: OrderAddressFormService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(OrderAddressFormService);
  });

  describe('Service methods', () => {
    describe('createOrderAddressFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createOrderAddressFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            type: expect.any(Object),
            firstName: expect.any(Object),
            lastName: expect.any(Object),
            email: expect.any(Object),
            phone: expect.any(Object),
            addressLine1: expect.any(Object),
            addressLine2: expect.any(Object),
            landmark: expect.any(Object),
            city: expect.any(Object),
            state: expect.any(Object),
            country: expect.any(Object),
            pincode: expect.any(Object),
            order: expect.any(Object),
          })
        );
      });

      it('passing IOrderAddress should create a new form with FormGroup', () => {
        const formGroup = service.createOrderAddressFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            type: expect.any(Object),
            firstName: expect.any(Object),
            lastName: expect.any(Object),
            email: expect.any(Object),
            phone: expect.any(Object),
            addressLine1: expect.any(Object),
            addressLine2: expect.any(Object),
            landmark: expect.any(Object),
            city: expect.any(Object),
            state: expect.any(Object),
            country: expect.any(Object),
            pincode: expect.any(Object),
            order: expect.any(Object),
          })
        );
      });
    });

    describe('getOrderAddress', () => {
      it('should return NewOrderAddress for default OrderAddress initial value', () => {
        // eslint-disable-next-line @typescript-eslint/no-unused-vars
        const formGroup = service.createOrderAddressFormGroup(sampleWithNewData);

        const orderAddress = service.getOrderAddress(formGroup) as any;

        expect(orderAddress).toMatchObject(sampleWithNewData);
      });

      it('should return NewOrderAddress for empty OrderAddress initial value', () => {
        const formGroup = service.createOrderAddressFormGroup();

        const orderAddress = service.getOrderAddress(formGroup) as any;

        expect(orderAddress).toMatchObject({});
      });

      it('should return IOrderAddress', () => {
        const formGroup = service.createOrderAddressFormGroup(sampleWithRequiredData);

        const orderAddress = service.getOrderAddress(formGroup) as any;

        expect(orderAddress).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing IOrderAddress should not enable id FormControl', () => {
        const formGroup = service.createOrderAddressFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewOrderAddress should disable id FormControl', () => {
        const formGroup = service.createOrderAddressFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
