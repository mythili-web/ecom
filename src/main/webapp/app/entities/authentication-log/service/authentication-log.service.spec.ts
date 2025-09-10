import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';

import { IAuthenticationLog } from '../authentication-log.model';
import { sampleWithRequiredData, sampleWithNewData, sampleWithPartialData, sampleWithFullData } from '../authentication-log.test-samples';

import { AuthenticationLogService, RestAuthenticationLog } from './authentication-log.service';

const requireRestSample: RestAuthenticationLog = {
  ...sampleWithRequiredData,
  attemptedAt: sampleWithRequiredData.attemptedAt?.toJSON(),
  completedAt: sampleWithRequiredData.completedAt?.toJSON(),
  createdDate: sampleWithRequiredData.createdDate?.toJSON(),
  modifiedDate: sampleWithRequiredData.modifiedDate?.toJSON(),
};

describe('AuthenticationLog Service', () => {
  let service: AuthenticationLogService;
  let httpMock: HttpTestingController;
  let expectedResult: IAuthenticationLog | IAuthenticationLog[] | boolean | null;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
    });
    expectedResult = null;
    service = TestBed.inject(AuthenticationLogService);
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

    it('should create a AuthenticationLog', () => {
      // eslint-disable-next-line @typescript-eslint/no-unused-vars
      const authenticationLog = { ...sampleWithNewData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.create(authenticationLog).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'POST' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should update a AuthenticationLog', () => {
      const authenticationLog = { ...sampleWithRequiredData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.update(authenticationLog).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PUT' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should partial update a AuthenticationLog', () => {
      const patchObject = { ...sampleWithPartialData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.partialUpdate(patchObject).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PATCH' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should return a list of AuthenticationLog', () => {
      const returnedFromService = { ...requireRestSample };

      const expected = { ...sampleWithRequiredData };

      service.query().subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush([returnedFromService]);
      httpMock.verify();
      expect(expectedResult).toMatchObject([expected]);
    });

    it('should delete a AuthenticationLog', () => {
      const expected = true;

      service.delete(123).subscribe(resp => (expectedResult = resp.ok));

      const req = httpMock.expectOne({ method: 'DELETE' });
      req.flush({ status: 200 });
      expect(expectedResult).toBe(expected);
    });

    describe('addAuthenticationLogToCollectionIfMissing', () => {
      it('should add a AuthenticationLog to an empty array', () => {
        const authenticationLog: IAuthenticationLog = sampleWithRequiredData;
        expectedResult = service.addAuthenticationLogToCollectionIfMissing([], authenticationLog);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(authenticationLog);
      });

      it('should not add a AuthenticationLog to an array that contains it', () => {
        const authenticationLog: IAuthenticationLog = sampleWithRequiredData;
        const authenticationLogCollection: IAuthenticationLog[] = [
          {
            ...authenticationLog,
          },
          sampleWithPartialData,
        ];
        expectedResult = service.addAuthenticationLogToCollectionIfMissing(authenticationLogCollection, authenticationLog);
        expect(expectedResult).toHaveLength(2);
      });

      it("should add a AuthenticationLog to an array that doesn't contain it", () => {
        const authenticationLog: IAuthenticationLog = sampleWithRequiredData;
        const authenticationLogCollection: IAuthenticationLog[] = [sampleWithPartialData];
        expectedResult = service.addAuthenticationLogToCollectionIfMissing(authenticationLogCollection, authenticationLog);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(authenticationLog);
      });

      it('should add only unique AuthenticationLog to an array', () => {
        const authenticationLogArray: IAuthenticationLog[] = [sampleWithRequiredData, sampleWithPartialData, sampleWithFullData];
        const authenticationLogCollection: IAuthenticationLog[] = [sampleWithRequiredData];
        expectedResult = service.addAuthenticationLogToCollectionIfMissing(authenticationLogCollection, ...authenticationLogArray);
        expect(expectedResult).toHaveLength(3);
      });

      it('should accept varargs', () => {
        const authenticationLog: IAuthenticationLog = sampleWithRequiredData;
        const authenticationLog2: IAuthenticationLog = sampleWithPartialData;
        expectedResult = service.addAuthenticationLogToCollectionIfMissing([], authenticationLog, authenticationLog2);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(authenticationLog);
        expect(expectedResult).toContain(authenticationLog2);
      });

      it('should accept null and undefined values', () => {
        const authenticationLog: IAuthenticationLog = sampleWithRequiredData;
        expectedResult = service.addAuthenticationLogToCollectionIfMissing([], null, authenticationLog, undefined);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(authenticationLog);
      });

      it('should return initial array if no AuthenticationLog is added', () => {
        const authenticationLogCollection: IAuthenticationLog[] = [sampleWithRequiredData];
        expectedResult = service.addAuthenticationLogToCollectionIfMissing(authenticationLogCollection, undefined, null);
        expect(expectedResult).toEqual(authenticationLogCollection);
      });
    });

    describe('compareAuthenticationLog', () => {
      it('Should return true if both entities are null', () => {
        const entity1 = null;
        const entity2 = null;

        const compareResult = service.compareAuthenticationLog(entity1, entity2);

        expect(compareResult).toEqual(true);
      });

      it('Should return false if one entity is null', () => {
        const entity1 = { id: 123 };
        const entity2 = null;

        const compareResult1 = service.compareAuthenticationLog(entity1, entity2);
        const compareResult2 = service.compareAuthenticationLog(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('Should return false if primaryKey differs', () => {
        const entity1 = { id: 123 };
        const entity2 = { id: 456 };

        const compareResult1 = service.compareAuthenticationLog(entity1, entity2);
        const compareResult2 = service.compareAuthenticationLog(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('Should return false if primaryKey matches', () => {
        const entity1 = { id: 123 };
        const entity2 = { id: 123 };

        const compareResult1 = service.compareAuthenticationLog(entity1, entity2);
        const compareResult2 = service.compareAuthenticationLog(entity2, entity1);

        expect(compareResult1).toEqual(true);
        expect(compareResult2).toEqual(true);
      });
    });
  });

  afterEach(() => {
    httpMock.verify();
  });
});
