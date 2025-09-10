import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';

import { IPincode } from '../pincode.model';
import { sampleWithRequiredData, sampleWithNewData, sampleWithPartialData, sampleWithFullData } from '../pincode.test-samples';

import { PincodeService, RestPincode } from './pincode.service';

const requireRestSample: RestPincode = {
  ...sampleWithRequiredData,
  createdDate: sampleWithRequiredData.createdDate?.toJSON(),
  modifiedDate: sampleWithRequiredData.modifiedDate?.toJSON(),
};

describe('Pincode Service', () => {
  let service: PincodeService;
  let httpMock: HttpTestingController;
  let expectedResult: IPincode | IPincode[] | boolean | null;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
    });
    expectedResult = null;
    service = TestBed.inject(PincodeService);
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

    it('should create a Pincode', () => {
      // eslint-disable-next-line @typescript-eslint/no-unused-vars
      const pincode = { ...sampleWithNewData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.create(pincode).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'POST' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should update a Pincode', () => {
      const pincode = { ...sampleWithRequiredData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.update(pincode).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PUT' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should partial update a Pincode', () => {
      const patchObject = { ...sampleWithPartialData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.partialUpdate(patchObject).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PATCH' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should return a list of Pincode', () => {
      const returnedFromService = { ...requireRestSample };

      const expected = { ...sampleWithRequiredData };

      service.query().subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush([returnedFromService]);
      httpMock.verify();
      expect(expectedResult).toMatchObject([expected]);
    });

    it('should delete a Pincode', () => {
      const expected = true;

      service.delete(123).subscribe(resp => (expectedResult = resp.ok));

      const req = httpMock.expectOne({ method: 'DELETE' });
      req.flush({ status: 200 });
      expect(expectedResult).toBe(expected);
    });

    describe('addPincodeToCollectionIfMissing', () => {
      it('should add a Pincode to an empty array', () => {
        const pincode: IPincode = sampleWithRequiredData;
        expectedResult = service.addPincodeToCollectionIfMissing([], pincode);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(pincode);
      });

      it('should not add a Pincode to an array that contains it', () => {
        const pincode: IPincode = sampleWithRequiredData;
        const pincodeCollection: IPincode[] = [
          {
            ...pincode,
          },
          sampleWithPartialData,
        ];
        expectedResult = service.addPincodeToCollectionIfMissing(pincodeCollection, pincode);
        expect(expectedResult).toHaveLength(2);
      });

      it("should add a Pincode to an array that doesn't contain it", () => {
        const pincode: IPincode = sampleWithRequiredData;
        const pincodeCollection: IPincode[] = [sampleWithPartialData];
        expectedResult = service.addPincodeToCollectionIfMissing(pincodeCollection, pincode);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(pincode);
      });

      it('should add only unique Pincode to an array', () => {
        const pincodeArray: IPincode[] = [sampleWithRequiredData, sampleWithPartialData, sampleWithFullData];
        const pincodeCollection: IPincode[] = [sampleWithRequiredData];
        expectedResult = service.addPincodeToCollectionIfMissing(pincodeCollection, ...pincodeArray);
        expect(expectedResult).toHaveLength(3);
      });

      it('should accept varargs', () => {
        const pincode: IPincode = sampleWithRequiredData;
        const pincode2: IPincode = sampleWithPartialData;
        expectedResult = service.addPincodeToCollectionIfMissing([], pincode, pincode2);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(pincode);
        expect(expectedResult).toContain(pincode2);
      });

      it('should accept null and undefined values', () => {
        const pincode: IPincode = sampleWithRequiredData;
        expectedResult = service.addPincodeToCollectionIfMissing([], null, pincode, undefined);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(pincode);
      });

      it('should return initial array if no Pincode is added', () => {
        const pincodeCollection: IPincode[] = [sampleWithRequiredData];
        expectedResult = service.addPincodeToCollectionIfMissing(pincodeCollection, undefined, null);
        expect(expectedResult).toEqual(pincodeCollection);
      });
    });

    describe('comparePincode', () => {
      it('Should return true if both entities are null', () => {
        const entity1 = null;
        const entity2 = null;

        const compareResult = service.comparePincode(entity1, entity2);

        expect(compareResult).toEqual(true);
      });

      it('Should return false if one entity is null', () => {
        const entity1 = { id: 123 };
        const entity2 = null;

        const compareResult1 = service.comparePincode(entity1, entity2);
        const compareResult2 = service.comparePincode(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('Should return false if primaryKey differs', () => {
        const entity1 = { id: 123 };
        const entity2 = { id: 456 };

        const compareResult1 = service.comparePincode(entity1, entity2);
        const compareResult2 = service.comparePincode(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('Should return false if primaryKey matches', () => {
        const entity1 = { id: 123 };
        const entity2 = { id: 123 };

        const compareResult1 = service.comparePincode(entity1, entity2);
        const compareResult2 = service.comparePincode(entity2, entity1);

        expect(compareResult1).toEqual(true);
        expect(compareResult2).toEqual(true);
      });
    });
  });

  afterEach(() => {
    httpMock.verify();
  });
});
