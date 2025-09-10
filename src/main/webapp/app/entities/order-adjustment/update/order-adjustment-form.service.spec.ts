import { TestBed } from '@angular/core/testing';

import { sampleWithRequiredData, sampleWithNewData } from '../order-adjustment.test-samples';

import { OrderAdjustmentFormService } from './order-adjustment-form.service';

describe('OrderAdjustment Form Service', () => {
  let service: OrderAdjustmentFormService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(OrderAdjustmentFormService);
  });

  describe('Service methods', () => {
    describe('createOrderAdjustmentFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createOrderAdjustmentFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            adjustmentType: expect.any(Object),
            name: expect.any(Object),
            description: expect.any(Object),
            amount: expect.any(Object),
            percentage: expect.any(Object),
            isPercentage: expect.any(Object),
            adjustmentScope: expect.any(Object),
            priority: expect.any(Object),
            isActive: expect.any(Object),
            isAutoApplied: expect.any(Object),
            conditions: expect.any(Object),
            maxUsageCount: expect.any(Object),
            currentUsageCount: expect.any(Object),
            applicableUserTypes: expect.any(Object),
            minimumOrderValue: expect.any(Object),
            maximumDiscountAmount: expect.any(Object),
            startDate: expect.any(Object),
            endDate: expect.any(Object),
            approvedAt: expect.any(Object),
            createdDate: expect.any(Object),
            modifiedDate: expect.any(Object),
            createdBy: expect.any(Object),
            approvedBy: expect.any(Object),
            order: expect.any(Object),
          })
        );
      });

      it('passing IOrderAdjustment should create a new form with FormGroup', () => {
        const formGroup = service.createOrderAdjustmentFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            adjustmentType: expect.any(Object),
            name: expect.any(Object),
            description: expect.any(Object),
            amount: expect.any(Object),
            percentage: expect.any(Object),
            isPercentage: expect.any(Object),
            adjustmentScope: expect.any(Object),
            priority: expect.any(Object),
            isActive: expect.any(Object),
            isAutoApplied: expect.any(Object),
            conditions: expect.any(Object),
            maxUsageCount: expect.any(Object),
            currentUsageCount: expect.any(Object),
            applicableUserTypes: expect.any(Object),
            minimumOrderValue: expect.any(Object),
            maximumDiscountAmount: expect.any(Object),
            startDate: expect.any(Object),
            endDate: expect.any(Object),
            approvedAt: expect.any(Object),
            createdDate: expect.any(Object),
            modifiedDate: expect.any(Object),
            createdBy: expect.any(Object),
            approvedBy: expect.any(Object),
            order: expect.any(Object),
          })
        );
      });
    });

    describe('getOrderAdjustment', () => {
      it('should return NewOrderAdjustment for default OrderAdjustment initial value', () => {
        // eslint-disable-next-line @typescript-eslint/no-unused-vars
        const formGroup = service.createOrderAdjustmentFormGroup(sampleWithNewData);

        const orderAdjustment = service.getOrderAdjustment(formGroup) as any;

        expect(orderAdjustment).toMatchObject(sampleWithNewData);
      });

      it('should return NewOrderAdjustment for empty OrderAdjustment initial value', () => {
        const formGroup = service.createOrderAdjustmentFormGroup();

        const orderAdjustment = service.getOrderAdjustment(formGroup) as any;

        expect(orderAdjustment).toMatchObject({});
      });

      it('should return IOrderAdjustment', () => {
        const formGroup = service.createOrderAdjustmentFormGroup(sampleWithRequiredData);

        const orderAdjustment = service.getOrderAdjustment(formGroup) as any;

        expect(orderAdjustment).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing IOrderAdjustment should not enable id FormControl', () => {
        const formGroup = service.createOrderAdjustmentFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewOrderAdjustment should disable id FormControl', () => {
        const formGroup = service.createOrderAdjustmentFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
