import { TestBed } from '@angular/core/testing';

import { sampleWithRequiredData, sampleWithNewData } from '../order-history.test-samples';

import { OrderHistoryFormService } from './order-history-form.service';

describe('OrderHistory Form Service', () => {
  let service: OrderHistoryFormService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(OrderHistoryFormService);
  });

  describe('Service methods', () => {
    describe('createOrderHistoryFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createOrderHistoryFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            eventType: expect.any(Object),
            previousStatus: expect.any(Object),
            newStatus: expect.any(Object),
            eventDate: expect.any(Object),
            eventSource: expect.any(Object),
            description: expect.any(Object),
            notes: expect.any(Object),
            metadata: expect.any(Object),
            ipAddress: expect.any(Object),
            userAgent: expect.any(Object),
            location: expect.any(Object),
            isSystemEvent: expect.any(Object),
            isPublicVisible: expect.any(Object),
            notificationSent: expect.any(Object),
            referenceNumber: expect.any(Object),
            amount: expect.any(Object),
            currency: expect.any(Object),
            attachments: expect.any(Object),
            duration: expect.any(Object),
            errorCode: expect.any(Object),
            errorMessage: expect.any(Object),
            retryCount: expect.any(Object),
            isReversible: expect.any(Object),
            reversedAt: expect.any(Object),
            reversalReason: expect.any(Object),
            eventBy: expect.any(Object),
            reversedBy: expect.any(Object),
            order: expect.any(Object),
          })
        );
      });

      it('passing IOrderHistory should create a new form with FormGroup', () => {
        const formGroup = service.createOrderHistoryFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            eventType: expect.any(Object),
            previousStatus: expect.any(Object),
            newStatus: expect.any(Object),
            eventDate: expect.any(Object),
            eventSource: expect.any(Object),
            description: expect.any(Object),
            notes: expect.any(Object),
            metadata: expect.any(Object),
            ipAddress: expect.any(Object),
            userAgent: expect.any(Object),
            location: expect.any(Object),
            isSystemEvent: expect.any(Object),
            isPublicVisible: expect.any(Object),
            notificationSent: expect.any(Object),
            referenceNumber: expect.any(Object),
            amount: expect.any(Object),
            currency: expect.any(Object),
            attachments: expect.any(Object),
            duration: expect.any(Object),
            errorCode: expect.any(Object),
            errorMessage: expect.any(Object),
            retryCount: expect.any(Object),
            isReversible: expect.any(Object),
            reversedAt: expect.any(Object),
            reversalReason: expect.any(Object),
            eventBy: expect.any(Object),
            reversedBy: expect.any(Object),
            order: expect.any(Object),
          })
        );
      });
    });

    describe('getOrderHistory', () => {
      it('should return NewOrderHistory for default OrderHistory initial value', () => {
        // eslint-disable-next-line @typescript-eslint/no-unused-vars
        const formGroup = service.createOrderHistoryFormGroup(sampleWithNewData);

        const orderHistory = service.getOrderHistory(formGroup) as any;

        expect(orderHistory).toMatchObject(sampleWithNewData);
      });

      it('should return NewOrderHistory for empty OrderHistory initial value', () => {
        const formGroup = service.createOrderHistoryFormGroup();

        const orderHistory = service.getOrderHistory(formGroup) as any;

        expect(orderHistory).toMatchObject({});
      });

      it('should return IOrderHistory', () => {
        const formGroup = service.createOrderHistoryFormGroup(sampleWithRequiredData);

        const orderHistory = service.getOrderHistory(formGroup) as any;

        expect(orderHistory).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing IOrderHistory should not enable id FormControl', () => {
        const formGroup = service.createOrderHistoryFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewOrderHistory should disable id FormControl', () => {
        const formGroup = service.createOrderHistoryFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
