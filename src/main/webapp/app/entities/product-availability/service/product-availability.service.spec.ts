import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';

import { IProductAvailability } from '../product-availability.model';
import { sampleWithRequiredData, sampleWithNewData, sampleWithPartialData, sampleWithFullData } from '../product-availability.test-samples';

import { ProductAvailabilityService, RestProductAvailability } from './product-availability.service';

const requireRestSample: RestProductAvailability = {
  ...sampleWithRequiredData,
  availableFromDate: sampleWithRequiredData.availableFromDate?.toJSON(),
  availableToDate: sampleWithRequiredData.availableToDate?.toJSON(),
  createdDate: sampleWithRequiredData.createdDate?.toJSON(),
  modifiedDate: sampleWithRequiredData.modifiedDate?.toJSON(),
};

describe('ProductAvailability Service', () => {
  let service: ProductAvailabilityService;
  let httpMock: HttpTestingController;
  let expectedResult: IProductAvailability | IProductAvailability[] | boolean | null;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
    });
    expectedResult = null;
    service = TestBed.inject(ProductAvailabilityService);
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

    it('should create a ProductAvailability', () => {
      // eslint-disable-next-line @typescript-eslint/no-unused-vars
      const productAvailability = { ...sampleWithNewData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.create(productAvailability).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'POST' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should update a ProductAvailability', () => {
      const productAvailability = { ...sampleWithRequiredData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.update(productAvailability).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PUT' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should partial update a ProductAvailability', () => {
      const patchObject = { ...sampleWithPartialData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.partialUpdate(patchObject).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PATCH' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should return a list of ProductAvailability', () => {
      const returnedFromService = { ...requireRestSample };

      const expected = { ...sampleWithRequiredData };

      service.query().subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush([returnedFromService]);
      httpMock.verify();
      expect(expectedResult).toMatchObject([expected]);
    });

    it('should delete a ProductAvailability', () => {
      const expected = true;

      service.delete(123).subscribe(resp => (expectedResult = resp.ok));

      const req = httpMock.expectOne({ method: 'DELETE' });
      req.flush({ status: 200 });
      expect(expectedResult).toBe(expected);
    });

    describe('addProductAvailabilityToCollectionIfMissing', () => {
      it('should add a ProductAvailability to an empty array', () => {
        const productAvailability: IProductAvailability = sampleWithRequiredData;
        expectedResult = service.addProductAvailabilityToCollectionIfMissing([], productAvailability);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(productAvailability);
      });

      it('should not add a ProductAvailability to an array that contains it', () => {
        const productAvailability: IProductAvailability = sampleWithRequiredData;
        const productAvailabilityCollection: IProductAvailability[] = [
          {
            ...productAvailability,
          },
          sampleWithPartialData,
        ];
        expectedResult = service.addProductAvailabilityToCollectionIfMissing(productAvailabilityCollection, productAvailability);
        expect(expectedResult).toHaveLength(2);
      });

      it("should add a ProductAvailability to an array that doesn't contain it", () => {
        const productAvailability: IProductAvailability = sampleWithRequiredData;
        const productAvailabilityCollection: IProductAvailability[] = [sampleWithPartialData];
        expectedResult = service.addProductAvailabilityToCollectionIfMissing(productAvailabilityCollection, productAvailability);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(productAvailability);
      });

      it('should add only unique ProductAvailability to an array', () => {
        const productAvailabilityArray: IProductAvailability[] = [sampleWithRequiredData, sampleWithPartialData, sampleWithFullData];
        const productAvailabilityCollection: IProductAvailability[] = [sampleWithRequiredData];
        expectedResult = service.addProductAvailabilityToCollectionIfMissing(productAvailabilityCollection, ...productAvailabilityArray);
        expect(expectedResult).toHaveLength(3);
      });

      it('should accept varargs', () => {
        const productAvailability: IProductAvailability = sampleWithRequiredData;
        const productAvailability2: IProductAvailability = sampleWithPartialData;
        expectedResult = service.addProductAvailabilityToCollectionIfMissing([], productAvailability, productAvailability2);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(productAvailability);
        expect(expectedResult).toContain(productAvailability2);
      });

      it('should accept null and undefined values', () => {
        const productAvailability: IProductAvailability = sampleWithRequiredData;
        expectedResult = service.addProductAvailabilityToCollectionIfMissing([], null, productAvailability, undefined);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(productAvailability);
      });

      it('should return initial array if no ProductAvailability is added', () => {
        const productAvailabilityCollection: IProductAvailability[] = [sampleWithRequiredData];
        expectedResult = service.addProductAvailabilityToCollectionIfMissing(productAvailabilityCollection, undefined, null);
        expect(expectedResult).toEqual(productAvailabilityCollection);
      });
    });

    describe('compareProductAvailability', () => {
      it('Should return true if both entities are null', () => {
        const entity1 = null;
        const entity2 = null;

        const compareResult = service.compareProductAvailability(entity1, entity2);

        expect(compareResult).toEqual(true);
      });

      it('Should return false if one entity is null', () => {
        const entity1 = { id: 123 };
        const entity2 = null;

        const compareResult1 = service.compareProductAvailability(entity1, entity2);
        const compareResult2 = service.compareProductAvailability(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('Should return false if primaryKey differs', () => {
        const entity1 = { id: 123 };
        const entity2 = { id: 456 };

        const compareResult1 = service.compareProductAvailability(entity1, entity2);
        const compareResult2 = service.compareProductAvailability(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('Should return false if primaryKey matches', () => {
        const entity1 = { id: 123 };
        const entity2 = { id: 123 };

        const compareResult1 = service.compareProductAvailability(entity1, entity2);
        const compareResult2 = service.compareProductAvailability(entity2, entity1);

        expect(compareResult1).toEqual(true);
        expect(compareResult2).toEqual(true);
      });
    });
  });

  afterEach(() => {
    httpMock.verify();
  });
});
