import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';

import { IOrderAddress } from '../order-address.model';
import { sampleWithRequiredData, sampleWithNewData, sampleWithPartialData, sampleWithFullData } from '../order-address.test-samples';

import { OrderAddressService } from './order-address.service';

const requireRestSample: IOrderAddress = {
  ...sampleWithRequiredData,
};

describe('OrderAddress Service', () => {
  let service: OrderAddressService;
  let httpMock: HttpTestingController;
  let expectedResult: IOrderAddress | IOrderAddress[] | boolean | null;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
    });
    expectedResult = null;
    service = TestBed.inject(OrderAddressService);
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

    it('should create a OrderAddress', () => {
      // eslint-disable-next-line @typescript-eslint/no-unused-vars
      const orderAddress = { ...sampleWithNewData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.create(orderAddress).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'POST' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should update a OrderAddress', () => {
      const orderAddress = { ...sampleWithRequiredData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.update(orderAddress).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PUT' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should partial update a OrderAddress', () => {
      const patchObject = { ...sampleWithPartialData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.partialUpdate(patchObject).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PATCH' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should return a list of OrderAddress', () => {
      const returnedFromService = { ...requireRestSample };

      const expected = { ...sampleWithRequiredData };

      service.query().subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush([returnedFromService]);
      httpMock.verify();
      expect(expectedResult).toMatchObject([expected]);
    });

    it('should delete a OrderAddress', () => {
      const expected = true;

      service.delete(123).subscribe(resp => (expectedResult = resp.ok));

      const req = httpMock.expectOne({ method: 'DELETE' });
      req.flush({ status: 200 });
      expect(expectedResult).toBe(expected);
    });

    describe('addOrderAddressToCollectionIfMissing', () => {
      it('should add a OrderAddress to an empty array', () => {
        const orderAddress: IOrderAddress = sampleWithRequiredData;
        expectedResult = service.addOrderAddressToCollectionIfMissing([], orderAddress);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(orderAddress);
      });

      it('should not add a OrderAddress to an array that contains it', () => {
        const orderAddress: IOrderAddress = sampleWithRequiredData;
        const orderAddressCollection: IOrderAddress[] = [
          {
            ...orderAddress,
          },
          sampleWithPartialData,
        ];
        expectedResult = service.addOrderAddressToCollectionIfMissing(orderAddressCollection, orderAddress);
        expect(expectedResult).toHaveLength(2);
      });

      it("should add a OrderAddress to an array that doesn't contain it", () => {
        const orderAddress: IOrderAddress = sampleWithRequiredData;
        const orderAddressCollection: IOrderAddress[] = [sampleWithPartialData];
        expectedResult = service.addOrderAddressToCollectionIfMissing(orderAddressCollection, orderAddress);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(orderAddress);
      });

      it('should add only unique OrderAddress to an array', () => {
        const orderAddressArray: IOrderAddress[] = [sampleWithRequiredData, sampleWithPartialData, sampleWithFullData];
        const orderAddressCollection: IOrderAddress[] = [sampleWithRequiredData];
        expectedResult = service.addOrderAddressToCollectionIfMissing(orderAddressCollection, ...orderAddressArray);
        expect(expectedResult).toHaveLength(3);
      });

      it('should accept varargs', () => {
        const orderAddress: IOrderAddress = sampleWithRequiredData;
        const orderAddress2: IOrderAddress = sampleWithPartialData;
        expectedResult = service.addOrderAddressToCollectionIfMissing([], orderAddress, orderAddress2);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(orderAddress);
        expect(expectedResult).toContain(orderAddress2);
      });

      it('should accept null and undefined values', () => {
        const orderAddress: IOrderAddress = sampleWithRequiredData;
        expectedResult = service.addOrderAddressToCollectionIfMissing([], null, orderAddress, undefined);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(orderAddress);
      });

      it('should return initial array if no OrderAddress is added', () => {
        const orderAddressCollection: IOrderAddress[] = [sampleWithRequiredData];
        expectedResult = service.addOrderAddressToCollectionIfMissing(orderAddressCollection, undefined, null);
        expect(expectedResult).toEqual(orderAddressCollection);
      });
    });

    describe('compareOrderAddress', () => {
      it('Should return true if both entities are null', () => {
        const entity1 = null;
        const entity2 = null;

        const compareResult = service.compareOrderAddress(entity1, entity2);

        expect(compareResult).toEqual(true);
      });

      it('Should return false if one entity is null', () => {
        const entity1 = { id: 123 };
        const entity2 = null;

        const compareResult1 = service.compareOrderAddress(entity1, entity2);
        const compareResult2 = service.compareOrderAddress(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('Should return false if primaryKey differs', () => {
        const entity1 = { id: 123 };
        const entity2 = { id: 456 };

        const compareResult1 = service.compareOrderAddress(entity1, entity2);
        const compareResult2 = service.compareOrderAddress(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('Should return false if primaryKey matches', () => {
        const entity1 = { id: 123 };
        const entity2 = { id: 123 };

        const compareResult1 = service.compareOrderAddress(entity1, entity2);
        const compareResult2 = service.compareOrderAddress(entity2, entity1);

        expect(compareResult1).toEqual(true);
        expect(compareResult2).toEqual(true);
      });
    });
  });

  afterEach(() => {
    httpMock.verify();
  });
});
