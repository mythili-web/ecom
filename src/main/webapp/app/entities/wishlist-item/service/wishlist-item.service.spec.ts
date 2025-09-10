import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';

import { IWishlistItem } from '../wishlist-item.model';
import { sampleWithRequiredData, sampleWithNewData, sampleWithPartialData, sampleWithFullData } from '../wishlist-item.test-samples';

import { WishlistItemService, RestWishlistItem } from './wishlist-item.service';

const requireRestSample: RestWishlistItem = {
  ...sampleWithRequiredData,
  addedAt: sampleWithRequiredData.addedAt?.toJSON(),
};

describe('WishlistItem Service', () => {
  let service: WishlistItemService;
  let httpMock: HttpTestingController;
  let expectedResult: IWishlistItem | IWishlistItem[] | boolean | null;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
    });
    expectedResult = null;
    service = TestBed.inject(WishlistItemService);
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

    it('should create a WishlistItem', () => {
      // eslint-disable-next-line @typescript-eslint/no-unused-vars
      const wishlistItem = { ...sampleWithNewData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.create(wishlistItem).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'POST' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should update a WishlistItem', () => {
      const wishlistItem = { ...sampleWithRequiredData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.update(wishlistItem).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PUT' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should partial update a WishlistItem', () => {
      const patchObject = { ...sampleWithPartialData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.partialUpdate(patchObject).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PATCH' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should return a list of WishlistItem', () => {
      const returnedFromService = { ...requireRestSample };

      const expected = { ...sampleWithRequiredData };

      service.query().subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush([returnedFromService]);
      httpMock.verify();
      expect(expectedResult).toMatchObject([expected]);
    });

    it('should delete a WishlistItem', () => {
      const expected = true;

      service.delete(123).subscribe(resp => (expectedResult = resp.ok));

      const req = httpMock.expectOne({ method: 'DELETE' });
      req.flush({ status: 200 });
      expect(expectedResult).toBe(expected);
    });

    describe('addWishlistItemToCollectionIfMissing', () => {
      it('should add a WishlistItem to an empty array', () => {
        const wishlistItem: IWishlistItem = sampleWithRequiredData;
        expectedResult = service.addWishlistItemToCollectionIfMissing([], wishlistItem);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(wishlistItem);
      });

      it('should not add a WishlistItem to an array that contains it', () => {
        const wishlistItem: IWishlistItem = sampleWithRequiredData;
        const wishlistItemCollection: IWishlistItem[] = [
          {
            ...wishlistItem,
          },
          sampleWithPartialData,
        ];
        expectedResult = service.addWishlistItemToCollectionIfMissing(wishlistItemCollection, wishlistItem);
        expect(expectedResult).toHaveLength(2);
      });

      it("should add a WishlistItem to an array that doesn't contain it", () => {
        const wishlistItem: IWishlistItem = sampleWithRequiredData;
        const wishlistItemCollection: IWishlistItem[] = [sampleWithPartialData];
        expectedResult = service.addWishlistItemToCollectionIfMissing(wishlistItemCollection, wishlistItem);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(wishlistItem);
      });

      it('should add only unique WishlistItem to an array', () => {
        const wishlistItemArray: IWishlistItem[] = [sampleWithRequiredData, sampleWithPartialData, sampleWithFullData];
        const wishlistItemCollection: IWishlistItem[] = [sampleWithRequiredData];
        expectedResult = service.addWishlistItemToCollectionIfMissing(wishlistItemCollection, ...wishlistItemArray);
        expect(expectedResult).toHaveLength(3);
      });

      it('should accept varargs', () => {
        const wishlistItem: IWishlistItem = sampleWithRequiredData;
        const wishlistItem2: IWishlistItem = sampleWithPartialData;
        expectedResult = service.addWishlistItemToCollectionIfMissing([], wishlistItem, wishlistItem2);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(wishlistItem);
        expect(expectedResult).toContain(wishlistItem2);
      });

      it('should accept null and undefined values', () => {
        const wishlistItem: IWishlistItem = sampleWithRequiredData;
        expectedResult = service.addWishlistItemToCollectionIfMissing([], null, wishlistItem, undefined);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(wishlistItem);
      });

      it('should return initial array if no WishlistItem is added', () => {
        const wishlistItemCollection: IWishlistItem[] = [sampleWithRequiredData];
        expectedResult = service.addWishlistItemToCollectionIfMissing(wishlistItemCollection, undefined, null);
        expect(expectedResult).toEqual(wishlistItemCollection);
      });
    });

    describe('compareWishlistItem', () => {
      it('Should return true if both entities are null', () => {
        const entity1 = null;
        const entity2 = null;

        const compareResult = service.compareWishlistItem(entity1, entity2);

        expect(compareResult).toEqual(true);
      });

      it('Should return false if one entity is null', () => {
        const entity1 = { id: 123 };
        const entity2 = null;

        const compareResult1 = service.compareWishlistItem(entity1, entity2);
        const compareResult2 = service.compareWishlistItem(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('Should return false if primaryKey differs', () => {
        const entity1 = { id: 123 };
        const entity2 = { id: 456 };

        const compareResult1 = service.compareWishlistItem(entity1, entity2);
        const compareResult2 = service.compareWishlistItem(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('Should return false if primaryKey matches', () => {
        const entity1 = { id: 123 };
        const entity2 = { id: 123 };

        const compareResult1 = service.compareWishlistItem(entity1, entity2);
        const compareResult2 = service.compareWishlistItem(entity2, entity1);

        expect(compareResult1).toEqual(true);
        expect(compareResult2).toEqual(true);
      });
    });
  });

  afterEach(() => {
    httpMock.verify();
  });
});
