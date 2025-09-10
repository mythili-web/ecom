import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';

import { IStatusHistory } from '../status-history.model';
import { sampleWithRequiredData, sampleWithNewData, sampleWithPartialData, sampleWithFullData } from '../status-history.test-samples';

import { StatusHistoryService, RestStatusHistory } from './status-history.service';

const requireRestSample: RestStatusHistory = {
  ...sampleWithRequiredData,
  changedAt: sampleWithRequiredData.changedAt?.toJSON(),
  createdDate: sampleWithRequiredData.createdDate?.toJSON(),
  modifiedDate: sampleWithRequiredData.modifiedDate?.toJSON(),
};

describe('StatusHistory Service', () => {
  let service: StatusHistoryService;
  let httpMock: HttpTestingController;
  let expectedResult: IStatusHistory | IStatusHistory[] | boolean | null;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
    });
    expectedResult = null;
    service = TestBed.inject(StatusHistoryService);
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

    it('should create a StatusHistory', () => {
      // eslint-disable-next-line @typescript-eslint/no-unused-vars
      const statusHistory = { ...sampleWithNewData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.create(statusHistory).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'POST' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should update a StatusHistory', () => {
      const statusHistory = { ...sampleWithRequiredData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.update(statusHistory).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PUT' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should partial update a StatusHistory', () => {
      const patchObject = { ...sampleWithPartialData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.partialUpdate(patchObject).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PATCH' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should return a list of StatusHistory', () => {
      const returnedFromService = { ...requireRestSample };

      const expected = { ...sampleWithRequiredData };

      service.query().subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush([returnedFromService]);
      httpMock.verify();
      expect(expectedResult).toMatchObject([expected]);
    });

    it('should delete a StatusHistory', () => {
      const expected = true;

      service.delete(123).subscribe(resp => (expectedResult = resp.ok));

      const req = httpMock.expectOne({ method: 'DELETE' });
      req.flush({ status: 200 });
      expect(expectedResult).toBe(expected);
    });

    describe('addStatusHistoryToCollectionIfMissing', () => {
      it('should add a StatusHistory to an empty array', () => {
        const statusHistory: IStatusHistory = sampleWithRequiredData;
        expectedResult = service.addStatusHistoryToCollectionIfMissing([], statusHistory);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(statusHistory);
      });

      it('should not add a StatusHistory to an array that contains it', () => {
        const statusHistory: IStatusHistory = sampleWithRequiredData;
        const statusHistoryCollection: IStatusHistory[] = [
          {
            ...statusHistory,
          },
          sampleWithPartialData,
        ];
        expectedResult = service.addStatusHistoryToCollectionIfMissing(statusHistoryCollection, statusHistory);
        expect(expectedResult).toHaveLength(2);
      });

      it("should add a StatusHistory to an array that doesn't contain it", () => {
        const statusHistory: IStatusHistory = sampleWithRequiredData;
        const statusHistoryCollection: IStatusHistory[] = [sampleWithPartialData];
        expectedResult = service.addStatusHistoryToCollectionIfMissing(statusHistoryCollection, statusHistory);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(statusHistory);
      });

      it('should add only unique StatusHistory to an array', () => {
        const statusHistoryArray: IStatusHistory[] = [sampleWithRequiredData, sampleWithPartialData, sampleWithFullData];
        const statusHistoryCollection: IStatusHistory[] = [sampleWithRequiredData];
        expectedResult = service.addStatusHistoryToCollectionIfMissing(statusHistoryCollection, ...statusHistoryArray);
        expect(expectedResult).toHaveLength(3);
      });

      it('should accept varargs', () => {
        const statusHistory: IStatusHistory = sampleWithRequiredData;
        const statusHistory2: IStatusHistory = sampleWithPartialData;
        expectedResult = service.addStatusHistoryToCollectionIfMissing([], statusHistory, statusHistory2);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(statusHistory);
        expect(expectedResult).toContain(statusHistory2);
      });

      it('should accept null and undefined values', () => {
        const statusHistory: IStatusHistory = sampleWithRequiredData;
        expectedResult = service.addStatusHistoryToCollectionIfMissing([], null, statusHistory, undefined);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(statusHistory);
      });

      it('should return initial array if no StatusHistory is added', () => {
        const statusHistoryCollection: IStatusHistory[] = [sampleWithRequiredData];
        expectedResult = service.addStatusHistoryToCollectionIfMissing(statusHistoryCollection, undefined, null);
        expect(expectedResult).toEqual(statusHistoryCollection);
      });
    });

    describe('compareStatusHistory', () => {
      it('Should return true if both entities are null', () => {
        const entity1 = null;
        const entity2 = null;

        const compareResult = service.compareStatusHistory(entity1, entity2);

        expect(compareResult).toEqual(true);
      });

      it('Should return false if one entity is null', () => {
        const entity1 = { id: 123 };
        const entity2 = null;

        const compareResult1 = service.compareStatusHistory(entity1, entity2);
        const compareResult2 = service.compareStatusHistory(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('Should return false if primaryKey differs', () => {
        const entity1 = { id: 123 };
        const entity2 = { id: 456 };

        const compareResult1 = service.compareStatusHistory(entity1, entity2);
        const compareResult2 = service.compareStatusHistory(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('Should return false if primaryKey matches', () => {
        const entity1 = { id: 123 };
        const entity2 = { id: 123 };

        const compareResult1 = service.compareStatusHistory(entity1, entity2);
        const compareResult2 = service.compareStatusHistory(entity2, entity1);

        expect(compareResult1).toEqual(true);
        expect(compareResult2).toEqual(true);
      });
    });
  });

  afterEach(() => {
    httpMock.verify();
  });
});
