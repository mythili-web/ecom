import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';

import { ICouponUsage } from '../coupon-usage.model';
import { sampleWithRequiredData, sampleWithNewData, sampleWithPartialData, sampleWithFullData } from '../coupon-usage.test-samples';

import { CouponUsageService, RestCouponUsage } from './coupon-usage.service';

const requireRestSample: RestCouponUsage = {
  ...sampleWithRequiredData,
  usageDate: sampleWithRequiredData.usageDate?.toJSON(),
};

describe('CouponUsage Service', () => {
  let service: CouponUsageService;
  let httpMock: HttpTestingController;
  let expectedResult: ICouponUsage | ICouponUsage[] | boolean | null;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
    });
    expectedResult = null;
    service = TestBed.inject(CouponUsageService);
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

    it('should create a CouponUsage', () => {
      // eslint-disable-next-line @typescript-eslint/no-unused-vars
      const couponUsage = { ...sampleWithNewData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.create(couponUsage).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'POST' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should update a CouponUsage', () => {
      const couponUsage = { ...sampleWithRequiredData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.update(couponUsage).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PUT' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should partial update a CouponUsage', () => {
      const patchObject = { ...sampleWithPartialData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.partialUpdate(patchObject).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PATCH' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should return a list of CouponUsage', () => {
      const returnedFromService = { ...requireRestSample };

      const expected = { ...sampleWithRequiredData };

      service.query().subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush([returnedFromService]);
      httpMock.verify();
      expect(expectedResult).toMatchObject([expected]);
    });

    it('should delete a CouponUsage', () => {
      const expected = true;

      service.delete(123).subscribe(resp => (expectedResult = resp.ok));

      const req = httpMock.expectOne({ method: 'DELETE' });
      req.flush({ status: 200 });
      expect(expectedResult).toBe(expected);
    });

    describe('addCouponUsageToCollectionIfMissing', () => {
      it('should add a CouponUsage to an empty array', () => {
        const couponUsage: ICouponUsage = sampleWithRequiredData;
        expectedResult = service.addCouponUsageToCollectionIfMissing([], couponUsage);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(couponUsage);
      });

      it('should not add a CouponUsage to an array that contains it', () => {
        const couponUsage: ICouponUsage = sampleWithRequiredData;
        const couponUsageCollection: ICouponUsage[] = [
          {
            ...couponUsage,
          },
          sampleWithPartialData,
        ];
        expectedResult = service.addCouponUsageToCollectionIfMissing(couponUsageCollection, couponUsage);
        expect(expectedResult).toHaveLength(2);
      });

      it("should add a CouponUsage to an array that doesn't contain it", () => {
        const couponUsage: ICouponUsage = sampleWithRequiredData;
        const couponUsageCollection: ICouponUsage[] = [sampleWithPartialData];
        expectedResult = service.addCouponUsageToCollectionIfMissing(couponUsageCollection, couponUsage);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(couponUsage);
      });

      it('should add only unique CouponUsage to an array', () => {
        const couponUsageArray: ICouponUsage[] = [sampleWithRequiredData, sampleWithPartialData, sampleWithFullData];
        const couponUsageCollection: ICouponUsage[] = [sampleWithRequiredData];
        expectedResult = service.addCouponUsageToCollectionIfMissing(couponUsageCollection, ...couponUsageArray);
        expect(expectedResult).toHaveLength(3);
      });

      it('should accept varargs', () => {
        const couponUsage: ICouponUsage = sampleWithRequiredData;
        const couponUsage2: ICouponUsage = sampleWithPartialData;
        expectedResult = service.addCouponUsageToCollectionIfMissing([], couponUsage, couponUsage2);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(couponUsage);
        expect(expectedResult).toContain(couponUsage2);
      });

      it('should accept null and undefined values', () => {
        const couponUsage: ICouponUsage = sampleWithRequiredData;
        expectedResult = service.addCouponUsageToCollectionIfMissing([], null, couponUsage, undefined);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(couponUsage);
      });

      it('should return initial array if no CouponUsage is added', () => {
        const couponUsageCollection: ICouponUsage[] = [sampleWithRequiredData];
        expectedResult = service.addCouponUsageToCollectionIfMissing(couponUsageCollection, undefined, null);
        expect(expectedResult).toEqual(couponUsageCollection);
      });
    });

    describe('compareCouponUsage', () => {
      it('Should return true if both entities are null', () => {
        const entity1 = null;
        const entity2 = null;

        const compareResult = service.compareCouponUsage(entity1, entity2);

        expect(compareResult).toEqual(true);
      });

      it('Should return false if one entity is null', () => {
        const entity1 = { id: 123 };
        const entity2 = null;

        const compareResult1 = service.compareCouponUsage(entity1, entity2);
        const compareResult2 = service.compareCouponUsage(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('Should return false if primaryKey differs', () => {
        const entity1 = { id: 123 };
        const entity2 = { id: 456 };

        const compareResult1 = service.compareCouponUsage(entity1, entity2);
        const compareResult2 = service.compareCouponUsage(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('Should return false if primaryKey matches', () => {
        const entity1 = { id: 123 };
        const entity2 = { id: 123 };

        const compareResult1 = service.compareCouponUsage(entity1, entity2);
        const compareResult2 = service.compareCouponUsage(entity2, entity1);

        expect(compareResult1).toEqual(true);
        expect(compareResult2).toEqual(true);
      });
    });
  });

  afterEach(() => {
    httpMock.verify();
  });
});
