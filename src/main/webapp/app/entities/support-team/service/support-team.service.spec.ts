import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';

import { ISupportTeam } from '../support-team.model';
import { sampleWithRequiredData, sampleWithNewData, sampleWithPartialData, sampleWithFullData } from '../support-team.test-samples';

import { SupportTeamService, RestSupportTeam } from './support-team.service';

const requireRestSample: RestSupportTeam = {
  ...sampleWithRequiredData,
  createdDate: sampleWithRequiredData.createdDate?.toJSON(),
  updatedDate: sampleWithRequiredData.updatedDate?.toJSON(),
};

describe('SupportTeam Service', () => {
  let service: SupportTeamService;
  let httpMock: HttpTestingController;
  let expectedResult: ISupportTeam | ISupportTeam[] | boolean | null;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
    });
    expectedResult = null;
    service = TestBed.inject(SupportTeamService);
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

    it('should create a SupportTeam', () => {
      // eslint-disable-next-line @typescript-eslint/no-unused-vars
      const supportTeam = { ...sampleWithNewData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.create(supportTeam).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'POST' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should update a SupportTeam', () => {
      const supportTeam = { ...sampleWithRequiredData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.update(supportTeam).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PUT' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should partial update a SupportTeam', () => {
      const patchObject = { ...sampleWithPartialData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.partialUpdate(patchObject).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PATCH' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should return a list of SupportTeam', () => {
      const returnedFromService = { ...requireRestSample };

      const expected = { ...sampleWithRequiredData };

      service.query().subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush([returnedFromService]);
      httpMock.verify();
      expect(expectedResult).toMatchObject([expected]);
    });

    it('should delete a SupportTeam', () => {
      const expected = true;

      service.delete(123).subscribe(resp => (expectedResult = resp.ok));

      const req = httpMock.expectOne({ method: 'DELETE' });
      req.flush({ status: 200 });
      expect(expectedResult).toBe(expected);
    });

    describe('addSupportTeamToCollectionIfMissing', () => {
      it('should add a SupportTeam to an empty array', () => {
        const supportTeam: ISupportTeam = sampleWithRequiredData;
        expectedResult = service.addSupportTeamToCollectionIfMissing([], supportTeam);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(supportTeam);
      });

      it('should not add a SupportTeam to an array that contains it', () => {
        const supportTeam: ISupportTeam = sampleWithRequiredData;
        const supportTeamCollection: ISupportTeam[] = [
          {
            ...supportTeam,
          },
          sampleWithPartialData,
        ];
        expectedResult = service.addSupportTeamToCollectionIfMissing(supportTeamCollection, supportTeam);
        expect(expectedResult).toHaveLength(2);
      });

      it("should add a SupportTeam to an array that doesn't contain it", () => {
        const supportTeam: ISupportTeam = sampleWithRequiredData;
        const supportTeamCollection: ISupportTeam[] = [sampleWithPartialData];
        expectedResult = service.addSupportTeamToCollectionIfMissing(supportTeamCollection, supportTeam);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(supportTeam);
      });

      it('should add only unique SupportTeam to an array', () => {
        const supportTeamArray: ISupportTeam[] = [sampleWithRequiredData, sampleWithPartialData, sampleWithFullData];
        const supportTeamCollection: ISupportTeam[] = [sampleWithRequiredData];
        expectedResult = service.addSupportTeamToCollectionIfMissing(supportTeamCollection, ...supportTeamArray);
        expect(expectedResult).toHaveLength(3);
      });

      it('should accept varargs', () => {
        const supportTeam: ISupportTeam = sampleWithRequiredData;
        const supportTeam2: ISupportTeam = sampleWithPartialData;
        expectedResult = service.addSupportTeamToCollectionIfMissing([], supportTeam, supportTeam2);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(supportTeam);
        expect(expectedResult).toContain(supportTeam2);
      });

      it('should accept null and undefined values', () => {
        const supportTeam: ISupportTeam = sampleWithRequiredData;
        expectedResult = service.addSupportTeamToCollectionIfMissing([], null, supportTeam, undefined);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(supportTeam);
      });

      it('should return initial array if no SupportTeam is added', () => {
        const supportTeamCollection: ISupportTeam[] = [sampleWithRequiredData];
        expectedResult = service.addSupportTeamToCollectionIfMissing(supportTeamCollection, undefined, null);
        expect(expectedResult).toEqual(supportTeamCollection);
      });
    });

    describe('compareSupportTeam', () => {
      it('Should return true if both entities are null', () => {
        const entity1 = null;
        const entity2 = null;

        const compareResult = service.compareSupportTeam(entity1, entity2);

        expect(compareResult).toEqual(true);
      });

      it('Should return false if one entity is null', () => {
        const entity1 = { id: 123 };
        const entity2 = null;

        const compareResult1 = service.compareSupportTeam(entity1, entity2);
        const compareResult2 = service.compareSupportTeam(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('Should return false if primaryKey differs', () => {
        const entity1 = { id: 123 };
        const entity2 = { id: 456 };

        const compareResult1 = service.compareSupportTeam(entity1, entity2);
        const compareResult2 = service.compareSupportTeam(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('Should return false if primaryKey matches', () => {
        const entity1 = { id: 123 };
        const entity2 = { id: 123 };

        const compareResult1 = service.compareSupportTeam(entity1, entity2);
        const compareResult2 = service.compareSupportTeam(entity2, entity1);

        expect(compareResult1).toEqual(true);
        expect(compareResult2).toEqual(true);
      });
    });
  });

  afterEach(() => {
    httpMock.verify();
  });
});
