import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';

import { IGiftCardDesign } from '../gift-card-design.model';
import { sampleWithRequiredData, sampleWithNewData, sampleWithPartialData, sampleWithFullData } from '../gift-card-design.test-samples';

import { GiftCardDesignService, RestGiftCardDesign } from './gift-card-design.service';

const requireRestSample: RestGiftCardDesign = {
  ...sampleWithRequiredData,
  createdAt: sampleWithRequiredData.createdAt?.toJSON(),
};

describe('GiftCardDesign Service', () => {
  let service: GiftCardDesignService;
  let httpMock: HttpTestingController;
  let expectedResult: IGiftCardDesign | IGiftCardDesign[] | boolean | null;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
    });
    expectedResult = null;
    service = TestBed.inject(GiftCardDesignService);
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

    it('should create a GiftCardDesign', () => {
      // eslint-disable-next-line @typescript-eslint/no-unused-vars
      const giftCardDesign = { ...sampleWithNewData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.create(giftCardDesign).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'POST' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should update a GiftCardDesign', () => {
      const giftCardDesign = { ...sampleWithRequiredData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.update(giftCardDesign).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PUT' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should partial update a GiftCardDesign', () => {
      const patchObject = { ...sampleWithPartialData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.partialUpdate(patchObject).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PATCH' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should return a list of GiftCardDesign', () => {
      const returnedFromService = { ...requireRestSample };

      const expected = { ...sampleWithRequiredData };

      service.query().subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush([returnedFromService]);
      httpMock.verify();
      expect(expectedResult).toMatchObject([expected]);
    });

    it('should delete a GiftCardDesign', () => {
      const expected = true;

      service.delete(123).subscribe(resp => (expectedResult = resp.ok));

      const req = httpMock.expectOne({ method: 'DELETE' });
      req.flush({ status: 200 });
      expect(expectedResult).toBe(expected);
    });

    describe('addGiftCardDesignToCollectionIfMissing', () => {
      it('should add a GiftCardDesign to an empty array', () => {
        const giftCardDesign: IGiftCardDesign = sampleWithRequiredData;
        expectedResult = service.addGiftCardDesignToCollectionIfMissing([], giftCardDesign);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(giftCardDesign);
      });

      it('should not add a GiftCardDesign to an array that contains it', () => {
        const giftCardDesign: IGiftCardDesign = sampleWithRequiredData;
        const giftCardDesignCollection: IGiftCardDesign[] = [
          {
            ...giftCardDesign,
          },
          sampleWithPartialData,
        ];
        expectedResult = service.addGiftCardDesignToCollectionIfMissing(giftCardDesignCollection, giftCardDesign);
        expect(expectedResult).toHaveLength(2);
      });

      it("should add a GiftCardDesign to an array that doesn't contain it", () => {
        const giftCardDesign: IGiftCardDesign = sampleWithRequiredData;
        const giftCardDesignCollection: IGiftCardDesign[] = [sampleWithPartialData];
        expectedResult = service.addGiftCardDesignToCollectionIfMissing(giftCardDesignCollection, giftCardDesign);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(giftCardDesign);
      });

      it('should add only unique GiftCardDesign to an array', () => {
        const giftCardDesignArray: IGiftCardDesign[] = [sampleWithRequiredData, sampleWithPartialData, sampleWithFullData];
        const giftCardDesignCollection: IGiftCardDesign[] = [sampleWithRequiredData];
        expectedResult = service.addGiftCardDesignToCollectionIfMissing(giftCardDesignCollection, ...giftCardDesignArray);
        expect(expectedResult).toHaveLength(3);
      });

      it('should accept varargs', () => {
        const giftCardDesign: IGiftCardDesign = sampleWithRequiredData;
        const giftCardDesign2: IGiftCardDesign = sampleWithPartialData;
        expectedResult = service.addGiftCardDesignToCollectionIfMissing([], giftCardDesign, giftCardDesign2);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(giftCardDesign);
        expect(expectedResult).toContain(giftCardDesign2);
      });

      it('should accept null and undefined values', () => {
        const giftCardDesign: IGiftCardDesign = sampleWithRequiredData;
        expectedResult = service.addGiftCardDesignToCollectionIfMissing([], null, giftCardDesign, undefined);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(giftCardDesign);
      });

      it('should return initial array if no GiftCardDesign is added', () => {
        const giftCardDesignCollection: IGiftCardDesign[] = [sampleWithRequiredData];
        expectedResult = service.addGiftCardDesignToCollectionIfMissing(giftCardDesignCollection, undefined, null);
        expect(expectedResult).toEqual(giftCardDesignCollection);
      });
    });

    describe('compareGiftCardDesign', () => {
      it('Should return true if both entities are null', () => {
        const entity1 = null;
        const entity2 = null;

        const compareResult = service.compareGiftCardDesign(entity1, entity2);

        expect(compareResult).toEqual(true);
      });

      it('Should return false if one entity is null', () => {
        const entity1 = { id: 123 };
        const entity2 = null;

        const compareResult1 = service.compareGiftCardDesign(entity1, entity2);
        const compareResult2 = service.compareGiftCardDesign(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('Should return false if primaryKey differs', () => {
        const entity1 = { id: 123 };
        const entity2 = { id: 456 };

        const compareResult1 = service.compareGiftCardDesign(entity1, entity2);
        const compareResult2 = service.compareGiftCardDesign(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('Should return false if primaryKey matches', () => {
        const entity1 = { id: 123 };
        const entity2 = { id: 123 };

        const compareResult1 = service.compareGiftCardDesign(entity1, entity2);
        const compareResult2 = service.compareGiftCardDesign(entity2, entity1);

        expect(compareResult1).toEqual(true);
        expect(compareResult2).toEqual(true);
      });
    });
  });

  afterEach(() => {
    httpMock.verify();
  });
});
