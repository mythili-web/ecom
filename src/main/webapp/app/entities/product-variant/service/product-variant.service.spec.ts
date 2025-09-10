import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';

import { IProductVariant } from '../product-variant.model';
import { sampleWithRequiredData, sampleWithNewData, sampleWithPartialData, sampleWithFullData } from '../product-variant.test-samples';

import { ProductVariantService, RestProductVariant } from './product-variant.service';

const requireRestSample: RestProductVariant = {
  ...sampleWithRequiredData,
  createdDate: sampleWithRequiredData.createdDate?.toJSON(),
  modifiedDate: sampleWithRequiredData.modifiedDate?.toJSON(),
};

describe('ProductVariant Service', () => {
  let service: ProductVariantService;
  let httpMock: HttpTestingController;
  let expectedResult: IProductVariant | IProductVariant[] | boolean | null;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
    });
    expectedResult = null;
    service = TestBed.inject(ProductVariantService);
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

    it('should create a ProductVariant', () => {
      // eslint-disable-next-line @typescript-eslint/no-unused-vars
      const productVariant = { ...sampleWithNewData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.create(productVariant).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'POST' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should update a ProductVariant', () => {
      const productVariant = { ...sampleWithRequiredData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.update(productVariant).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PUT' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should partial update a ProductVariant', () => {
      const patchObject = { ...sampleWithPartialData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.partialUpdate(patchObject).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PATCH' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should return a list of ProductVariant', () => {
      const returnedFromService = { ...requireRestSample };

      const expected = { ...sampleWithRequiredData };

      service.query().subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush([returnedFromService]);
      httpMock.verify();
      expect(expectedResult).toMatchObject([expected]);
    });

    it('should delete a ProductVariant', () => {
      const expected = true;

      service.delete(123).subscribe(resp => (expectedResult = resp.ok));

      const req = httpMock.expectOne({ method: 'DELETE' });
      req.flush({ status: 200 });
      expect(expectedResult).toBe(expected);
    });

    describe('addProductVariantToCollectionIfMissing', () => {
      it('should add a ProductVariant to an empty array', () => {
        const productVariant: IProductVariant = sampleWithRequiredData;
        expectedResult = service.addProductVariantToCollectionIfMissing([], productVariant);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(productVariant);
      });

      it('should not add a ProductVariant to an array that contains it', () => {
        const productVariant: IProductVariant = sampleWithRequiredData;
        const productVariantCollection: IProductVariant[] = [
          {
            ...productVariant,
          },
          sampleWithPartialData,
        ];
        expectedResult = service.addProductVariantToCollectionIfMissing(productVariantCollection, productVariant);
        expect(expectedResult).toHaveLength(2);
      });

      it("should add a ProductVariant to an array that doesn't contain it", () => {
        const productVariant: IProductVariant = sampleWithRequiredData;
        const productVariantCollection: IProductVariant[] = [sampleWithPartialData];
        expectedResult = service.addProductVariantToCollectionIfMissing(productVariantCollection, productVariant);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(productVariant);
      });

      it('should add only unique ProductVariant to an array', () => {
        const productVariantArray: IProductVariant[] = [sampleWithRequiredData, sampleWithPartialData, sampleWithFullData];
        const productVariantCollection: IProductVariant[] = [sampleWithRequiredData];
        expectedResult = service.addProductVariantToCollectionIfMissing(productVariantCollection, ...productVariantArray);
        expect(expectedResult).toHaveLength(3);
      });

      it('should accept varargs', () => {
        const productVariant: IProductVariant = sampleWithRequiredData;
        const productVariant2: IProductVariant = sampleWithPartialData;
        expectedResult = service.addProductVariantToCollectionIfMissing([], productVariant, productVariant2);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(productVariant);
        expect(expectedResult).toContain(productVariant2);
      });

      it('should accept null and undefined values', () => {
        const productVariant: IProductVariant = sampleWithRequiredData;
        expectedResult = service.addProductVariantToCollectionIfMissing([], null, productVariant, undefined);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(productVariant);
      });

      it('should return initial array if no ProductVariant is added', () => {
        const productVariantCollection: IProductVariant[] = [sampleWithRequiredData];
        expectedResult = service.addProductVariantToCollectionIfMissing(productVariantCollection, undefined, null);
        expect(expectedResult).toEqual(productVariantCollection);
      });
    });

    describe('compareProductVariant', () => {
      it('Should return true if both entities are null', () => {
        const entity1 = null;
        const entity2 = null;

        const compareResult = service.compareProductVariant(entity1, entity2);

        expect(compareResult).toEqual(true);
      });

      it('Should return false if one entity is null', () => {
        const entity1 = { id: 123 };
        const entity2 = null;

        const compareResult1 = service.compareProductVariant(entity1, entity2);
        const compareResult2 = service.compareProductVariant(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('Should return false if primaryKey differs', () => {
        const entity1 = { id: 123 };
        const entity2 = { id: 456 };

        const compareResult1 = service.compareProductVariant(entity1, entity2);
        const compareResult2 = service.compareProductVariant(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('Should return false if primaryKey matches', () => {
        const entity1 = { id: 123 };
        const entity2 = { id: 123 };

        const compareResult1 = service.compareProductVariant(entity1, entity2);
        const compareResult2 = service.compareProductVariant(entity2, entity1);

        expect(compareResult1).toEqual(true);
        expect(compareResult2).toEqual(true);
      });
    });
  });

  afterEach(() => {
    httpMock.verify();
  });
});
