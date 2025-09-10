import { TestBed } from '@angular/core/testing';

import { sampleWithRequiredData, sampleWithNewData } from '../response-template.test-samples';

import { ResponseTemplateFormService } from './response-template-form.service';

describe('ResponseTemplate Form Service', () => {
  let service: ResponseTemplateFormService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(ResponseTemplateFormService);
  });

  describe('Service methods', () => {
    describe('createResponseTemplateFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createResponseTemplateFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            templateName: expect.any(Object),
            subject: expect.any(Object),
            content: expect.any(Object),
            templateType: expect.any(Object),
            category: expect.any(Object),
            language: expect.any(Object),
            isPublic: expect.any(Object),
            usageCount: expect.any(Object),
            lastUsedDate: expect.any(Object),
            tags: expect.any(Object),
            variables: expect.any(Object),
            isActive: expect.any(Object),
            createdDate: expect.any(Object),
            updatedDate: expect.any(Object),
            createdBy: expect.any(Object),
            modifiedBy: expect.any(Object),
          })
        );
      });

      it('passing IResponseTemplate should create a new form with FormGroup', () => {
        const formGroup = service.createResponseTemplateFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            templateName: expect.any(Object),
            subject: expect.any(Object),
            content: expect.any(Object),
            templateType: expect.any(Object),
            category: expect.any(Object),
            language: expect.any(Object),
            isPublic: expect.any(Object),
            usageCount: expect.any(Object),
            lastUsedDate: expect.any(Object),
            tags: expect.any(Object),
            variables: expect.any(Object),
            isActive: expect.any(Object),
            createdDate: expect.any(Object),
            updatedDate: expect.any(Object),
            createdBy: expect.any(Object),
            modifiedBy: expect.any(Object),
          })
        );
      });
    });

    describe('getResponseTemplate', () => {
      it('should return NewResponseTemplate for default ResponseTemplate initial value', () => {
        // eslint-disable-next-line @typescript-eslint/no-unused-vars
        const formGroup = service.createResponseTemplateFormGroup(sampleWithNewData);

        const responseTemplate = service.getResponseTemplate(formGroup) as any;

        expect(responseTemplate).toMatchObject(sampleWithNewData);
      });

      it('should return NewResponseTemplate for empty ResponseTemplate initial value', () => {
        const formGroup = service.createResponseTemplateFormGroup();

        const responseTemplate = service.getResponseTemplate(formGroup) as any;

        expect(responseTemplate).toMatchObject({});
      });

      it('should return IResponseTemplate', () => {
        const formGroup = service.createResponseTemplateFormGroup(sampleWithRequiredData);

        const responseTemplate = service.getResponseTemplate(formGroup) as any;

        expect(responseTemplate).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing IResponseTemplate should not enable id FormControl', () => {
        const formGroup = service.createResponseTemplateFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewResponseTemplate should disable id FormControl', () => {
        const formGroup = service.createResponseTemplateFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
