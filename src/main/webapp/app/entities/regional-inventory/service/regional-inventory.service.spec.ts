import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';

import { DATE_FORMAT } from 'app/config/input.constants';
import { IRegionalInventory } from '../regional-inventory.model';
import { sampleWithRequiredData, sampleWithNewData, sampleWithPartialData, sampleWithFullData } from '../regional-inventory.test-samples';

import { RegionalInventoryService, RestRegionalInventory } from './regional-inventory.service';

const requireRestSample: RestRegionalInventory = {
  ...sampleWithRequiredData,
  lastRestockedAt: sampleWithRequiredData.lastRestockedAt?.toJSON(),
  lastSoldAt: sampleWithRequiredData.lastSoldAt?.toJSON(),
  expiryDate: sampleWithRequiredData.expiryDate?.format(DATE_FORMAT),
};

describe('RegionalInventory Service', () => {
  let service: RegionalInventoryService;
  let httpMock: HttpTestingController;
  let expectedResult: IRegionalInventory | IRegionalInventory[] | boolean | null;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
    });
    expectedResult = null;
    service = TestBed.inject(RegionalInventoryService);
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

    it('should create a RegionalInventory', () => {
      // eslint-disable-next-line @typescript-eslint/no-unused-vars
      const regionalInventory = { ...sampleWithNewData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.create(regionalInventory).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'POST' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should update a RegionalInventory', () => {
      const regionalInventory = { ...sampleWithRequiredData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.update(regionalInventory).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PUT' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should partial update a RegionalInventory', () => {
      const patchObject = { ...sampleWithPartialData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.partialUpdate(patchObject).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PATCH' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should return a list of RegionalInventory', () => {
      const returnedFromService = { ...requireRestSample };

      const expected = { ...sampleWithRequiredData };

      service.query().subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush([returnedFromService]);
      httpMock.verify();
      expect(expectedResult).toMatchObject([expected]);
    });

    it('should delete a RegionalInventory', () => {
      const expected = true;

      service.delete(123).subscribe(resp => (expectedResult = resp.ok));

      const req = httpMock.expectOne({ method: 'DELETE' });
      req.flush({ status: 200 });
      expect(expectedResult).toBe(expected);
    });

    describe('addRegionalInventoryToCollectionIfMissing', () => {
      it('should add a RegionalInventory to an empty array', () => {
        const regionalInventory: IRegionalInventory = sampleWithRequiredData;
        expectedResult = service.addRegionalInventoryToCollectionIfMissing([], regionalInventory);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(regionalInventory);
      });

      it('should not add a RegionalInventory to an array that contains it', () => {
        const regionalInventory: IRegionalInventory = sampleWithRequiredData;
        const regionalInventoryCollection: IRegionalInventory[] = [
          {
            ...regionalInventory,
          },
          sampleWithPartialData,
        ];
        expectedResult = service.addRegionalInventoryToCollectionIfMissing(regionalInventoryCollection, regionalInventory);
        expect(expectedResult).toHaveLength(2);
      });

      it("should add a RegionalInventory to an array that doesn't contain it", () => {
        const regionalInventory: IRegionalInventory = sampleWithRequiredData;
        const regionalInventoryCollection: IRegionalInventory[] = [sampleWithPartialData];
        expectedResult = service.addRegionalInventoryToCollectionIfMissing(regionalInventoryCollection, regionalInventory);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(regionalInventory);
      });

      it('should add only unique RegionalInventory to an array', () => {
        const regionalInventoryArray: IRegionalInventory[] = [sampleWithRequiredData, sampleWithPartialData, sampleWithFullData];
        const regionalInventoryCollection: IRegionalInventory[] = [sampleWithRequiredData];
        expectedResult = service.addRegionalInventoryToCollectionIfMissing(regionalInventoryCollection, ...regionalInventoryArray);
        expect(expectedResult).toHaveLength(3);
      });

      it('should accept varargs', () => {
        const regionalInventory: IRegionalInventory = sampleWithRequiredData;
        const regionalInventory2: IRegionalInventory = sampleWithPartialData;
        expectedResult = service.addRegionalInventoryToCollectionIfMissing([], regionalInventory, regionalInventory2);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(regionalInventory);
        expect(expectedResult).toContain(regionalInventory2);
      });

      it('should accept null and undefined values', () => {
        const regionalInventory: IRegionalInventory = sampleWithRequiredData;
        expectedResult = service.addRegionalInventoryToCollectionIfMissing([], null, regionalInventory, undefined);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(regionalInventory);
      });

      it('should return initial array if no RegionalInventory is added', () => {
        const regionalInventoryCollection: IRegionalInventory[] = [sampleWithRequiredData];
        expectedResult = service.addRegionalInventoryToCollectionIfMissing(regionalInventoryCollection, undefined, null);
        expect(expectedResult).toEqual(regionalInventoryCollection);
      });
    });

    describe('compareRegionalInventory', () => {
      it('Should return true if both entities are null', () => {
        const entity1 = null;
        const entity2 = null;

        const compareResult = service.compareRegionalInventory(entity1, entity2);

        expect(compareResult).toEqual(true);
      });

      it('Should return false if one entity is null', () => {
        const entity1 = { id: 123 };
        const entity2 = null;

        const compareResult1 = service.compareRegionalInventory(entity1, entity2);
        const compareResult2 = service.compareRegionalInventory(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('Should return false if primaryKey differs', () => {
        const entity1 = { id: 123 };
        const entity2 = { id: 456 };

        const compareResult1 = service.compareRegionalInventory(entity1, entity2);
        const compareResult2 = service.compareRegionalInventory(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('Should return false if primaryKey matches', () => {
        const entity1 = { id: 123 };
        const entity2 = { id: 123 };

        const compareResult1 = service.compareRegionalInventory(entity1, entity2);
        const compareResult2 = service.compareRegionalInventory(entity2, entity1);

        expect(compareResult1).toEqual(true);
        expect(compareResult2).toEqual(true);
      });
    });
  });

  afterEach(() => {
    httpMock.verify();
  });
});
