import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';

import { DATE_FORMAT } from 'app/config/input.constants';
import { IGiftCard } from '../gift-card.model';
import { sampleWithRequiredData, sampleWithNewData, sampleWithPartialData, sampleWithFullData } from '../gift-card.test-samples';

import { GiftCardService, RestGiftCard } from './gift-card.service';

const requireRestSample: RestGiftCard = {
  ...sampleWithRequiredData,
  issuedDate: sampleWithRequiredData.issuedDate?.toJSON(),
  activationDate: sampleWithRequiredData.activationDate?.toJSON(),
  expiryDate: sampleWithRequiredData.expiryDate?.format(DATE_FORMAT),
  scheduledDeliveryDate: sampleWithRequiredData.scheduledDeliveryDate?.format(DATE_FORMAT),
  deliveredAt: sampleWithRequiredData.deliveredAt?.toJSON(),
  lastUsedAt: sampleWithRequiredData.lastUsedAt?.toJSON(),
  createdAt: sampleWithRequiredData.createdAt?.toJSON(),
  updatedAt: sampleWithRequiredData.updatedAt?.toJSON(),
};

describe('GiftCard Service', () => {
  let service: GiftCardService;
  let httpMock: HttpTestingController;
  let expectedResult: IGiftCard | IGiftCard[] | boolean | null;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
    });
    expectedResult = null;
    service = TestBed.inject(GiftCardService);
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

    it('should create a GiftCard', () => {
      // eslint-disable-next-line @typescript-eslint/no-unused-vars
      const giftCard = { ...sampleWithNewData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.create(giftCard).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'POST' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should update a GiftCard', () => {
      const giftCard = { ...sampleWithRequiredData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.update(giftCard).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PUT' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should partial update a GiftCard', () => {
      const patchObject = { ...sampleWithPartialData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.partialUpdate(patchObject).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PATCH' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should return a list of GiftCard', () => {
      const returnedFromService = { ...requireRestSample };

      const expected = { ...sampleWithRequiredData };

      service.query().subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush([returnedFromService]);
      httpMock.verify();
      expect(expectedResult).toMatchObject([expected]);
    });

    it('should delete a GiftCard', () => {
      const expected = true;

      service.delete(123).subscribe(resp => (expectedResult = resp.ok));

      const req = httpMock.expectOne({ method: 'DELETE' });
      req.flush({ status: 200 });
      expect(expectedResult).toBe(expected);
    });

    describe('addGiftCardToCollectionIfMissing', () => {
      it('should add a GiftCard to an empty array', () => {
        const giftCard: IGiftCard = sampleWithRequiredData;
        expectedResult = service.addGiftCardToCollectionIfMissing([], giftCard);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(giftCard);
      });

      it('should not add a GiftCard to an array that contains it', () => {
        const giftCard: IGiftCard = sampleWithRequiredData;
        const giftCardCollection: IGiftCard[] = [
          {
            ...giftCard,
          },
          sampleWithPartialData,
        ];
        expectedResult = service.addGiftCardToCollectionIfMissing(giftCardCollection, giftCard);
        expect(expectedResult).toHaveLength(2);
      });

      it("should add a GiftCard to an array that doesn't contain it", () => {
        const giftCard: IGiftCard = sampleWithRequiredData;
        const giftCardCollection: IGiftCard[] = [sampleWithPartialData];
        expectedResult = service.addGiftCardToCollectionIfMissing(giftCardCollection, giftCard);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(giftCard);
      });

      it('should add only unique GiftCard to an array', () => {
        const giftCardArray: IGiftCard[] = [sampleWithRequiredData, sampleWithPartialData, sampleWithFullData];
        const giftCardCollection: IGiftCard[] = [sampleWithRequiredData];
        expectedResult = service.addGiftCardToCollectionIfMissing(giftCardCollection, ...giftCardArray);
        expect(expectedResult).toHaveLength(3);
      });

      it('should accept varargs', () => {
        const giftCard: IGiftCard = sampleWithRequiredData;
        const giftCard2: IGiftCard = sampleWithPartialData;
        expectedResult = service.addGiftCardToCollectionIfMissing([], giftCard, giftCard2);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(giftCard);
        expect(expectedResult).toContain(giftCard2);
      });

      it('should accept null and undefined values', () => {
        const giftCard: IGiftCard = sampleWithRequiredData;
        expectedResult = service.addGiftCardToCollectionIfMissing([], null, giftCard, undefined);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(giftCard);
      });

      it('should return initial array if no GiftCard is added', () => {
        const giftCardCollection: IGiftCard[] = [sampleWithRequiredData];
        expectedResult = service.addGiftCardToCollectionIfMissing(giftCardCollection, undefined, null);
        expect(expectedResult).toEqual(giftCardCollection);
      });
    });

    describe('compareGiftCard', () => {
      it('Should return true if both entities are null', () => {
        const entity1 = null;
        const entity2 = null;

        const compareResult = service.compareGiftCard(entity1, entity2);

        expect(compareResult).toEqual(true);
      });

      it('Should return false if one entity is null', () => {
        const entity1 = { id: 123 };
        const entity2 = null;

        const compareResult1 = service.compareGiftCard(entity1, entity2);
        const compareResult2 = service.compareGiftCard(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('Should return false if primaryKey differs', () => {
        const entity1 = { id: 123 };
        const entity2 = { id: 456 };

        const compareResult1 = service.compareGiftCard(entity1, entity2);
        const compareResult2 = service.compareGiftCard(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('Should return false if primaryKey matches', () => {
        const entity1 = { id: 123 };
        const entity2 = { id: 123 };

        const compareResult1 = service.compareGiftCard(entity1, entity2);
        const compareResult2 = service.compareGiftCard(entity2, entity1);

        expect(compareResult1).toEqual(true);
        expect(compareResult2).toEqual(true);
      });
    });
  });

  afterEach(() => {
    httpMock.verify();
  });
});
