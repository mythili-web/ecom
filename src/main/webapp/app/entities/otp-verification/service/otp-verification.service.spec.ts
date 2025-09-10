import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';

import { IOtpVerification } from '../otp-verification.model';
import { sampleWithRequiredData, sampleWithNewData, sampleWithPartialData, sampleWithFullData } from '../otp-verification.test-samples';

import { OtpVerificationService, RestOtpVerification } from './otp-verification.service';

const requireRestSample: RestOtpVerification = {
  ...sampleWithRequiredData,
  generatedAt: sampleWithRequiredData.generatedAt?.toJSON(),
  expiresAt: sampleWithRequiredData.expiresAt?.toJSON(),
  verifiedAt: sampleWithRequiredData.verifiedAt?.toJSON(),
  createdDate: sampleWithRequiredData.createdDate?.toJSON(),
  modifiedDate: sampleWithRequiredData.modifiedDate?.toJSON(),
};

describe('OtpVerification Service', () => {
  let service: OtpVerificationService;
  let httpMock: HttpTestingController;
  let expectedResult: IOtpVerification | IOtpVerification[] | boolean | null;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
    });
    expectedResult = null;
    service = TestBed.inject(OtpVerificationService);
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

    it('should create a OtpVerification', () => {
      // eslint-disable-next-line @typescript-eslint/no-unused-vars
      const otpVerification = { ...sampleWithNewData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.create(otpVerification).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'POST' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should update a OtpVerification', () => {
      const otpVerification = { ...sampleWithRequiredData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.update(otpVerification).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PUT' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should partial update a OtpVerification', () => {
      const patchObject = { ...sampleWithPartialData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.partialUpdate(patchObject).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PATCH' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should return a list of OtpVerification', () => {
      const returnedFromService = { ...requireRestSample };

      const expected = { ...sampleWithRequiredData };

      service.query().subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush([returnedFromService]);
      httpMock.verify();
      expect(expectedResult).toMatchObject([expected]);
    });

    it('should delete a OtpVerification', () => {
      const expected = true;

      service.delete(123).subscribe(resp => (expectedResult = resp.ok));

      const req = httpMock.expectOne({ method: 'DELETE' });
      req.flush({ status: 200 });
      expect(expectedResult).toBe(expected);
    });

    describe('addOtpVerificationToCollectionIfMissing', () => {
      it('should add a OtpVerification to an empty array', () => {
        const otpVerification: IOtpVerification = sampleWithRequiredData;
        expectedResult = service.addOtpVerificationToCollectionIfMissing([], otpVerification);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(otpVerification);
      });

      it('should not add a OtpVerification to an array that contains it', () => {
        const otpVerification: IOtpVerification = sampleWithRequiredData;
        const otpVerificationCollection: IOtpVerification[] = [
          {
            ...otpVerification,
          },
          sampleWithPartialData,
        ];
        expectedResult = service.addOtpVerificationToCollectionIfMissing(otpVerificationCollection, otpVerification);
        expect(expectedResult).toHaveLength(2);
      });

      it("should add a OtpVerification to an array that doesn't contain it", () => {
        const otpVerification: IOtpVerification = sampleWithRequiredData;
        const otpVerificationCollection: IOtpVerification[] = [sampleWithPartialData];
        expectedResult = service.addOtpVerificationToCollectionIfMissing(otpVerificationCollection, otpVerification);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(otpVerification);
      });

      it('should add only unique OtpVerification to an array', () => {
        const otpVerificationArray: IOtpVerification[] = [sampleWithRequiredData, sampleWithPartialData, sampleWithFullData];
        const otpVerificationCollection: IOtpVerification[] = [sampleWithRequiredData];
        expectedResult = service.addOtpVerificationToCollectionIfMissing(otpVerificationCollection, ...otpVerificationArray);
        expect(expectedResult).toHaveLength(3);
      });

      it('should accept varargs', () => {
        const otpVerification: IOtpVerification = sampleWithRequiredData;
        const otpVerification2: IOtpVerification = sampleWithPartialData;
        expectedResult = service.addOtpVerificationToCollectionIfMissing([], otpVerification, otpVerification2);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(otpVerification);
        expect(expectedResult).toContain(otpVerification2);
      });

      it('should accept null and undefined values', () => {
        const otpVerification: IOtpVerification = sampleWithRequiredData;
        expectedResult = service.addOtpVerificationToCollectionIfMissing([], null, otpVerification, undefined);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(otpVerification);
      });

      it('should return initial array if no OtpVerification is added', () => {
        const otpVerificationCollection: IOtpVerification[] = [sampleWithRequiredData];
        expectedResult = service.addOtpVerificationToCollectionIfMissing(otpVerificationCollection, undefined, null);
        expect(expectedResult).toEqual(otpVerificationCollection);
      });
    });

    describe('compareOtpVerification', () => {
      it('Should return true if both entities are null', () => {
        const entity1 = null;
        const entity2 = null;

        const compareResult = service.compareOtpVerification(entity1, entity2);

        expect(compareResult).toEqual(true);
      });

      it('Should return false if one entity is null', () => {
        const entity1 = { id: 123 };
        const entity2 = null;

        const compareResult1 = service.compareOtpVerification(entity1, entity2);
        const compareResult2 = service.compareOtpVerification(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('Should return false if primaryKey differs', () => {
        const entity1 = { id: 123 };
        const entity2 = { id: 456 };

        const compareResult1 = service.compareOtpVerification(entity1, entity2);
        const compareResult2 = service.compareOtpVerification(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('Should return false if primaryKey matches', () => {
        const entity1 = { id: 123 };
        const entity2 = { id: 123 };

        const compareResult1 = service.compareOtpVerification(entity1, entity2);
        const compareResult2 = service.compareOtpVerification(entity2, entity1);

        expect(compareResult1).toEqual(true);
        expect(compareResult2).toEqual(true);
      });
    });
  });

  afterEach(() => {
    httpMock.verify();
  });
});
