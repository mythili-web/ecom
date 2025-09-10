import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';

import { IReturnOrderItem } from '../return-order-item.model';
import { sampleWithRequiredData, sampleWithNewData, sampleWithPartialData, sampleWithFullData } from '../return-order-item.test-samples';

import { ReturnOrderItemService } from './return-order-item.service';

const requireRestSample: IReturnOrderItem = {
  ...sampleWithRequiredData,
};

describe('ReturnOrderItem Service', () => {
  let service: ReturnOrderItemService;
  let httpMock: HttpTestingController;
  let expectedResult: IReturnOrderItem | IReturnOrderItem[] | boolean | null;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
    });
    expectedResult = null;
    service = TestBed.inject(ReturnOrderItemService);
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

    it('should create a ReturnOrderItem', () => {
      // eslint-disable-next-line @typescript-eslint/no-unused-vars
      const returnOrderItem = { ...sampleWithNewData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.create(returnOrderItem).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'POST' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should update a ReturnOrderItem', () => {
      const returnOrderItem = { ...sampleWithRequiredData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.update(returnOrderItem).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PUT' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should partial update a ReturnOrderItem', () => {
      const patchObject = { ...sampleWithPartialData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.partialUpdate(patchObject).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PATCH' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should return a list of ReturnOrderItem', () => {
      const returnedFromService = { ...requireRestSample };

      const expected = { ...sampleWithRequiredData };

      service.query().subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush([returnedFromService]);
      httpMock.verify();
      expect(expectedResult).toMatchObject([expected]);
    });

    it('should delete a ReturnOrderItem', () => {
      const expected = true;

      service.delete(123).subscribe(resp => (expectedResult = resp.ok));

      const req = httpMock.expectOne({ method: 'DELETE' });
      req.flush({ status: 200 });
      expect(expectedResult).toBe(expected);
    });

    describe('addReturnOrderItemToCollectionIfMissing', () => {
      it('should add a ReturnOrderItem to an empty array', () => {
        const returnOrderItem: IReturnOrderItem = sampleWithRequiredData;
        expectedResult = service.addReturnOrderItemToCollectionIfMissing([], returnOrderItem);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(returnOrderItem);
      });

      it('should not add a ReturnOrderItem to an array that contains it', () => {
        const returnOrderItem: IReturnOrderItem = sampleWithRequiredData;
        const returnOrderItemCollection: IReturnOrderItem[] = [
          {
            ...returnOrderItem,
          },
          sampleWithPartialData,
        ];
        expectedResult = service.addReturnOrderItemToCollectionIfMissing(returnOrderItemCollection, returnOrderItem);
        expect(expectedResult).toHaveLength(2);
      });

      it("should add a ReturnOrderItem to an array that doesn't contain it", () => {
        const returnOrderItem: IReturnOrderItem = sampleWithRequiredData;
        const returnOrderItemCollection: IReturnOrderItem[] = [sampleWithPartialData];
        expectedResult = service.addReturnOrderItemToCollectionIfMissing(returnOrderItemCollection, returnOrderItem);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(returnOrderItem);
      });

      it('should add only unique ReturnOrderItem to an array', () => {
        const returnOrderItemArray: IReturnOrderItem[] = [sampleWithRequiredData, sampleWithPartialData, sampleWithFullData];
        const returnOrderItemCollection: IReturnOrderItem[] = [sampleWithRequiredData];
        expectedResult = service.addReturnOrderItemToCollectionIfMissing(returnOrderItemCollection, ...returnOrderItemArray);
        expect(expectedResult).toHaveLength(3);
      });

      it('should accept varargs', () => {
        const returnOrderItem: IReturnOrderItem = sampleWithRequiredData;
        const returnOrderItem2: IReturnOrderItem = sampleWithPartialData;
        expectedResult = service.addReturnOrderItemToCollectionIfMissing([], returnOrderItem, returnOrderItem2);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(returnOrderItem);
        expect(expectedResult).toContain(returnOrderItem2);
      });

      it('should accept null and undefined values', () => {
        const returnOrderItem: IReturnOrderItem = sampleWithRequiredData;
        expectedResult = service.addReturnOrderItemToCollectionIfMissing([], null, returnOrderItem, undefined);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(returnOrderItem);
      });

      it('should return initial array if no ReturnOrderItem is added', () => {
        const returnOrderItemCollection: IReturnOrderItem[] = [sampleWithRequiredData];
        expectedResult = service.addReturnOrderItemToCollectionIfMissing(returnOrderItemCollection, undefined, null);
        expect(expectedResult).toEqual(returnOrderItemCollection);
      });
    });

    describe('compareReturnOrderItem', () => {
      it('Should return true if both entities are null', () => {
        const entity1 = null;
        const entity2 = null;

        const compareResult = service.compareReturnOrderItem(entity1, entity2);

        expect(compareResult).toEqual(true);
      });

      it('Should return false if one entity is null', () => {
        const entity1 = { id: 123 };
        const entity2 = null;

        const compareResult1 = service.compareReturnOrderItem(entity1, entity2);
        const compareResult2 = service.compareReturnOrderItem(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('Should return false if primaryKey differs', () => {
        const entity1 = { id: 123 };
        const entity2 = { id: 456 };

        const compareResult1 = service.compareReturnOrderItem(entity1, entity2);
        const compareResult2 = service.compareReturnOrderItem(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('Should return false if primaryKey matches', () => {
        const entity1 = { id: 123 };
        const entity2 = { id: 123 };

        const compareResult1 = service.compareReturnOrderItem(entity1, entity2);
        const compareResult2 = service.compareReturnOrderItem(entity2, entity1);

        expect(compareResult1).toEqual(true);
        expect(compareResult2).toEqual(true);
      });
    });
  });

  afterEach(() => {
    httpMock.verify();
  });
});
