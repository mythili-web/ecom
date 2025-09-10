import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';

import { DATE_FORMAT } from 'app/config/input.constants';
import { IDeliveryAttempt } from '../delivery-attempt.model';
import { sampleWithRequiredData, sampleWithNewData, sampleWithPartialData, sampleWithFullData } from '../delivery-attempt.test-samples';

import { DeliveryAttemptService, RestDeliveryAttempt } from './delivery-attempt.service';

const requireRestSample: RestDeliveryAttempt = {
  ...sampleWithRequiredData,
  attemptDate: sampleWithRequiredData.attemptDate?.format(DATE_FORMAT),
  nextAttemptDate: sampleWithRequiredData.nextAttemptDate?.format(DATE_FORMAT),
  followUpDate: sampleWithRequiredData.followUpDate?.format(DATE_FORMAT),
  attemptStartTime: sampleWithRequiredData.attemptStartTime?.toJSON(),
  attemptEndTime: sampleWithRequiredData.attemptEndTime?.toJSON(),
  createdAt: sampleWithRequiredData.createdAt?.toJSON(),
  updatedAt: sampleWithRequiredData.updatedAt?.toJSON(),
};

describe('DeliveryAttempt Service', () => {
  let service: DeliveryAttemptService;
  let httpMock: HttpTestingController;
  let expectedResult: IDeliveryAttempt | IDeliveryAttempt[] | boolean | null;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
    });
    expectedResult = null;
    service = TestBed.inject(DeliveryAttemptService);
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

    it('should create a DeliveryAttempt', () => {
      // eslint-disable-next-line @typescript-eslint/no-unused-vars
      const deliveryAttempt = { ...sampleWithNewData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.create(deliveryAttempt).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'POST' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should update a DeliveryAttempt', () => {
      const deliveryAttempt = { ...sampleWithRequiredData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.update(deliveryAttempt).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PUT' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should partial update a DeliveryAttempt', () => {
      const patchObject = { ...sampleWithPartialData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.partialUpdate(patchObject).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PATCH' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should return a list of DeliveryAttempt', () => {
      const returnedFromService = { ...requireRestSample };

      const expected = { ...sampleWithRequiredData };

      service.query().subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush([returnedFromService]);
      httpMock.verify();
      expect(expectedResult).toMatchObject([expected]);
    });

    it('should delete a DeliveryAttempt', () => {
      const expected = true;

      service.delete(123).subscribe(resp => (expectedResult = resp.ok));

      const req = httpMock.expectOne({ method: 'DELETE' });
      req.flush({ status: 200 });
      expect(expectedResult).toBe(expected);
    });

    describe('addDeliveryAttemptToCollectionIfMissing', () => {
      it('should add a DeliveryAttempt to an empty array', () => {
        const deliveryAttempt: IDeliveryAttempt = sampleWithRequiredData;
        expectedResult = service.addDeliveryAttemptToCollectionIfMissing([], deliveryAttempt);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(deliveryAttempt);
      });

      it('should not add a DeliveryAttempt to an array that contains it', () => {
        const deliveryAttempt: IDeliveryAttempt = sampleWithRequiredData;
        const deliveryAttemptCollection: IDeliveryAttempt[] = [
          {
            ...deliveryAttempt,
          },
          sampleWithPartialData,
        ];
        expectedResult = service.addDeliveryAttemptToCollectionIfMissing(deliveryAttemptCollection, deliveryAttempt);
        expect(expectedResult).toHaveLength(2);
      });

      it("should add a DeliveryAttempt to an array that doesn't contain it", () => {
        const deliveryAttempt: IDeliveryAttempt = sampleWithRequiredData;
        const deliveryAttemptCollection: IDeliveryAttempt[] = [sampleWithPartialData];
        expectedResult = service.addDeliveryAttemptToCollectionIfMissing(deliveryAttemptCollection, deliveryAttempt);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(deliveryAttempt);
      });

      it('should add only unique DeliveryAttempt to an array', () => {
        const deliveryAttemptArray: IDeliveryAttempt[] = [sampleWithRequiredData, sampleWithPartialData, sampleWithFullData];
        const deliveryAttemptCollection: IDeliveryAttempt[] = [sampleWithRequiredData];
        expectedResult = service.addDeliveryAttemptToCollectionIfMissing(deliveryAttemptCollection, ...deliveryAttemptArray);
        expect(expectedResult).toHaveLength(3);
      });

      it('should accept varargs', () => {
        const deliveryAttempt: IDeliveryAttempt = sampleWithRequiredData;
        const deliveryAttempt2: IDeliveryAttempt = sampleWithPartialData;
        expectedResult = service.addDeliveryAttemptToCollectionIfMissing([], deliveryAttempt, deliveryAttempt2);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(deliveryAttempt);
        expect(expectedResult).toContain(deliveryAttempt2);
      });

      it('should accept null and undefined values', () => {
        const deliveryAttempt: IDeliveryAttempt = sampleWithRequiredData;
        expectedResult = service.addDeliveryAttemptToCollectionIfMissing([], null, deliveryAttempt, undefined);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(deliveryAttempt);
      });

      it('should return initial array if no DeliveryAttempt is added', () => {
        const deliveryAttemptCollection: IDeliveryAttempt[] = [sampleWithRequiredData];
        expectedResult = service.addDeliveryAttemptToCollectionIfMissing(deliveryAttemptCollection, undefined, null);
        expect(expectedResult).toEqual(deliveryAttemptCollection);
      });
    });

    describe('compareDeliveryAttempt', () => {
      it('Should return true if both entities are null', () => {
        const entity1 = null;
        const entity2 = null;

        const compareResult = service.compareDeliveryAttempt(entity1, entity2);

        expect(compareResult).toEqual(true);
      });

      it('Should return false if one entity is null', () => {
        const entity1 = { id: 123 };
        const entity2 = null;

        const compareResult1 = service.compareDeliveryAttempt(entity1, entity2);
        const compareResult2 = service.compareDeliveryAttempt(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('Should return false if primaryKey differs', () => {
        const entity1 = { id: 123 };
        const entity2 = { id: 456 };

        const compareResult1 = service.compareDeliveryAttempt(entity1, entity2);
        const compareResult2 = service.compareDeliveryAttempt(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('Should return false if primaryKey matches', () => {
        const entity1 = { id: 123 };
        const entity2 = { id: 123 };

        const compareResult1 = service.compareDeliveryAttempt(entity1, entity2);
        const compareResult2 = service.compareDeliveryAttempt(entity2, entity1);

        expect(compareResult1).toEqual(true);
        expect(compareResult2).toEqual(true);
      });
    });
  });

  afterEach(() => {
    httpMock.verify();
  });
});
