import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';

import { IShippingMethod } from '../shipping-method.model';
import { sampleWithRequiredData, sampleWithNewData, sampleWithPartialData, sampleWithFullData } from '../shipping-method.test-samples';

import { ShippingMethodService, RestShippingMethod } from './shipping-method.service';

const requireRestSample: RestShippingMethod = {
  ...sampleWithRequiredData,
  createdAt: sampleWithRequiredData.createdAt?.toJSON(),
  updatedAt: sampleWithRequiredData.updatedAt?.toJSON(),
};

describe('ShippingMethod Service', () => {
  let service: ShippingMethodService;
  let httpMock: HttpTestingController;
  let expectedResult: IShippingMethod | IShippingMethod[] | boolean | null;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
    });
    expectedResult = null;
    service = TestBed.inject(ShippingMethodService);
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

    it('should create a ShippingMethod', () => {
      // eslint-disable-next-line @typescript-eslint/no-unused-vars
      const shippingMethod = { ...sampleWithNewData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.create(shippingMethod).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'POST' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should update a ShippingMethod', () => {
      const shippingMethod = { ...sampleWithRequiredData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.update(shippingMethod).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PUT' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should partial update a ShippingMethod', () => {
      const patchObject = { ...sampleWithPartialData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.partialUpdate(patchObject).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PATCH' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should return a list of ShippingMethod', () => {
      const returnedFromService = { ...requireRestSample };

      const expected = { ...sampleWithRequiredData };

      service.query().subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush([returnedFromService]);
      httpMock.verify();
      expect(expectedResult).toMatchObject([expected]);
    });

    it('should delete a ShippingMethod', () => {
      const expected = true;

      service.delete(123).subscribe(resp => (expectedResult = resp.ok));

      const req = httpMock.expectOne({ method: 'DELETE' });
      req.flush({ status: 200 });
      expect(expectedResult).toBe(expected);
    });

    describe('addShippingMethodToCollectionIfMissing', () => {
      it('should add a ShippingMethod to an empty array', () => {
        const shippingMethod: IShippingMethod = sampleWithRequiredData;
        expectedResult = service.addShippingMethodToCollectionIfMissing([], shippingMethod);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(shippingMethod);
      });

      it('should not add a ShippingMethod to an array that contains it', () => {
        const shippingMethod: IShippingMethod = sampleWithRequiredData;
        const shippingMethodCollection: IShippingMethod[] = [
          {
            ...shippingMethod,
          },
          sampleWithPartialData,
        ];
        expectedResult = service.addShippingMethodToCollectionIfMissing(shippingMethodCollection, shippingMethod);
        expect(expectedResult).toHaveLength(2);
      });

      it("should add a ShippingMethod to an array that doesn't contain it", () => {
        const shippingMethod: IShippingMethod = sampleWithRequiredData;
        const shippingMethodCollection: IShippingMethod[] = [sampleWithPartialData];
        expectedResult = service.addShippingMethodToCollectionIfMissing(shippingMethodCollection, shippingMethod);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(shippingMethod);
      });

      it('should add only unique ShippingMethod to an array', () => {
        const shippingMethodArray: IShippingMethod[] = [sampleWithRequiredData, sampleWithPartialData, sampleWithFullData];
        const shippingMethodCollection: IShippingMethod[] = [sampleWithRequiredData];
        expectedResult = service.addShippingMethodToCollectionIfMissing(shippingMethodCollection, ...shippingMethodArray);
        expect(expectedResult).toHaveLength(3);
      });

      it('should accept varargs', () => {
        const shippingMethod: IShippingMethod = sampleWithRequiredData;
        const shippingMethod2: IShippingMethod = sampleWithPartialData;
        expectedResult = service.addShippingMethodToCollectionIfMissing([], shippingMethod, shippingMethod2);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(shippingMethod);
        expect(expectedResult).toContain(shippingMethod2);
      });

      it('should accept null and undefined values', () => {
        const shippingMethod: IShippingMethod = sampleWithRequiredData;
        expectedResult = service.addShippingMethodToCollectionIfMissing([], null, shippingMethod, undefined);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(shippingMethod);
      });

      it('should return initial array if no ShippingMethod is added', () => {
        const shippingMethodCollection: IShippingMethod[] = [sampleWithRequiredData];
        expectedResult = service.addShippingMethodToCollectionIfMissing(shippingMethodCollection, undefined, null);
        expect(expectedResult).toEqual(shippingMethodCollection);
      });
    });

    describe('compareShippingMethod', () => {
      it('Should return true if both entities are null', () => {
        const entity1 = null;
        const entity2 = null;

        const compareResult = service.compareShippingMethod(entity1, entity2);

        expect(compareResult).toEqual(true);
      });

      it('Should return false if one entity is null', () => {
        const entity1 = { id: 123 };
        const entity2 = null;

        const compareResult1 = service.compareShippingMethod(entity1, entity2);
        const compareResult2 = service.compareShippingMethod(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('Should return false if primaryKey differs', () => {
        const entity1 = { id: 123 };
        const entity2 = { id: 456 };

        const compareResult1 = service.compareShippingMethod(entity1, entity2);
        const compareResult2 = service.compareShippingMethod(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('Should return false if primaryKey matches', () => {
        const entity1 = { id: 123 };
        const entity2 = { id: 123 };

        const compareResult1 = service.compareShippingMethod(entity1, entity2);
        const compareResult2 = service.compareShippingMethod(entity2, entity1);

        expect(compareResult1).toEqual(true);
        expect(compareResult2).toEqual(true);
      });
    });
  });

  afterEach(() => {
    httpMock.verify();
  });
});
