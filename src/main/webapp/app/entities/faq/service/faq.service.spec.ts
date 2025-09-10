import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';

import { IFAQ } from '../faq.model';
import { sampleWithRequiredData, sampleWithNewData, sampleWithPartialData, sampleWithFullData } from '../faq.test-samples';

import { FAQService } from './faq.service';

const requireRestSample: IFAQ = {
  ...sampleWithRequiredData,
};

describe('FAQ Service', () => {
  let service: FAQService;
  let httpMock: HttpTestingController;
  let expectedResult: IFAQ | IFAQ[] | boolean | null;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
    });
    expectedResult = null;
    service = TestBed.inject(FAQService);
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

    it('should create a FAQ', () => {
      // eslint-disable-next-line @typescript-eslint/no-unused-vars
      const fAQ = { ...sampleWithNewData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.create(fAQ).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'POST' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should update a FAQ', () => {
      const fAQ = { ...sampleWithRequiredData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.update(fAQ).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PUT' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should partial update a FAQ', () => {
      const patchObject = { ...sampleWithPartialData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.partialUpdate(patchObject).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PATCH' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should return a list of FAQ', () => {
      const returnedFromService = { ...requireRestSample };

      const expected = { ...sampleWithRequiredData };

      service.query().subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush([returnedFromService]);
      httpMock.verify();
      expect(expectedResult).toMatchObject([expected]);
    });

    it('should delete a FAQ', () => {
      const expected = true;

      service.delete(123).subscribe(resp => (expectedResult = resp.ok));

      const req = httpMock.expectOne({ method: 'DELETE' });
      req.flush({ status: 200 });
      expect(expectedResult).toBe(expected);
    });

    describe('addFAQToCollectionIfMissing', () => {
      it('should add a FAQ to an empty array', () => {
        const fAQ: IFAQ = sampleWithRequiredData;
        expectedResult = service.addFAQToCollectionIfMissing([], fAQ);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(fAQ);
      });

      it('should not add a FAQ to an array that contains it', () => {
        const fAQ: IFAQ = sampleWithRequiredData;
        const fAQCollection: IFAQ[] = [
          {
            ...fAQ,
          },
          sampleWithPartialData,
        ];
        expectedResult = service.addFAQToCollectionIfMissing(fAQCollection, fAQ);
        expect(expectedResult).toHaveLength(2);
      });

      it("should add a FAQ to an array that doesn't contain it", () => {
        const fAQ: IFAQ = sampleWithRequiredData;
        const fAQCollection: IFAQ[] = [sampleWithPartialData];
        expectedResult = service.addFAQToCollectionIfMissing(fAQCollection, fAQ);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(fAQ);
      });

      it('should add only unique FAQ to an array', () => {
        const fAQArray: IFAQ[] = [sampleWithRequiredData, sampleWithPartialData, sampleWithFullData];
        const fAQCollection: IFAQ[] = [sampleWithRequiredData];
        expectedResult = service.addFAQToCollectionIfMissing(fAQCollection, ...fAQArray);
        expect(expectedResult).toHaveLength(3);
      });

      it('should accept varargs', () => {
        const fAQ: IFAQ = sampleWithRequiredData;
        const fAQ2: IFAQ = sampleWithPartialData;
        expectedResult = service.addFAQToCollectionIfMissing([], fAQ, fAQ2);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(fAQ);
        expect(expectedResult).toContain(fAQ2);
      });

      it('should accept null and undefined values', () => {
        const fAQ: IFAQ = sampleWithRequiredData;
        expectedResult = service.addFAQToCollectionIfMissing([], null, fAQ, undefined);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(fAQ);
      });

      it('should return initial array if no FAQ is added', () => {
        const fAQCollection: IFAQ[] = [sampleWithRequiredData];
        expectedResult = service.addFAQToCollectionIfMissing(fAQCollection, undefined, null);
        expect(expectedResult).toEqual(fAQCollection);
      });
    });

    describe('compareFAQ', () => {
      it('Should return true if both entities are null', () => {
        const entity1 = null;
        const entity2 = null;

        const compareResult = service.compareFAQ(entity1, entity2);

        expect(compareResult).toEqual(true);
      });

      it('Should return false if one entity is null', () => {
        const entity1 = { id: 123 };
        const entity2 = null;

        const compareResult1 = service.compareFAQ(entity1, entity2);
        const compareResult2 = service.compareFAQ(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('Should return false if primaryKey differs', () => {
        const entity1 = { id: 123 };
        const entity2 = { id: 456 };

        const compareResult1 = service.compareFAQ(entity1, entity2);
        const compareResult2 = service.compareFAQ(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('Should return false if primaryKey matches', () => {
        const entity1 = { id: 123 };
        const entity2 = { id: 123 };

        const compareResult1 = service.compareFAQ(entity1, entity2);
        const compareResult2 = service.compareFAQ(entity2, entity1);

        expect(compareResult1).toEqual(true);
        expect(compareResult2).toEqual(true);
      });
    });
  });

  afterEach(() => {
    httpMock.verify();
  });
});
