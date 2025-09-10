import { TestBed } from '@angular/core/testing';

import { sampleWithRequiredData, sampleWithNewData } from '../return-order-item.test-samples';

import { ReturnOrderItemFormService } from './return-order-item-form.service';

describe('ReturnOrderItem Form Service', () => {
  let service: ReturnOrderItemFormService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(ReturnOrderItemFormService);
  });

  describe('Service methods', () => {
    describe('createReturnOrderItemFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createReturnOrderItemFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            quantity: expect.any(Object),
            unitPrice: expect.any(Object),
            totalPrice: expect.any(Object),
            condition: expect.any(Object),
            reason: expect.any(Object),
            images: expect.any(Object),
            orderItem: expect.any(Object),
            returnOrder: expect.any(Object),
          })
        );
      });

      it('passing IReturnOrderItem should create a new form with FormGroup', () => {
        const formGroup = service.createReturnOrderItemFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            quantity: expect.any(Object),
            unitPrice: expect.any(Object),
            totalPrice: expect.any(Object),
            condition: expect.any(Object),
            reason: expect.any(Object),
            images: expect.any(Object),
            orderItem: expect.any(Object),
            returnOrder: expect.any(Object),
          })
        );
      });
    });

    describe('getReturnOrderItem', () => {
      it('should return NewReturnOrderItem for default ReturnOrderItem initial value', () => {
        // eslint-disable-next-line @typescript-eslint/no-unused-vars
        const formGroup = service.createReturnOrderItemFormGroup(sampleWithNewData);

        const returnOrderItem = service.getReturnOrderItem(formGroup) as any;

        expect(returnOrderItem).toMatchObject(sampleWithNewData);
      });

      it('should return NewReturnOrderItem for empty ReturnOrderItem initial value', () => {
        const formGroup = service.createReturnOrderItemFormGroup();

        const returnOrderItem = service.getReturnOrderItem(formGroup) as any;

        expect(returnOrderItem).toMatchObject({});
      });

      it('should return IReturnOrderItem', () => {
        const formGroup = service.createReturnOrderItemFormGroup(sampleWithRequiredData);

        const returnOrderItem = service.getReturnOrderItem(formGroup) as any;

        expect(returnOrderItem).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing IReturnOrderItem should not enable id FormControl', () => {
        const formGroup = service.createReturnOrderItemFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewReturnOrderItem should disable id FormControl', () => {
        const formGroup = service.createReturnOrderItemFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
