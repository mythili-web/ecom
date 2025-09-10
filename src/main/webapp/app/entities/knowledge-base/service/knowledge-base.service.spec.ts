import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';

import { IKnowledgeBase } from '../knowledge-base.model';
import { sampleWithRequiredData, sampleWithNewData, sampleWithPartialData, sampleWithFullData } from '../knowledge-base.test-samples';

import { KnowledgeBaseService, RestKnowledgeBase } from './knowledge-base.service';

const requireRestSample: RestKnowledgeBase = {
  ...sampleWithRequiredData,
  lastReviewDate: sampleWithRequiredData.lastReviewDate?.toJSON(),
  publishDate: sampleWithRequiredData.publishDate?.toJSON(),
  expiryDate: sampleWithRequiredData.expiryDate?.toJSON(),
  createdDate: sampleWithRequiredData.createdDate?.toJSON(),
  updatedDate: sampleWithRequiredData.updatedDate?.toJSON(),
};

describe('KnowledgeBase Service', () => {
  let service: KnowledgeBaseService;
  let httpMock: HttpTestingController;
  let expectedResult: IKnowledgeBase | IKnowledgeBase[] | boolean | null;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
    });
    expectedResult = null;
    service = TestBed.inject(KnowledgeBaseService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  describe('Service methods', () => {
    it('should find an element', () => {
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.find(123).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should create a KnowledgeBase', () => {
      // eslint-disable-next-line @typescript-eslint/no-unused-vars
      const knowledgeBase = { ...sampleWithNewData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.create(knowledgeBase).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'POST' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should update a KnowledgeBase', () => {
      const knowledgeBase = { ...sampleWithRequiredData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.update(knowledgeBase).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PUT' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should partial update a KnowledgeBase', () => {
      const patchObject = { ...sampleWithPartialData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.partialUpdate(patchObject).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PATCH' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should return a list of KnowledgeBase', () => {
      const returnedFromService = { ...requireRestSample };

      const expected = { ...sampleWithRequiredData };

      service.query().subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush([returnedFromService]);
      httpMock.verify();
      expect(expectedResult).toMatchObject([expected]);
    });

    it('should delete a KnowledgeBase', () => {
      const expected = true;

      service.delete(123).subscribe(resp => (expectedResult = resp.ok));

      const req = httpMock.expectOne({ method: 'DELETE' });
      req.flush({ status: 200 });
      expect(expectedResult).toBe(expected);
    });

    describe('addKnowledgeBaseToCollectionIfMissing', () => {
      it('should add a KnowledgeBase to an empty array', () => {
        const knowledgeBase: IKnowledgeBase = sampleWithRequiredData;
        expectedResult = service.addKnowledgeBaseToCollectionIfMissing([], knowledgeBase);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(knowledgeBase);
      });

      it('should not add a KnowledgeBase to an array that contains it', () => {
        const knowledgeBase: IKnowledgeBase = sampleWithRequiredData;
        const knowledgeBaseCollection: IKnowledgeBase[] = [
          {
            ...knowledgeBase,
          },
          sampleWithPartialData,
        ];
        expectedResult = service.addKnowledgeBaseToCollectionIfMissing(knowledgeBaseCollection, knowledgeBase);
        expect(expectedResult).toHaveLength(2);
      });

      it("should add a KnowledgeBase to an array that doesn't contain it", () => {
        const knowledgeBase: IKnowledgeBase = sampleWithRequiredData;
        const knowledgeBaseCollection: IKnowledgeBase[] = [sampleWithPartialData];
        expectedResult = service.addKnowledgeBaseToCollectionIfMissing(knowledgeBaseCollection, knowledgeBase);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(knowledgeBase);
      });

      it('should add only unique KnowledgeBase to an array', () => {
        const knowledgeBaseArray: IKnowledgeBase[] = [sampleWithRequiredData, sampleWithPartialData, sampleWithFullData];
        const knowledgeBaseCollection: IKnowledgeBase[] = [sampleWithRequiredData];
        expectedResult = service.addKnowledgeBaseToCollectionIfMissing(knowledgeBaseCollection, ...knowledgeBaseArray);
        expect(expectedResult).toHaveLength(3);
      });

      it('should accept varargs', () => {
        const knowledgeBase: IKnowledgeBase = sampleWithRequiredData;
        const knowledgeBase2: IKnowledgeBase = sampleWithPartialData;
        expectedResult = service.addKnowledgeBaseToCollectionIfMissing([], knowledgeBase, knowledgeBase2);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(knowledgeBase);
        expect(expectedResult).toContain(knowledgeBase2);
      });

      it('should accept null and undefined values', () => {
        const knowledgeBase: IKnowledgeBase = sampleWithRequiredData;
        expectedResult = service.addKnowledgeBaseToCollectionIfMissing([], null, knowledgeBase, undefined);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(knowledgeBase);
      });

      it('should return initial array if no KnowledgeBase is added', () => {
        const knowledgeBaseCollection: IKnowledgeBase[] = [sampleWithRequiredData];
        expectedResult = service.addKnowledgeBaseToCollectionIfMissing(knowledgeBaseCollection, undefined, null);
        expect(expectedResult).toEqual(knowledgeBaseCollection);
      });
    });

    describe('compareKnowledgeBase', () => {
      it('Should return true if both entities are null', () => {
        const entity1 = null;
        const entity2 = null;

        const compareResult = service.compareKnowledgeBase(entity1, entity2);

        expect(compareResult).toEqual(true);
      });

      it('Should return false if one entity is null', () => {
        const entity1 = { id: 123 };
        const entity2 = null;

        const compareResult1 = service.compareKnowledgeBase(entity1, entity2);
        const compareResult2 = service.compareKnowledgeBase(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('Should return false if primaryKey differs', () => {
        const entity1 = { id: 123 };
        const entity2 = { id: 456 };

        const compareResult1 = service.compareKnowledgeBase(entity1, entity2);
        const compareResult2 = service.compareKnowledgeBase(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('Should return false if primaryKey matches', () => {
        const entity1 = { id: 123 };
        const entity2 = { id: 123 };

        const compareResult1 = service.compareKnowledgeBase(entity1, entity2);
        const compareResult2 = service.compareKnowledgeBase(entity2, entity1);

        expect(compareResult1).toEqual(true);
        expect(compareResult2).toEqual(true);
      });
    });
  });

  afterEach(() => {
    httpMock.verify();
  });
});
