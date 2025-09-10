import { TestBed } from '@angular/core/testing';

import { sampleWithRequiredData, sampleWithNewData } from '../faq.test-samples';

import { FAQFormService } from './faq-form.service';

describe('FAQ Form Service', () => {
  let service: FAQFormService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(FAQFormService);
  });

  describe('Service methods', () => {
    describe('createFAQFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createFAQFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            question: expect.any(Object),
            answer: expect.any(Object),
            category: expect.any(Object),
            tags: expect.any(Object),
            isActive: expect.any(Object),
            viewCount: expect.any(Object),
            helpfulCount: expect.any(Object),
            sortOrder: expect.any(Object),
            language: expect.any(Object),
          })
        );
      });

      it('passing IFAQ should create a new form with FormGroup', () => {
        const formGroup = service.createFAQFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            question: expect.any(Object),
            answer: expect.any(Object),
            category: expect.any(Object),
            tags: expect.any(Object),
            isActive: expect.any(Object),
            viewCount: expect.any(Object),
            helpfulCount: expect.any(Object),
            sortOrder: expect.any(Object),
            language: expect.any(Object),
          })
        );
      });
    });

    describe('getFAQ', () => {
      it('should return NewFAQ for default FAQ initial value', () => {
        // eslint-disable-next-line @typescript-eslint/no-unused-vars
        const formGroup = service.createFAQFormGroup(sampleWithNewData);

        const fAQ = service.getFAQ(formGroup) as any;

        expect(fAQ).toMatchObject(sampleWithNewData);
      });

      it('should return NewFAQ for empty FAQ initial value', () => {
        const formGroup = service.createFAQFormGroup();

        const fAQ = service.getFAQ(formGroup) as any;

        expect(fAQ).toMatchObject({});
      });

      it('should return IFAQ', () => {
        const formGroup = service.createFAQFormGroup(sampleWithRequiredData);

        const fAQ = service.getFAQ(formGroup) as any;

        expect(fAQ).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing IFAQ should not enable id FormControl', () => {
        const formGroup = service.createFAQFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewFAQ should disable id FormControl', () => {
        const formGroup = service.createFAQFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
