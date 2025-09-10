import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';

import { IOrderAdjustmentHistory } from '../order-adjustment-history.model';
import {
  sampleWithRequiredData,
  sampleWithNewData,
  sampleWithPartialData,
  sampleWithFullData,
} from '../order-adjustment-history.test-samples';

import { OrderAdjustmentHistoryService, RestOrderAdjustmentHistory } from './order-adjustment-history.service';

const requireRestSample: RestOrderAdjustmentHistory = {
  ...sampleWithRequiredData,
  appliedAt: sampleWithRequiredData.appliedAt?.toJSON(),
  reversedAt: sampleWithRequiredData.reversedAt?.toJSON(),
  createdDate: sampleWithRequiredData.createdDate?.toJSON(),
  modifiedDate: sampleWithRequiredData.modifiedDate?.toJSON(),
};

describe('OrderAdjustmentHistory Service', () => {
  let service: OrderAdjustmentHistoryService;
  let httpMock: HttpTestingController;
  let expectedResult: IOrderAdjustmentHistory | IOrderAdjustmentHistory[] | boolean | null;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
    });
    expectedResult = null;
    service = TestBed.inject(OrderAdjustmentHistoryService);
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

    it('should create a OrderAdjustmentHistory', () => {
      // eslint-disable-next-line @typescript-eslint/no-unused-vars
      const orderAdjustmentHistory = { ...sampleWithNewData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.create(orderAdjustmentHistory).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'POST' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should update a OrderAdjustmentHistory', () => {
      const orderAdjustmentHistory = { ...sampleWithRequiredData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.update(orderAdjustmentHistory).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PUT' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should partial update a OrderAdjustmentHistory', () => {
      const patchObject = { ...sampleWithPartialData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.partialUpdate(patchObject).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PATCH' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should return a list of OrderAdjustmentHistory', () => {
      const returnedFromService = { ...requireRestSample };

      const expected = { ...sampleWithRequiredData };

      service.query().subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush([returnedFromService]);
      httpMock.verify();
      expect(expectedResult).toMatchObject([expected]);
    });

    it('should delete a OrderAdjustmentHistory', () => {
      const expected = true;

      service.delete(123).subscribe(resp => (expectedResult = resp.ok));

      const req = httpMock.expectOne({ method: 'DELETE' });
      req.flush({ status: 200 });
      expect(expectedResult).toBe(expected);
    });

    describe('addOrderAdjustmentHistoryToCollectionIfMissing', () => {
      it('should add a OrderAdjustmentHistory to an empty array', () => {
        const orderAdjustmentHistory: IOrderAdjustmentHistory = sampleWithRequiredData;
        expectedResult = service.addOrderAdjustmentHistoryToCollectionIfMissing([], orderAdjustmentHistory);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(orderAdjustmentHistory);
      });

      it('should not add a OrderAdjustmentHistory to an array that contains it', () => {
        const orderAdjustmentHistory: IOrderAdjustmentHistory = sampleWithRequiredData;
        const orderAdjustmentHistoryCollection: IOrderAdjustmentHistory[] = [
          {
            ...orderAdjustmentHistory,
          },
          sampleWithPartialData,
        ];
        expectedResult = service.addOrderAdjustmentHistoryToCollectionIfMissing(orderAdjustmentHistoryCollection, orderAdjustmentHistory);
        expect(expectedResult).toHaveLength(2);
      });

      it("should add a OrderAdjustmentHistory to an array that doesn't contain it", () => {
        const orderAdjustmentHistory: IOrderAdjustmentHistory = sampleWithRequiredData;
        const orderAdjustmentHistoryCollection: IOrderAdjustmentHistory[] = [sampleWithPartialData];
        expectedResult = service.addOrderAdjustmentHistoryToCollectionIfMissing(orderAdjustmentHistoryCollection, orderAdjustmentHistory);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(orderAdjustmentHistory);
      });

      it('should add only unique OrderAdjustmentHistory to an array', () => {
        const orderAdjustmentHistoryArray: IOrderAdjustmentHistory[] = [sampleWithRequiredData, sampleWithPartialData, sampleWithFullData];
        const orderAdjustmentHistoryCollection: IOrderAdjustmentHistory[] = [sampleWithRequiredData];
        expectedResult = service.addOrderAdjustmentHistoryToCollectionIfMissing(
          orderAdjustmentHistoryCollection,
          ...orderAdjustmentHistoryArray
        );
        expect(expectedResult).toHaveLength(3);
      });

      it('should accept varargs', () => {
        const orderAdjustmentHistory: IOrderAdjustmentHistory = sampleWithRequiredData;
        const orderAdjustmentHistory2: IOrderAdjustmentHistory = sampleWithPartialData;
        expectedResult = service.addOrderAdjustmentHistoryToCollectionIfMissing([], orderAdjustmentHistory, orderAdjustmentHistory2);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(orderAdjustmentHistory);
        expect(expectedResult).toContain(orderAdjustmentHistory2);
      });

      it('should accept null and undefined values', () => {
        const orderAdjustmentHistory: IOrderAdjustmentHistory = sampleWithRequiredData;
        expectedResult = service.addOrderAdjustmentHistoryToCollectionIfMissing([], null, orderAdjustmentHistory, undefined);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(orderAdjustmentHistory);
      });

      it('should return initial array if no OrderAdjustmentHistory is added', () => {
        const orderAdjustmentHistoryCollection: IOrderAdjustmentHistory[] = [sampleWithRequiredData];
        expectedResult = service.addOrderAdjustmentHistoryToCollectionIfMissing(orderAdjustmentHistoryCollection, undefined, null);
        expect(expectedResult).toEqual(orderAdjustmentHistoryCollection);
      });
    });

    describe('compareOrderAdjustmentHistory', () => {
      it('Should return true if both entities are null', () => {
        const entity1 = null;
        const entity2 = null;

        const compareResult = service.compareOrderAdjustmentHistory(entity1, entity2);

        expect(compareResult).toEqual(true);
      });

      it('Should return false if one entity is null', () => {
        const entity1 = { id: 123 };
        const entity2 = null;

        const compareResult1 = service.compareOrderAdjustmentHistory(entity1, entity2);
        const compareResult2 = service.compareOrderAdjustmentHistory(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('Should return false if primaryKey differs', () => {
        const entity1 = { id: 123 };
        const entity2 = { id: 456 };

        const compareResult1 = service.compareOrderAdjustmentHistory(entity1, entity2);
        const compareResult2 = service.compareOrderAdjustmentHistory(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('Should return false if primaryKey matches', () => {
        const entity1 = { id: 123 };
        const entity2 = { id: 123 };

        const compareResult1 = service.compareOrderAdjustmentHistory(entity1, entity2);
        const compareResult2 = service.compareOrderAdjustmentHistory(entity2, entity1);

        expect(compareResult1).toEqual(true);
        expect(compareResult2).toEqual(true);
      });
    });
  });

  afterEach(() => {
    httpMock.verify();
  });
});
