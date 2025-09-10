import { TestBed } from '@angular/core/testing';

import { sampleWithRequiredData, sampleWithNewData } from '../return-order.test-samples';

import { ReturnOrderFormService } from './return-order-form.service';

describe('ReturnOrder Form Service', () => {
  let service: ReturnOrderFormService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(ReturnOrderFormService);
  });

  describe('Service methods', () => {
    describe('createReturnOrderFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createReturnOrderFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            returnNumber: expect.any(Object),
            returnDate: expect.any(Object),
            reason: expect.any(Object),
            status: expect.any(Object),
            returnAmount: expect.any(Object),
            refundAmount: expect.any(Object),
            refundMethod: expect.any(Object),
            refundDate: expect.any(Object),
            isPickupRequired: expect.any(Object),
            pickupDate: expect.any(Object),
            notes: expect.any(Object),
            images: expect.any(Object),
            adminNotes: expect.any(Object),
            processedDate: expect.any(Object),
            createdDate: expect.any(Object),
            modifiedDate: expect.any(Object),
            createdBy: expect.any(Object),
            modifiedBy: expect.any(Object),
            order: expect.any(Object),
            processedByUser: expect.any(Object),
          })
        );
      });

      it('passing IReturnOrder should create a new form with FormGroup', () => {
        const formGroup = service.createReturnOrderFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            returnNumber: expect.any(Object),
            returnDate: expect.any(Object),
            reason: expect.any(Object),
            status: expect.any(Object),
            returnAmount: expect.any(Object),
            refundAmount: expect.any(Object),
            refundMethod: expect.any(Object),
            refundDate: expect.any(Object),
            isPickupRequired: expect.any(Object),
            pickupDate: expect.any(Object),
            notes: expect.any(Object),
            images: expect.any(Object),
            adminNotes: expect.any(Object),
            processedDate: expect.any(Object),
            createdDate: expect.any(Object),
            modifiedDate: expect.any(Object),
            createdBy: expect.any(Object),
            modifiedBy: expect.any(Object),
            order: expect.any(Object),
            processedByUser: expect.any(Object),
          })
        );
      });
    });

    describe('getReturnOrder', () => {
      it('should return NewReturnOrder for default ReturnOrder initial value', () => {
        // eslint-disable-next-line @typescript-eslint/no-unused-vars
        const formGroup = service.createReturnOrderFormGroup(sampleWithNewData);

        const returnOrder = service.getReturnOrder(formGroup) as any;

        expect(returnOrder).toMatchObject(sampleWithNewData);
      });

      it('should return NewReturnOrder for empty ReturnOrder initial value', () => {
        const formGroup = service.createReturnOrderFormGroup();

        const returnOrder = service.getReturnOrder(formGroup) as any;

        expect(returnOrder).toMatchObject({});
      });

      it('should return IReturnOrder', () => {
        const formGroup = service.createReturnOrderFormGroup(sampleWithRequiredData);

        const returnOrder = service.getReturnOrder(formGroup) as any;

        expect(returnOrder).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing IReturnOrder should not enable id FormControl', () => {
        const formGroup = service.createReturnOrderFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewReturnOrder should disable id FormControl', () => {
        const formGroup = service.createReturnOrderFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
