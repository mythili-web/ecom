import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';

import { IProductMedia } from '../product-media.model';
import { sampleWithRequiredData, sampleWithNewData, sampleWithPartialData, sampleWithFullData } from '../product-media.test-samples';

import { ProductMediaService, RestProductMedia } from './product-media.service';

const requireRestSample: RestProductMedia = {
  ...sampleWithRequiredData,
  createdDate: sampleWithRequiredData.createdDate?.toJSON(),
  modifiedDate: sampleWithRequiredData.modifiedDate?.toJSON(),
};

describe('ProductMedia Service', () => {
  let service: ProductMediaService;
  let httpMock: HttpTestingController;
  let expectedResult: IProductMedia | IProductMedia[] | boolean | null;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
    });
    expectedResult = null;
    service = TestBed.inject(ProductMediaService);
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

    it('should create a ProductMedia', () => {
      // eslint-disable-next-line @typescript-eslint/no-unused-vars
      const productMedia = { ...sampleWithNewData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.create(productMedia).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'POST' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should update a ProductMedia', () => {
      const productMedia = { ...sampleWithRequiredData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.update(productMedia).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PUT' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should partial update a ProductMedia', () => {
      const patchObject = { ...sampleWithPartialData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.partialUpdate(patchObject).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PATCH' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should return a list of ProductMedia', () => {
      const returnedFromService = { ...requireRestSample };

      const expected = { ...sampleWithRequiredData };

      service.query().subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush([returnedFromService]);
      httpMock.verify();
      expect(expectedResult).toMatchObject([expected]);
    });

    it('should delete a ProductMedia', () => {
      const expected = true;

      service.delete(123).subscribe(resp => (expectedResult = resp.ok));

      const req = httpMock.expectOne({ method: 'DELETE' });
      req.flush({ status: 200 });
      expect(expectedResult).toBe(expected);
    });

    describe('addProductMediaToCollectionIfMissing', () => {
      it('should add a ProductMedia to an empty array', () => {
        const productMedia: IProductMedia = sampleWithRequiredData;
        expectedResult = service.addProductMediaToCollectionIfMissing([], productMedia);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(productMedia);
      });

      it('should not add a ProductMedia to an array that contains it', () => {
        const productMedia: IProductMedia = sampleWithRequiredData;
        const productMediaCollection: IProductMedia[] = [
          {
            ...productMedia,
          },
          sampleWithPartialData,
        ];
        expectedResult = service.addProductMediaToCollectionIfMissing(productMediaCollection, productMedia);
        expect(expectedResult).toHaveLength(2);
      });

      it("should add a ProductMedia to an array that doesn't contain it", () => {
        const productMedia: IProductMedia = sampleWithRequiredData;
        const productMediaCollection: IProductMedia[] = [sampleWithPartialData];
        expectedResult = service.addProductMediaToCollectionIfMissing(productMediaCollection, productMedia);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(productMedia);
      });

      it('should add only unique ProductMedia to an array', () => {
        const productMediaArray: IProductMedia[] = [sampleWithRequiredData, sampleWithPartialData, sampleWithFullData];
        const productMediaCollection: IProductMedia[] = [sampleWithRequiredData];
        expectedResult = service.addProductMediaToCollectionIfMissing(productMediaCollection, ...productMediaArray);
        expect(expectedResult).toHaveLength(3);
      });

      it('should accept varargs', () => {
        const productMedia: IProductMedia = sampleWithRequiredData;
        const productMedia2: IProductMedia = sampleWithPartialData;
        expectedResult = service.addProductMediaToCollectionIfMissing([], productMedia, productMedia2);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(productMedia);
        expect(expectedResult).toContain(productMedia2);
      });

      it('should accept null and undefined values', () => {
        const productMedia: IProductMedia = sampleWithRequiredData;
        expectedResult = service.addProductMediaToCollectionIfMissing([], null, productMedia, undefined);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(productMedia);
      });

      it('should return initial array if no ProductMedia is added', () => {
        const productMediaCollection: IProductMedia[] = [sampleWithRequiredData];
        expectedResult = service.addProductMediaToCollectionIfMissing(productMediaCollection, undefined, null);
        expect(expectedResult).toEqual(productMediaCollection);
      });
    });

    describe('compareProductMedia', () => {
      it('Should return true if both entities are null', () => {
        const entity1 = null;
        const entity2 = null;

        const compareResult = service.compareProductMedia(entity1, entity2);

        expect(compareResult).toEqual(true);
      });

      it('Should return false if one entity is null', () => {
        const entity1 = { id: 123 };
        const entity2 = null;

        const compareResult1 = service.compareProductMedia(entity1, entity2);
        const compareResult2 = service.compareProductMedia(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('Should return false if primaryKey differs', () => {
        const entity1 = { id: 123 };
        const entity2 = { id: 456 };

        const compareResult1 = service.compareProductMedia(entity1, entity2);
        const compareResult2 = service.compareProductMedia(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('Should return false if primaryKey matches', () => {
        const entity1 = { id: 123 };
        const entity2 = { id: 123 };

        const compareResult1 = service.compareProductMedia(entity1, entity2);
        const compareResult2 = service.compareProductMedia(entity2, entity1);

        expect(compareResult1).toEqual(true);
        expect(compareResult2).toEqual(true);
      });
    });
  });

  afterEach(() => {
    httpMock.verify();
  });
});
