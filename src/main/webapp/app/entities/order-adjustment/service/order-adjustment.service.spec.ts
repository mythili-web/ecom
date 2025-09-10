import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';

import { IOrderAdjustment } from '../order-adjustment.model';
import { sampleWithRequiredData, sampleWithNewData, sampleWithPartialData, sampleWithFullData } from '../order-adjustment.test-samples';

import { OrderAdjustmentService, RestOrderAdjustment } from './order-adjustment.service';

const requireRestSample: RestOrderAdjustment = {
  ...sampleWithRequiredData,
  startDate: sampleWithRequiredData.startDate?.toJSON(),
  endDate: sampleWithRequiredData.endDate?.toJSON(),
  approvedAt: sampleWithRequiredData.approvedAt?.toJSON(),
  createdDate: sampleWithRequiredData.createdDate?.toJSON(),
  modifiedDate: sampleWithRequiredData.modifiedDate?.toJSON(),
};

describe('OrderAdjustment Service', () => {
  let service: OrderAdjustmentService;
  let httpMock: HttpTestingController;
  let expectedResult: IOrderAdjustment | IOrderAdjustment[] | boolean | null;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
    });
    expectedResult = null;
    service = TestBed.inject(OrderAdjustmentService);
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

    it('should create a OrderAdjustment', () => {
      // eslint-disable-next-line @typescript-eslint/no-unused-vars
      const orderAdjustment = { ...sampleWithNewData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.create(orderAdjustment).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'POST' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should update a OrderAdjustment', () => {
      const orderAdjustment = { ...sampleWithRequiredData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.update(orderAdjustment).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PUT' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should partial update a OrderAdjustment', () => {
      const patchObject = { ...sampleWithPartialData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.partialUpdate(patchObject).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PATCH' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should return a list of OrderAdjustment', () => {
      const returnedFromService = { ...requireRestSample };

      const expected = { ...sampleWithRequiredData };

      service.query().subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush([returnedFromService]);
      httpMock.verify();
      expect(expectedResult).toMatchObject([expected]);
    });

    it('should delete a OrderAdjustment', () => {
      const expected = true;

      service.delete(123).subscribe(resp => (expectedResult = resp.ok));

      const req = httpMock.expectOne({ method: 'DELETE' });
      req.flush({ status: 200 });
      expect(expectedResult).toBe(expected);
    });

    describe('addOrderAdjustmentToCollectionIfMissing', () => {
      it('should add a OrderAdjustment to an empty array', () => {
        const orderAdjustment: IOrderAdjustment = sampleWithRequiredData;
        expectedResult = service.addOrderAdjustmentToCollectionIfMissing([], orderAdjustment);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(orderAdjustment);
      });

      it('should not add a OrderAdjustment to an array that contains it', () => {
        const orderAdjustment: IOrderAdjustment = sampleWithRequiredData;
        const orderAdjustmentCollection: IOrderAdjustment[] = [
          {
            ...orderAdjustment,
          },
          sampleWithPartialData,
        ];
        expectedResult = service.addOrderAdjustmentToCollectionIfMissing(orderAdjustmentCollection, orderAdjustment);
        expect(expectedResult).toHaveLength(2);
      });

      it("should add a OrderAdjustment to an array that doesn't contain it", () => {
        const orderAdjustment: IOrderAdjustment = sampleWithRequiredData;
        const orderAdjustmentCollection: IOrderAdjustment[] = [sampleWithPartialData];
        expectedResult = service.addOrderAdjustmentToCollectionIfMissing(orderAdjustmentCollection, orderAdjustment);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(orderAdjustment);
      });

      it('should add only unique OrderAdjustment to an array', () => {
        const orderAdjustmentArray: IOrderAdjustment[] = [sampleWithRequiredData, sampleWithPartialData, sampleWithFullData];
        const orderAdjustmentCollection: IOrderAdjustment[] = [sampleWithRequiredData];
        expectedResult = service.addOrderAdjustmentToCollectionIfMissing(orderAdjustmentCollection, ...orderAdjustmentArray);
        expect(expectedResult).toHaveLength(3);
      });

      it('should accept varargs', () => {
        const orderAdjustment: IOrderAdjustment = sampleWithRequiredData;
        const orderAdjustment2: IOrderAdjustment = sampleWithPartialData;
        expectedResult = service.addOrderAdjustmentToCollectionIfMissing([], orderAdjustment, orderAdjustment2);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(orderAdjustment);
        expect(expectedResult).toContain(orderAdjustment2);
      });

      it('should accept null and undefined values', () => {
        const orderAdjustment: IOrderAdjustment = sampleWithRequiredData;
        expectedResult = service.addOrderAdjustmentToCollectionIfMissing([], null, orderAdjustment, undefined);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(orderAdjustment);
      });

      it('should return initial array if no OrderAdjustment is added', () => {
        const orderAdjustmentCollection: IOrderAdjustment[] = [sampleWithRequiredData];
        expectedResult = service.addOrderAdjustmentToCollectionIfMissing(orderAdjustmentCollection, undefined, null);
        expect(expectedResult).toEqual(orderAdjustmentCollection);
      });
    });

    describe('compareOrderAdjustment', () => {
      it('Should return true if both entities are null', () => {
        const entity1 = null;
        const entity2 = null;

        const compareResult = service.compareOrderAdjustment(entity1, entity2);

        expect(compareResult).toEqual(true);
      });

      it('Should return false if one entity is null', () => {
        const entity1 = { id: 123 };
        const entity2 = null;

        const compareResult1 = service.compareOrderAdjustment(entity1, entity2);
        const compareResult2 = service.compareOrderAdjustment(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('Should return false if primaryKey differs', () => {
        const entity1 = { id: 123 };
        const entity2 = { id: 456 };

        const compareResult1 = service.compareOrderAdjustment(entity1, entity2);
        const compareResult2 = service.compareOrderAdjustment(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('Should return false if primaryKey matches', () => {
        const entity1 = { id: 123 };
        const entity2 = { id: 123 };

        const compareResult1 = service.compareOrderAdjustment(entity1, entity2);
        const compareResult2 = service.compareOrderAdjustment(entity2, entity1);

        expect(compareResult1).toEqual(true);
        expect(compareResult2).toEqual(true);
      });
    });
  });

  afterEach(() => {
    httpMock.verify();
  });
});
