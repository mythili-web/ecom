import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';

import { IUserAddress } from '../user-address.model';
import { sampleWithRequiredData, sampleWithNewData, sampleWithPartialData, sampleWithFullData } from '../user-address.test-samples';

import { UserAddressService, RestUserAddress } from './user-address.service';

const requireRestSample: RestUserAddress = {
  ...sampleWithRequiredData,
  createdDate: sampleWithRequiredData.createdDate?.toJSON(),
  modifiedDate: sampleWithRequiredData.modifiedDate?.toJSON(),
};

describe('UserAddress Service', () => {
  let service: UserAddressService;
  let httpMock: HttpTestingController;
  let expectedResult: IUserAddress | IUserAddress[] | boolean | null;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
    });
    expectedResult = null;
    service = TestBed.inject(UserAddressService);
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

    it('should create a UserAddress', () => {
      // eslint-disable-next-line @typescript-eslint/no-unused-vars
      const userAddress = { ...sampleWithNewData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.create(userAddress).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'POST' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should update a UserAddress', () => {
      const userAddress = { ...sampleWithRequiredData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.update(userAddress).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PUT' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should partial update a UserAddress', () => {
      const patchObject = { ...sampleWithPartialData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.partialUpdate(patchObject).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PATCH' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should return a list of UserAddress', () => {
      const returnedFromService = { ...requireRestSample };

      const expected = { ...sampleWithRequiredData };

      service.query().subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush([returnedFromService]);
      httpMock.verify();
      expect(expectedResult).toMatchObject([expected]);
    });

    it('should delete a UserAddress', () => {
      const expected = true;

      service.delete(123).subscribe(resp => (expectedResult = resp.ok));

      const req = httpMock.expectOne({ method: 'DELETE' });
      req.flush({ status: 200 });
      expect(expectedResult).toBe(expected);
    });

    describe('addUserAddressToCollectionIfMissing', () => {
      it('should add a UserAddress to an empty array', () => {
        const userAddress: IUserAddress = sampleWithRequiredData;
        expectedResult = service.addUserAddressToCollectionIfMissing([], userAddress);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(userAddress);
      });

      it('should not add a UserAddress to an array that contains it', () => {
        const userAddress: IUserAddress = sampleWithRequiredData;
        const userAddressCollection: IUserAddress[] = [
          {
            ...userAddress,
          },
          sampleWithPartialData,
        ];
        expectedResult = service.addUserAddressToCollectionIfMissing(userAddressCollection, userAddress);
        expect(expectedResult).toHaveLength(2);
      });

      it("should add a UserAddress to an array that doesn't contain it", () => {
        const userAddress: IUserAddress = sampleWithRequiredData;
        const userAddressCollection: IUserAddress[] = [sampleWithPartialData];
        expectedResult = service.addUserAddressToCollectionIfMissing(userAddressCollection, userAddress);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(userAddress);
      });

      it('should add only unique UserAddress to an array', () => {
        const userAddressArray: IUserAddress[] = [sampleWithRequiredData, sampleWithPartialData, sampleWithFullData];
        const userAddressCollection: IUserAddress[] = [sampleWithRequiredData];
        expectedResult = service.addUserAddressToCollectionIfMissing(userAddressCollection, ...userAddressArray);
        expect(expectedResult).toHaveLength(3);
      });

      it('should accept varargs', () => {
        const userAddress: IUserAddress = sampleWithRequiredData;
        const userAddress2: IUserAddress = sampleWithPartialData;
        expectedResult = service.addUserAddressToCollectionIfMissing([], userAddress, userAddress2);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(userAddress);
        expect(expectedResult).toContain(userAddress2);
      });

      it('should accept null and undefined values', () => {
        const userAddress: IUserAddress = sampleWithRequiredData;
        expectedResult = service.addUserAddressToCollectionIfMissing([], null, userAddress, undefined);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(userAddress);
      });

      it('should return initial array if no UserAddress is added', () => {
        const userAddressCollection: IUserAddress[] = [sampleWithRequiredData];
        expectedResult = service.addUserAddressToCollectionIfMissing(userAddressCollection, undefined, null);
        expect(expectedResult).toEqual(userAddressCollection);
      });
    });

    describe('compareUserAddress', () => {
      it('Should return true if both entities are null', () => {
        const entity1 = null;
        const entity2 = null;

        const compareResult = service.compareUserAddress(entity1, entity2);

        expect(compareResult).toEqual(true);
      });

      it('Should return false if one entity is null', () => {
        const entity1 = { id: 123 };
        const entity2 = null;

        const compareResult1 = service.compareUserAddress(entity1, entity2);
        const compareResult2 = service.compareUserAddress(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('Should return false if primaryKey differs', () => {
        const entity1 = { id: 123 };
        const entity2 = { id: 456 };

        const compareResult1 = service.compareUserAddress(entity1, entity2);
        const compareResult2 = service.compareUserAddress(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('Should return false if primaryKey matches', () => {
        const entity1 = { id: 123 };
        const entity2 = { id: 123 };

        const compareResult1 = service.compareUserAddress(entity1, entity2);
        const compareResult2 = service.compareUserAddress(entity2, entity1);

        expect(compareResult1).toEqual(true);
        expect(compareResult2).toEqual(true);
      });
    });
  });

  afterEach(() => {
    httpMock.verify();
  });
});
