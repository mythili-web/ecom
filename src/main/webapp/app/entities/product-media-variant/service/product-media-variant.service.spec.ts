import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';

import { IProductMediaVariant } from '../product-media-variant.model';
import {
  sampleWithRequiredData,
  sampleWithNewData,
  sampleWithPartialData,
  sampleWithFullData,
} from '../product-media-variant.test-samples';

import { ProductMediaVariantService, RestProductMediaVariant } from './product-media-variant.service';

const requireRestSample: RestProductMediaVariant = {
  ...sampleWithRequiredData,
  createdDate: sampleWithRequiredData.createdDate?.toJSON(),
  modifiedDate: sampleWithRequiredData.modifiedDate?.toJSON(),
};

describe('ProductMediaVariant Service', () => {
  let service: ProductMediaVariantService;
  let httpMock: HttpTestingController;
  let expectedResult: IProductMediaVariant | IProductMediaVariant[] | boolean | null;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
    });
    expectedResult = null;
    service = TestBed.inject(ProductMediaVariantService);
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

    it('should create a ProductMediaVariant', () => {
      // eslint-disable-next-line @typescript-eslint/no-unused-vars
      const productMediaVariant = { ...sampleWithNewData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.create(productMediaVariant).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'POST' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should update a ProductMediaVariant', () => {
      const productMediaVariant = { ...sampleWithRequiredData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.update(productMediaVariant).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PUT' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should partial update a ProductMediaVariant', () => {
      const patchObject = { ...sampleWithPartialData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.partialUpdate(patchObject).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PATCH' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should return a list of ProductMediaVariant', () => {
      const returnedFromService = { ...requireRestSample };

      const expected = { ...sampleWithRequiredData };

      service.query().subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush([returnedFromService]);
      httpMock.verify();
      expect(expectedResult).toMatchObject([expected]);
    });

    it('should delete a ProductMediaVariant', () => {
      const expected = true;

      service.delete(123).subscribe(resp => (expectedResult = resp.ok));

      const req = httpMock.expectOne({ method: 'DELETE' });
      req.flush({ status: 200 });
      expect(expectedResult).toBe(expected);
    });

    describe('addProductMediaVariantToCollectionIfMissing', () => {
      it('should add a ProductMediaVariant to an empty array', () => {
        const productMediaVariant: IProductMediaVariant = sampleWithRequiredData;
        expectedResult = service.addProductMediaVariantToCollectionIfMissing([], productMediaVariant);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(productMediaVariant);
      });

      it('should not add a ProductMediaVariant to an array that contains it', () => {
        const productMediaVariant: IProductMediaVariant = sampleWithRequiredData;
        const productMediaVariantCollection: IProductMediaVariant[] = [
          {
            ...productMediaVariant,
          },
          sampleWithPartialData,
        ];
        expectedResult = service.addProductMediaVariantToCollectionIfMissing(productMediaVariantCollection, productMediaVariant);
        expect(expectedResult).toHaveLength(2);
      });

      it("should add a ProductMediaVariant to an array that doesn't contain it", () => {
        const productMediaVariant: IProductMediaVariant = sampleWithRequiredData;
        const productMediaVariantCollection: IProductMediaVariant[] = [sampleWithPartialData];
        expectedResult = service.addProductMediaVariantToCollectionIfMissing(productMediaVariantCollection, productMediaVariant);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(productMediaVariant);
      });

      it('should add only unique ProductMediaVariant to an array', () => {
        const productMediaVariantArray: IProductMediaVariant[] = [sampleWithRequiredData, sampleWithPartialData, sampleWithFullData];
        const productMediaVariantCollection: IProductMediaVariant[] = [sampleWithRequiredData];
        expectedResult = service.addProductMediaVariantToCollectionIfMissing(productMediaVariantCollection, ...productMediaVariantArray);
        expect(expectedResult).toHaveLength(3);
      });

      it('should accept varargs', () => {
        const productMediaVariant: IProductMediaVariant = sampleWithRequiredData;
        const productMediaVariant2: IProductMediaVariant = sampleWithPartialData;
        expectedResult = service.addProductMediaVariantToCollectionIfMissing([], productMediaVariant, productMediaVariant2);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(productMediaVariant);
        expect(expectedResult).toContain(productMediaVariant2);
      });

      it('should accept null and undefined values', () => {
        const productMediaVariant: IProductMediaVariant = sampleWithRequiredData;
        expectedResult = service.addProductMediaVariantToCollectionIfMissing([], null, productMediaVariant, undefined);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(productMediaVariant);
      });

      it('should return initial array if no ProductMediaVariant is added', () => {
        const productMediaVariantCollection: IProductMediaVariant[] = [sampleWithRequiredData];
        expectedResult = service.addProductMediaVariantToCollectionIfMissing(productMediaVariantCollection, undefined, null);
        expect(expectedResult).toEqual(productMediaVariantCollection);
      });
    });

    describe('compareProductMediaVariant', () => {
      it('Should return true if both entities are null', () => {
        const entity1 = null;
        const entity2 = null;

        const compareResult = service.compareProductMediaVariant(entity1, entity2);

        expect(compareResult).toEqual(true);
      });

      it('Should return false if one entity is null', () => {
        const entity1 = { id: 123 };
        const entity2 = null;

        const compareResult1 = service.compareProductMediaVariant(entity1, entity2);
        const compareResult2 = service.compareProductMediaVariant(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('Should return false if primaryKey differs', () => {
        const entity1 = { id: 123 };
        const entity2 = { id: 456 };

        const compareResult1 = service.compareProductMediaVariant(entity1, entity2);
        const compareResult2 = service.compareProductMediaVariant(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('Should return false if primaryKey matches', () => {
        const entity1 = { id: 123 };
        const entity2 = { id: 123 };

        const compareResult1 = service.compareProductMediaVariant(entity1, entity2);
        const compareResult2 = service.compareProductMediaVariant(entity2, entity1);

        expect(compareResult1).toEqual(true);
        expect(compareResult2).toEqual(true);
      });
    });
  });

  afterEach(() => {
    httpMock.verify();
  });
});
