import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';

import { IShipmentTracking } from '../shipment-tracking.model';
import { sampleWithRequiredData, sampleWithNewData, sampleWithPartialData, sampleWithFullData } from '../shipment-tracking.test-samples';

import { ShipmentTrackingService, RestShipmentTracking } from './shipment-tracking.service';

const requireRestSample: RestShipmentTracking = {
  ...sampleWithRequiredData,
  timestamp: sampleWithRequiredData.timestamp?.toJSON(),
  nextExpectedUpdate: sampleWithRequiredData.nextExpectedUpdate?.toJSON(),
};

describe('ShipmentTracking Service', () => {
  let service: ShipmentTrackingService;
  let httpMock: HttpTestingController;
  let expectedResult: IShipmentTracking | IShipmentTracking[] | boolean | null;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
    });
    expectedResult = null;
    service = TestBed.inject(ShipmentTrackingService);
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

    it('should create a ShipmentTracking', () => {
      // eslint-disable-next-line @typescript-eslint/no-unused-vars
      const shipmentTracking = { ...sampleWithNewData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.create(shipmentTracking).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'POST' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should update a ShipmentTracking', () => {
      const shipmentTracking = { ...sampleWithRequiredData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.update(shipmentTracking).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PUT' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should partial update a ShipmentTracking', () => {
      const patchObject = { ...sampleWithPartialData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.partialUpdate(patchObject).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PATCH' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should return a list of ShipmentTracking', () => {
      const returnedFromService = { ...requireRestSample };

      const expected = { ...sampleWithRequiredData };

      service.query().subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush([returnedFromService]);
      httpMock.verify();
      expect(expectedResult).toMatchObject([expected]);
    });

    it('should delete a ShipmentTracking', () => {
      const expected = true;

      service.delete(123).subscribe(resp => (expectedResult = resp.ok));

      const req = httpMock.expectOne({ method: 'DELETE' });
      req.flush({ status: 200 });
      expect(expectedResult).toBe(expected);
    });

    describe('addShipmentTrackingToCollectionIfMissing', () => {
      it('should add a ShipmentTracking to an empty array', () => {
        const shipmentTracking: IShipmentTracking = sampleWithRequiredData;
        expectedResult = service.addShipmentTrackingToCollectionIfMissing([], shipmentTracking);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(shipmentTracking);
      });

      it('should not add a ShipmentTracking to an array that contains it', () => {
        const shipmentTracking: IShipmentTracking = sampleWithRequiredData;
        const shipmentTrackingCollection: IShipmentTracking[] = [
          {
            ...shipmentTracking,
          },
          sampleWithPartialData,
        ];
        expectedResult = service.addShipmentTrackingToCollectionIfMissing(shipmentTrackingCollection, shipmentTracking);
        expect(expectedResult).toHaveLength(2);
      });

      it("should add a ShipmentTracking to an array that doesn't contain it", () => {
        const shipmentTracking: IShipmentTracking = sampleWithRequiredData;
        const shipmentTrackingCollection: IShipmentTracking[] = [sampleWithPartialData];
        expectedResult = service.addShipmentTrackingToCollectionIfMissing(shipmentTrackingCollection, shipmentTracking);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(shipmentTracking);
      });

      it('should add only unique ShipmentTracking to an array', () => {
        const shipmentTrackingArray: IShipmentTracking[] = [sampleWithRequiredData, sampleWithPartialData, sampleWithFullData];
        const shipmentTrackingCollection: IShipmentTracking[] = [sampleWithRequiredData];
        expectedResult = service.addShipmentTrackingToCollectionIfMissing(shipmentTrackingCollection, ...shipmentTrackingArray);
        expect(expectedResult).toHaveLength(3);
      });

      it('should accept varargs', () => {
        const shipmentTracking: IShipmentTracking = sampleWithRequiredData;
        const shipmentTracking2: IShipmentTracking = sampleWithPartialData;
        expectedResult = service.addShipmentTrackingToCollectionIfMissing([], shipmentTracking, shipmentTracking2);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(shipmentTracking);
        expect(expectedResult).toContain(shipmentTracking2);
      });

      it('should accept null and undefined values', () => {
        const shipmentTracking: IShipmentTracking = sampleWithRequiredData;
        expectedResult = service.addShipmentTrackingToCollectionIfMissing([], null, shipmentTracking, undefined);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(shipmentTracking);
      });

      it('should return initial array if no ShipmentTracking is added', () => {
        const shipmentTrackingCollection: IShipmentTracking[] = [sampleWithRequiredData];
        expectedResult = service.addShipmentTrackingToCollectionIfMissing(shipmentTrackingCollection, undefined, null);
        expect(expectedResult).toEqual(shipmentTrackingCollection);
      });
    });

    describe('compareShipmentTracking', () => {
      it('Should return true if both entities are null', () => {
        const entity1 = null;
        const entity2 = null;

        const compareResult = service.compareShipmentTracking(entity1, entity2);

        expect(compareResult).toEqual(true);
      });

      it('Should return false if one entity is null', () => {
        const entity1 = { id: 123 };
        const entity2 = null;

        const compareResult1 = service.compareShipmentTracking(entity1, entity2);
        const compareResult2 = service.compareShipmentTracking(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('Should return false if primaryKey differs', () => {
        const entity1 = { id: 123 };
        const entity2 = { id: 456 };

        const compareResult1 = service.compareShipmentTracking(entity1, entity2);
        const compareResult2 = service.compareShipmentTracking(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('Should return false if primaryKey matches', () => {
        const entity1 = { id: 123 };
        const entity2 = { id: 123 };

        const compareResult1 = service.compareShipmentTracking(entity1, entity2);
        const compareResult2 = service.compareShipmentTracking(entity2, entity1);

        expect(compareResult1).toEqual(true);
        expect(compareResult2).toEqual(true);
      });
    });
  });

  afterEach(() => {
    httpMock.verify();
  });
});
