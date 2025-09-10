import { TestBed } from '@angular/core/testing';

import { sampleWithRequiredData, sampleWithNewData } from '../order.test-samples';

import { OrderFormService } from './order-form.service';

describe('Order Form Service', () => {
  let service: OrderFormService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(OrderFormService);
  });

  describe('Service methods', () => {
    describe('createOrderFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createOrderFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            orderNumber: expect.any(Object),
            orderDate: expect.any(Object),
            status: expect.any(Object),
            totalAmount: expect.any(Object),
            discountAmount: expect.any(Object),
            taxAmount: expect.any(Object),
            shippingAmount: expect.any(Object),
            finalAmount: expect.any(Object),
            currency: expect.any(Object),
            paymentStatus: expect.any(Object),
            shippingMethod: expect.any(Object),
            trackingNumber: expect.any(Object),
            estimatedDelivery: expect.any(Object),
            actualDelivery: expect.any(Object),
            notes: expect.any(Object),
            customerType: expect.any(Object),
            isGift: expect.any(Object),
            giftMessage: expect.any(Object),
            couponCode: expect.any(Object),
            source: expect.any(Object),
            deviceType: expect.any(Object),
            ipAddress: expect.any(Object),
            customer: expect.any(Object),
          })
        );
      });

      it('passing IOrder should create a new form with FormGroup', () => {
        const formGroup = service.createOrderFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            orderNumber: expect.any(Object),
            orderDate: expect.any(Object),
            status: expect.any(Object),
            totalAmount: expect.any(Object),
            discountAmount: expect.any(Object),
            taxAmount: expect.any(Object),
            shippingAmount: expect.any(Object),
            finalAmount: expect.any(Object),
            currency: expect.any(Object),
            paymentStatus: expect.any(Object),
            shippingMethod: expect.any(Object),
            trackingNumber: expect.any(Object),
            estimatedDelivery: expect.any(Object),
            actualDelivery: expect.any(Object),
            notes: expect.any(Object),
            customerType: expect.any(Object),
            isGift: expect.any(Object),
            giftMessage: expect.any(Object),
            couponCode: expect.any(Object),
            source: expect.any(Object),
            deviceType: expect.any(Object),
            ipAddress: expect.any(Object),
            customer: expect.any(Object),
          })
        );
      });
    });

    describe('getOrder', () => {
      it('should return NewOrder for default Order initial value', () => {
        // eslint-disable-next-line @typescript-eslint/no-unused-vars
        const formGroup = service.createOrderFormGroup(sampleWithNewData);

        const order = service.getOrder(formGroup) as any;

        expect(order).toMatchObject(sampleWithNewData);
      });

      it('should return NewOrder for empty Order initial value', () => {
        const formGroup = service.createOrderFormGroup();

        const order = service.getOrder(formGroup) as any;

        expect(order).toMatchObject({});
      });

      it('should return IOrder', () => {
        const formGroup = service.createOrderFormGroup(sampleWithRequiredData);

        const order = service.getOrder(formGroup) as any;

        expect(order).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing IOrder should not enable id FormControl', () => {
        const formGroup = service.createOrderFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewOrder should disable id FormControl', () => {
        const formGroup = service.createOrderFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
