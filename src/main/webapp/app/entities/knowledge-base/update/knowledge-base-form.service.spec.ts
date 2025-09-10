import { TestBed } from '@angular/core/testing';

import { sampleWithRequiredData, sampleWithNewData } from '../knowledge-base.test-samples';

import { KnowledgeBaseFormService } from './knowledge-base-form.service';

describe('KnowledgeBase Form Service', () => {
  let service: KnowledgeBaseFormService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(KnowledgeBaseFormService);
  });

  describe('Service methods', () => {
    describe('createKnowledgeBaseFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createKnowledgeBaseFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            title: expect.any(Object),
            content: expect.any(Object),
            summary: expect.any(Object),
            category: expect.any(Object),
            subCategory: expect.any(Object),
            tags: expect.any(Object),
            keywords: expect.any(Object),
            difficulty: expect.any(Object),
            viewCount: expect.any(Object),
            likeCount: expect.any(Object),
            dislikeCount: expect.any(Object),
            isPublic: expect.any(Object),
            isPinned: expect.any(Object),
            isFeatured: expect.any(Object),
            attachments: expect.any(Object),
            relatedArticles: expect.any(Object),
            reviewStatus: expect.any(Object),
            reviewNotes: expect.any(Object),
            lastReviewDate: expect.any(Object),
            publishDate: expect.any(Object),
            expiryDate: expect.any(Object),
            version: expect.any(Object),
            language: expect.any(Object),
            geoRestrictions: expect.any(Object),
            createdDate: expect.any(Object),
            updatedDate: expect.any(Object),
            isActive: expect.any(Object),
            createdBy: expect.any(Object),
            author: expect.any(Object),
            reviewer: expect.any(Object),
          })
        );
      });

      it('passing IKnowledgeBase should create a new form with FormGroup', () => {
        const formGroup = service.createKnowledgeBaseFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            title: expect.any(Object),
            content: expect.any(Object),
            summary: expect.any(Object),
            category: expect.any(Object),
            subCategory: expect.any(Object),
            tags: expect.any(Object),
            keywords: expect.any(Object),
            difficulty: expect.any(Object),
            viewCount: expect.any(Object),
            likeCount: expect.any(Object),
            dislikeCount: expect.any(Object),
            isPublic: expect.any(Object),
            isPinned: expect.any(Object),
            isFeatured: expect.any(Object),
            attachments: expect.any(Object),
            relatedArticles: expect.any(Object),
            reviewStatus: expect.any(Object),
            reviewNotes: expect.any(Object),
            lastReviewDate: expect.any(Object),
            publishDate: expect.any(Object),
            expiryDate: expect.any(Object),
            version: expect.any(Object),
            language: expect.any(Object),
            geoRestrictions: expect.any(Object),
            createdDate: expect.any(Object),
            updatedDate: expect.any(Object),
            isActive: expect.any(Object),
            createdBy: expect.any(Object),
            author: expect.any(Object),
            reviewer: expect.any(Object),
          })
        );
      });
    });

    describe('getKnowledgeBase', () => {
      it('should return NewKnowledgeBase for default KnowledgeBase initial value', () => {
        // eslint-disable-next-line @typescript-eslint/no-unused-vars
        const formGroup = service.createKnowledgeBaseFormGroup(sampleWithNewData);

        const knowledgeBase = service.getKnowledgeBase(formGroup) as any;

        expect(knowledgeBase).toMatchObject(sampleWithNewData);
      });

      it('should return NewKnowledgeBase for empty KnowledgeBase initial value', () => {
        const formGroup = service.createKnowledgeBaseFormGroup();

        const knowledgeBase = service.getKnowledgeBase(formGroup) as any;

        expect(knowledgeBase).toMatchObject({});
      });

      it('should return IKnowledgeBase', () => {
        const formGroup = service.createKnowledgeBaseFormGroup(sampleWithRequiredData);

        const knowledgeBase = service.getKnowledgeBase(formGroup) as any;

        expect(knowledgeBase).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing IKnowledgeBase should not enable id FormControl', () => {
        const formGroup = service.createKnowledgeBaseFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewKnowledgeBase should disable id FormControl', () => {
        const formGroup = service.createKnowledgeBaseFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
