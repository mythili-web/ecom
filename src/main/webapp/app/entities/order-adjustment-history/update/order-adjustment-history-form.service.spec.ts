import { TestBed } from '@angular/core/testing';

import { sampleWithRequiredData, sampleWithNewData } from '../order-adjustment-history.test-samples';

import { OrderAdjustmentHistoryFormService } from './order-adjustment-history-form.service';

describe('OrderAdjustmentHistory Form Service', () => {
  let service: OrderAdjustmentHistoryFormService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(OrderAdjustmentHistoryFormService);
  });

  describe('Service methods', () => {
    describe('createOrderAdjustmentHistoryFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createOrderAdjustmentHistoryFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            originalAmount: expect.any(Object),
            adjustedAmount: expect.any(Object),
            adjustmentValue: expect.any(Object),
            calculationDetails: expect.any(Object),
            appliedAt: expect.any(Object),
            reason: expect.any(Object),
            isReversed: expect.any(Object),
            reversedAt: expect.any(Object),
            reversalReason: expect.any(Object),
            createdDate: expect.any(Object),
            modifiedDate: expect.any(Object),
            appliedBy: expect.any(Object),
            reversedBy: expect.any(Object),
            createdBy: expect.any(Object),
            modifiedBy: expect.any(Object),
            orderAdjustment: expect.any(Object),
          })
        );
      });

      it('passing IOrderAdjustmentHistory should create a new form with FormGroup', () => {
        const formGroup = service.createOrderAdjustmentHistoryFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            originalAmount: expect.any(Object),
            adjustedAmount: expect.any(Object),
            adjustmentValue: expect.any(Object),
            calculationDetails: expect.any(Object),
            appliedAt: expect.any(Object),
            reason: expect.any(Object),
            isReversed: expect.any(Object),
            reversedAt: expect.any(Object),
            reversalReason: expect.any(Object),
            createdDate: expect.any(Object),
            modifiedDate: expect.any(Object),
            appliedBy: expect.any(Object),
            reversedBy: expect.any(Object),
            createdBy: expect.any(Object),
            modifiedBy: expect.any(Object),
            orderAdjustment: expect.any(Object),
          })
        );
      });
    });

    describe('getOrderAdjustmentHistory', () => {
      it('should return NewOrderAdjustmentHistory for default OrderAdjustmentHistory initial value', () => {
        // eslint-disable-next-line @typescript-eslint/no-unused-vars
        const formGroup = service.createOrderAdjustmentHistoryFormGroup(sampleWithNewData);

        const orderAdjustmentHistory = service.getOrderAdjustmentHistory(formGroup) as any;

        expect(orderAdjustmentHistory).toMatchObject(sampleWithNewData);
      });

      it('should return NewOrderAdjustmentHistory for empty OrderAdjustmentHistory initial value', () => {
        const formGroup = service.createOrderAdjustmentHistoryFormGroup();

        const orderAdjustmentHistory = service.getOrderAdjustmentHistory(formGroup) as any;

        expect(orderAdjustmentHistory).toMatchObject({});
      });

      it('should return IOrderAdjustmentHistory', () => {
        const formGroup = service.createOrderAdjustmentHistoryFormGroup(sampleWithRequiredData);

        const orderAdjustmentHistory = service.getOrderAdjustmentHistory(formGroup) as any;

        expect(orderAdjustmentHistory).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing IOrderAdjustmentHistory should not enable id FormControl', () => {
        const formGroup = service.createOrderAdjustmentHistoryFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewOrderAdjustmentHistory should disable id FormControl', () => {
        const formGroup = service.createOrderAdjustmentHistoryFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
