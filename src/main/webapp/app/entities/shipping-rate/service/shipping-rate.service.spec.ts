import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';

import { DATE_FORMAT } from 'app/config/input.constants';
import { IShippingRate } from '../shipping-rate.model';
import { sampleWithRequiredData, sampleWithNewData, sampleWithPartialData, sampleWithFullData } from '../shipping-rate.test-samples';

import { ShippingRateService, RestShippingRate } from './shipping-rate.service';

const requireRestSample: RestShippingRate = {
  ...sampleWithRequiredData,
  validFrom: sampleWithRequiredData.validFrom?.format(DATE_FORMAT),
  validUntil: sampleWithRequiredData.validUntil?.format(DATE_FORMAT),
  createdAt: sampleWithRequiredData.createdAt?.toJSON(),
};

describe('ShippingRate Service', () => {
  let service: ShippingRateService;
  let httpMock: HttpTestingController;
  let expectedResult: IShippingRate | IShippingRate[] | boolean | null;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
    });
    expectedResult = null;
    service = TestBed.inject(ShippingRateService);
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

    it('should create a ShippingRate', () => {
      // eslint-disable-next-line @typescript-eslint/no-unused-vars
      const shippingRate = { ...sampleWithNewData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.create(shippingRate).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'POST' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should update a ShippingRate', () => {
      const shippingRate = { ...sampleWithRequiredData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.update(shippingRate).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PUT' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should partial update a ShippingRate', () => {
      const patchObject = { ...sampleWithPartialData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.partialUpdate(patchObject).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PATCH' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should return a list of ShippingRate', () => {
      const returnedFromService = { ...requireRestSample };

      const expected = { ...sampleWithRequiredData };

      service.query().subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush([returnedFromService]);
      httpMock.verify();
      expect(expectedResult).toMatchObject([expected]);
    });

    it('should delete a ShippingRate', () => {
      const expected = true;

      service.delete(123).subscribe(resp => (expectedResult = resp.ok));

      const req = httpMock.expectOne({ method: 'DELETE' });
      req.flush({ status: 200 });
      expect(expectedResult).toBe(expected);
    });

    describe('addShippingRateToCollectionIfMissing', () => {
      it('should add a ShippingRate to an empty array', () => {
        const shippingRate: IShippingRate = sampleWithRequiredData;
        expectedResult = service.addShippingRateToCollectionIfMissing([], shippingRate);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(shippingRate);
      });

      it('should not add a ShippingRate to an array that contains it', () => {
        const shippingRate: IShippingRate = sampleWithRequiredData;
        const shippingRateCollection: IShippingRate[] = [
          {
            ...shippingRate,
          },
          sampleWithPartialData,
        ];
        expectedResult = service.addShippingRateToCollectionIfMissing(shippingRateCollection, shippingRate);
        expect(expectedResult).toHaveLength(2);
      });

      it("should add a ShippingRate to an array that doesn't contain it", () => {
        const shippingRate: IShippingRate = sampleWithRequiredData;
        const shippingRateCollection: IShippingRate[] = [sampleWithPartialData];
        expectedResult = service.addShippingRateToCollectionIfMissing(shippingRateCollection, shippingRate);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(shippingRate);
      });

      it('should add only unique ShippingRate to an array', () => {
        const shippingRateArray: IShippingRate[] = [sampleWithRequiredData, sampleWithPartialData, sampleWithFullData];
        const shippingRateCollection: IShippingRate[] = [sampleWithRequiredData];
        expectedResult = service.addShippingRateToCollectionIfMissing(shippingRateCollection, ...shippingRateArray);
        expect(expectedResult).toHaveLength(3);
      });

      it('should accept varargs', () => {
        const shippingRate: IShippingRate = sampleWithRequiredData;
        const shippingRate2: IShippingRate = sampleWithPartialData;
        expectedResult = service.addShippingRateToCollectionIfMissing([], shippingRate, shippingRate2);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(shippingRate);
        expect(expectedResult).toContain(shippingRate2);
      });

      it('should accept null and undefined values', () => {
        const shippingRate: IShippingRate = sampleWithRequiredData;
        expectedResult = service.addShippingRateToCollectionIfMissing([], null, shippingRate, undefined);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(shippingRate);
      });

      it('should return initial array if no ShippingRate is added', () => {
        const shippingRateCollection: IShippingRate[] = [sampleWithRequiredData];
        expectedResult = service.addShippingRateToCollectionIfMissing(shippingRateCollection, undefined, null);
        expect(expectedResult).toEqual(shippingRateCollection);
      });
    });

    describe('compareShippingRate', () => {
      it('Should return true if both entities are null', () => {
        const entity1 = null;
        const entity2 = null;

        const compareResult = service.compareShippingRate(entity1, entity2);

        expect(compareResult).toEqual(true);
      });

      it('Should return false if one entity is null', () => {
        const entity1 = { id: 123 };
        const entity2 = null;

        const compareResult1 = service.compareShippingRate(entity1, entity2);
        const compareResult2 = service.compareShippingRate(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('Should return false if primaryKey differs', () => {
        const entity1 = { id: 123 };
        const entity2 = { id: 456 };

        const compareResult1 = service.compareShippingRate(entity1, entity2);
        const compareResult2 = service.compareShippingRate(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('Should return false if primaryKey matches', () => {
        const entity1 = { id: 123 };
        const entity2 = { id: 123 };

        const compareResult1 = service.compareShippingRate(entity1, entity2);
        const compareResult2 = service.compareShippingRate(entity2, entity1);

        expect(compareResult1).toEqual(true);
        expect(compareResult2).toEqual(true);
      });
    });
  });

  afterEach(() => {
    httpMock.verify();
  });
});
