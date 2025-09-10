import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';

import { IReviewResponse } from '../review-response.model';
import { sampleWithRequiredData, sampleWithNewData, sampleWithPartialData, sampleWithFullData } from '../review-response.test-samples';

import { ReviewResponseService, RestReviewResponse } from './review-response.service';

const requireRestSample: RestReviewResponse = {
  ...sampleWithRequiredData,
  responseDate: sampleWithRequiredData.responseDate?.toJSON(),
};

describe('ReviewResponse Service', () => {
  let service: ReviewResponseService;
  let httpMock: HttpTestingController;
  let expectedResult: IReviewResponse | IReviewResponse[] | boolean | null;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
    });
    expectedResult = null;
    service = TestBed.inject(ReviewResponseService);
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

    it('should create a ReviewResponse', () => {
      // eslint-disable-next-line @typescript-eslint/no-unused-vars
      const reviewResponse = { ...sampleWithNewData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.create(reviewResponse).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'POST' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should update a ReviewResponse', () => {
      const reviewResponse = { ...sampleWithRequiredData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.update(reviewResponse).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PUT' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should partial update a ReviewResponse', () => {
      const patchObject = { ...sampleWithPartialData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.partialUpdate(patchObject).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PATCH' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should return a list of ReviewResponse', () => {
      const returnedFromService = { ...requireRestSample };

      const expected = { ...sampleWithRequiredData };

      service.query().subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush([returnedFromService]);
      httpMock.verify();
      expect(expectedResult).toMatchObject([expected]);
    });

    it('should delete a ReviewResponse', () => {
      const expected = true;

      service.delete(123).subscribe(resp => (expectedResult = resp.ok));

      const req = httpMock.expectOne({ method: 'DELETE' });
      req.flush({ status: 200 });
      expect(expectedResult).toBe(expected);
    });

    describe('addReviewResponseToCollectionIfMissing', () => {
      it('should add a ReviewResponse to an empty array', () => {
        const reviewResponse: IReviewResponse = sampleWithRequiredData;
        expectedResult = service.addReviewResponseToCollectionIfMissing([], reviewResponse);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(reviewResponse);
      });

      it('should not add a ReviewResponse to an array that contains it', () => {
        const reviewResponse: IReviewResponse = sampleWithRequiredData;
        const reviewResponseCollection: IReviewResponse[] = [
          {
            ...reviewResponse,
          },
          sampleWithPartialData,
        ];
        expectedResult = service.addReviewResponseToCollectionIfMissing(reviewResponseCollection, reviewResponse);
        expect(expectedResult).toHaveLength(2);
      });

      it("should add a ReviewResponse to an array that doesn't contain it", () => {
        const reviewResponse: IReviewResponse = sampleWithRequiredData;
        const reviewResponseCollection: IReviewResponse[] = [sampleWithPartialData];
        expectedResult = service.addReviewResponseToCollectionIfMissing(reviewResponseCollection, reviewResponse);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(reviewResponse);
      });

      it('should add only unique ReviewResponse to an array', () => {
        const reviewResponseArray: IReviewResponse[] = [sampleWithRequiredData, sampleWithPartialData, sampleWithFullData];
        const reviewResponseCollection: IReviewResponse[] = [sampleWithRequiredData];
        expectedResult = service.addReviewResponseToCollectionIfMissing(reviewResponseCollection, ...reviewResponseArray);
        expect(expectedResult).toHaveLength(3);
      });

      it('should accept varargs', () => {
        const reviewResponse: IReviewResponse = sampleWithRequiredData;
        const reviewResponse2: IReviewResponse = sampleWithPartialData;
        expectedResult = service.addReviewResponseToCollectionIfMissing([], reviewResponse, reviewResponse2);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(reviewResponse);
        expect(expectedResult).toContain(reviewResponse2);
      });

      it('should accept null and undefined values', () => {
        const reviewResponse: IReviewResponse = sampleWithRequiredData;
        expectedResult = service.addReviewResponseToCollectionIfMissing([], null, reviewResponse, undefined);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(reviewResponse);
      });

      it('should return initial array if no ReviewResponse is added', () => {
        const reviewResponseCollection: IReviewResponse[] = [sampleWithRequiredData];
        expectedResult = service.addReviewResponseToCollectionIfMissing(reviewResponseCollection, undefined, null);
        expect(expectedResult).toEqual(reviewResponseCollection);
      });
    });

    describe('compareReviewResponse', () => {
      it('Should return true if both entities are null', () => {
        const entity1 = null;
        const entity2 = null;

        const compareResult = service.compareReviewResponse(entity1, entity2);

        expect(compareResult).toEqual(true);
      });

      it('Should return false if one entity is null', () => {
        const entity1 = { id: 123 };
        const entity2 = null;

        const compareResult1 = service.compareReviewResponse(entity1, entity2);
        const compareResult2 = service.compareReviewResponse(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('Should return false if primaryKey differs', () => {
        const entity1 = { id: 123 };
        const entity2 = { id: 456 };

        const compareResult1 = service.compareReviewResponse(entity1, entity2);
        const compareResult2 = service.compareReviewResponse(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('Should return false if primaryKey matches', () => {
        const entity1 = { id: 123 };
        const entity2 = { id: 123 };

        const compareResult1 = service.compareReviewResponse(entity1, entity2);
        const compareResult2 = service.compareReviewResponse(entity2, entity1);

        expect(compareResult1).toEqual(true);
        expect(compareResult2).toEqual(true);
      });
    });
  });

  afterEach(() => {
    httpMock.verify();
  });
});
