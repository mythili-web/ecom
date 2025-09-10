import { TestBed } from '@angular/core/testing';

import { sampleWithRequiredData, sampleWithNewData } from '../status-history.test-samples';

import { StatusHistoryFormService } from './status-history-form.service';

describe('StatusHistory Form Service', () => {
  let service: StatusHistoryFormService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(StatusHistoryFormService);
  });

  describe('Service methods', () => {
    describe('createStatusHistoryFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createStatusHistoryFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            entityType: expect.any(Object),
            previousStatus: expect.any(Object),
            newStatus: expect.any(Object),
            changedAt: expect.any(Object),
            reason: expect.any(Object),
            notes: expect.any(Object),
            createdDate: expect.any(Object),
            modifiedDate: expect.any(Object),
            createdBy: expect.any(Object),
            modifiedBy: expect.any(Object),
            order: expect.any(Object),
            product: expect.any(Object),
            user: expect.any(Object),
            vendor: expect.any(Object),
            payment: expect.any(Object),
            returnOrder: expect.any(Object),
            category: expect.any(Object),
            inventory: expect.any(Object),
            cart: expect.any(Object),
            wishlist: expect.any(Object),
            changedBy: expect.any(Object),
          })
        );
      });

      it('passing IStatusHistory should create a new form with FormGroup', () => {
        const formGroup = service.createStatusHistoryFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            entityType: expect.any(Object),
            previousStatus: expect.any(Object),
            newStatus: expect.any(Object),
            changedAt: expect.any(Object),
            reason: expect.any(Object),
            notes: expect.any(Object),
            createdDate: expect.any(Object),
            modifiedDate: expect.any(Object),
            createdBy: expect.any(Object),
            modifiedBy: expect.any(Object),
            order: expect.any(Object),
            product: expect.any(Object),
            user: expect.any(Object),
            vendor: expect.any(Object),
            payment: expect.any(Object),
            returnOrder: expect.any(Object),
            category: expect.any(Object),
            inventory: expect.any(Object),
            cart: expect.any(Object),
            wishlist: expect.any(Object),
            changedBy: expect.any(Object),
          })
        );
      });
    });

    describe('getStatusHistory', () => {
      it('should return NewStatusHistory for default StatusHistory initial value', () => {
        // eslint-disable-next-line @typescript-eslint/no-unused-vars
        const formGroup = service.createStatusHistoryFormGroup(sampleWithNewData);

        const statusHistory = service.getStatusHistory(formGroup) as any;

        expect(statusHistory).toMatchObject(sampleWithNewData);
      });

      it('should return NewStatusHistory for empty StatusHistory initial value', () => {
        const formGroup = service.createStatusHistoryFormGroup();

        const statusHistory = service.getStatusHistory(formGroup) as any;

        expect(statusHistory).toMatchObject({});
      });

      it('should return IStatusHistory', () => {
        const formGroup = service.createStatusHistoryFormGroup(sampleWithRequiredData);

        const statusHistory = service.getStatusHistory(formGroup) as any;

        expect(statusHistory).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing IStatusHistory should not enable id FormControl', () => {
        const formGroup = service.createStatusHistoryFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewStatusHistory should disable id FormControl', () => {
        const formGroup = service.createStatusHistoryFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
