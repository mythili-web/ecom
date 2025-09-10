import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';

import { IGiftCardTransaction } from '../gift-card-transaction.model';
import {
  sampleWithRequiredData,
  sampleWithNewData,
  sampleWithPartialData,
  sampleWithFullData,
} from '../gift-card-transaction.test-samples';

import { GiftCardTransactionService, RestGiftCardTransaction } from './gift-card-transaction.service';

const requireRestSample: RestGiftCardTransaction = {
  ...sampleWithRequiredData,
  transactionDate: sampleWithRequiredData.transactionDate?.toJSON(),
  reversedAt: sampleWithRequiredData.reversedAt?.toJSON(),
};

describe('GiftCardTransaction Service', () => {
  let service: GiftCardTransactionService;
  let httpMock: HttpTestingController;
  let expectedResult: IGiftCardTransaction | IGiftCardTransaction[] | boolean | null;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
    });
    expectedResult = null;
    service = TestBed.inject(GiftCardTransactionService);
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

    it('should create a GiftCardTransaction', () => {
      // eslint-disable-next-line @typescript-eslint/no-unused-vars
      const giftCardTransaction = { ...sampleWithNewData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.create(giftCardTransaction).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'POST' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should update a GiftCardTransaction', () => {
      const giftCardTransaction = { ...sampleWithRequiredData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.update(giftCardTransaction).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PUT' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should partial update a GiftCardTransaction', () => {
      const patchObject = { ...sampleWithPartialData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.partialUpdate(patchObject).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PATCH' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should return a list of GiftCardTransaction', () => {
      const returnedFromService = { ...requireRestSample };

      const expected = { ...sampleWithRequiredData };

      service.query().subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush([returnedFromService]);
      httpMock.verify();
      expect(expectedResult).toMatchObject([expected]);
    });

    it('should delete a GiftCardTransaction', () => {
      const expected = true;

      service.delete(123).subscribe(resp => (expectedResult = resp.ok));

      const req = httpMock.expectOne({ method: 'DELETE' });
      req.flush({ status: 200 });
      expect(expectedResult).toBe(expected);
    });

    describe('addGiftCardTransactionToCollectionIfMissing', () => {
      it('should add a GiftCardTransaction to an empty array', () => {
        const giftCardTransaction: IGiftCardTransaction = sampleWithRequiredData;
        expectedResult = service.addGiftCardTransactionToCollectionIfMissing([], giftCardTransaction);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(giftCardTransaction);
      });

      it('should not add a GiftCardTransaction to an array that contains it', () => {
        const giftCardTransaction: IGiftCardTransaction = sampleWithRequiredData;
        const giftCardTransactionCollection: IGiftCardTransaction[] = [
          {
            ...giftCardTransaction,
          },
          sampleWithPartialData,
        ];
        expectedResult = service.addGiftCardTransactionToCollectionIfMissing(giftCardTransactionCollection, giftCardTransaction);
        expect(expectedResult).toHaveLength(2);
      });

      it("should add a GiftCardTransaction to an array that doesn't contain it", () => {
        const giftCardTransaction: IGiftCardTransaction = sampleWithRequiredData;
        const giftCardTransactionCollection: IGiftCardTransaction[] = [sampleWithPartialData];
        expectedResult = service.addGiftCardTransactionToCollectionIfMissing(giftCardTransactionCollection, giftCardTransaction);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(giftCardTransaction);
      });

      it('should add only unique GiftCardTransaction to an array', () => {
        const giftCardTransactionArray: IGiftCardTransaction[] = [sampleWithRequiredData, sampleWithPartialData, sampleWithFullData];
        const giftCardTransactionCollection: IGiftCardTransaction[] = [sampleWithRequiredData];
        expectedResult = service.addGiftCardTransactionToCollectionIfMissing(giftCardTransactionCollection, ...giftCardTransactionArray);
        expect(expectedResult).toHaveLength(3);
      });

      it('should accept varargs', () => {
        const giftCardTransaction: IGiftCardTransaction = sampleWithRequiredData;
        const giftCardTransaction2: IGiftCardTransaction = sampleWithPartialData;
        expectedResult = service.addGiftCardTransactionToCollectionIfMissing([], giftCardTransaction, giftCardTransaction2);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(giftCardTransaction);
        expect(expectedResult).toContain(giftCardTransaction2);
      });

      it('should accept null and undefined values', () => {
        const giftCardTransaction: IGiftCardTransaction = sampleWithRequiredData;
        expectedResult = service.addGiftCardTransactionToCollectionIfMissing([], null, giftCardTransaction, undefined);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(giftCardTransaction);
      });

      it('should return initial array if no GiftCardTransaction is added', () => {
        const giftCardTransactionCollection: IGiftCardTransaction[] = [sampleWithRequiredData];
        expectedResult = service.addGiftCardTransactionToCollectionIfMissing(giftCardTransactionCollection, undefined, null);
        expect(expectedResult).toEqual(giftCardTransactionCollection);
      });
    });

    describe('compareGiftCardTransaction', () => {
      it('Should return true if both entities are null', () => {
        const entity1 = null;
        const entity2 = null;

        const compareResult = service.compareGiftCardTransaction(entity1, entity2);

        expect(compareResult).toEqual(true);
      });

      it('Should return false if one entity is null', () => {
        const entity1 = { id: 123 };
        const entity2 = null;

        const compareResult1 = service.compareGiftCardTransaction(entity1, entity2);
        const compareResult2 = service.compareGiftCardTransaction(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('Should return false if primaryKey differs', () => {
        const entity1 = { id: 123 };
        const entity2 = { id: 456 };

        const compareResult1 = service.compareGiftCardTransaction(entity1, entity2);
        const compareResult2 = service.compareGiftCardTransaction(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('Should return false if primaryKey matches', () => {
        const entity1 = { id: 123 };
        const entity2 = { id: 123 };

        const compareResult1 = service.compareGiftCardTransaction(entity1, entity2);
        const compareResult2 = service.compareGiftCardTransaction(entity2, entity1);

        expect(compareResult1).toEqual(true);
        expect(compareResult2).toEqual(true);
      });
    });
  });

  afterEach(() => {
    httpMock.verify();
  });
});
