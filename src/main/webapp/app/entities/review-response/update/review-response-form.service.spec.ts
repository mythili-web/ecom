import { TestBed } from '@angular/core/testing';

import { sampleWithRequiredData, sampleWithNewData } from '../review-response.test-samples';

import { ReviewResponseFormService } from './review-response-form.service';

describe('ReviewResponse Form Service', () => {
  let service: ReviewResponseFormService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(ReviewResponseFormService);
  });

  describe('Service methods', () => {
    describe('createReviewResponseFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createReviewResponseFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            response: expect.any(Object),
            responseDate: expect.any(Object),
            responderType: expect.any(Object),
            isPublic: expect.any(Object),
            user: expect.any(Object),
            review: expect.any(Object),
          })
        );
      });

      it('passing IReviewResponse should create a new form with FormGroup', () => {
        const formGroup = service.createReviewResponseFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            response: expect.any(Object),
            responseDate: expect.any(Object),
            responderType: expect.any(Object),
            isPublic: expect.any(Object),
            user: expect.any(Object),
            review: expect.any(Object),
          })
        );
      });
    });

    describe('getReviewResponse', () => {
      it('should return NewReviewResponse for default ReviewResponse initial value', () => {
        // eslint-disable-next-line @typescript-eslint/no-unused-vars
        const formGroup = service.createReviewResponseFormGroup(sampleWithNewData);

        const reviewResponse = service.getReviewResponse(formGroup) as any;

        expect(reviewResponse).toMatchObject(sampleWithNewData);
      });

      it('should return NewReviewResponse for empty ReviewResponse initial value', () => {
        const formGroup = service.createReviewResponseFormGroup();

        const reviewResponse = service.getReviewResponse(formGroup) as any;

        expect(reviewResponse).toMatchObject({});
      });

      it('should return IReviewResponse', () => {
        const formGroup = service.createReviewResponseFormGroup(sampleWithRequiredData);

        const reviewResponse = service.getReviewResponse(formGroup) as any;

        expect(reviewResponse).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing IReviewResponse should not enable id FormControl', () => {
        const formGroup = service.createReviewResponseFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewReviewResponse should disable id FormControl', () => {
        const formGroup = service.createReviewResponseFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
