import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';

import { DATE_FORMAT } from 'app/config/input.constants';
import { ISupportAgent } from '../support-agent.model';
import { sampleWithRequiredData, sampleWithNewData, sampleWithPartialData, sampleWithFullData } from '../support-agent.test-samples';

import { SupportAgentService, RestSupportAgent } from './support-agent.service';

const requireRestSample: RestSupportAgent = {
  ...sampleWithRequiredData,
  hireDate: sampleWithRequiredData.hireDate?.format(DATE_FORMAT),
  lastLoginDate: sampleWithRequiredData.lastLoginDate?.toJSON(),
  createdDate: sampleWithRequiredData.createdDate?.toJSON(),
  updatedDate: sampleWithRequiredData.updatedDate?.toJSON(),
};

describe('SupportAgent Service', () => {
  let service: SupportAgentService;
  let httpMock: HttpTestingController;
  let expectedResult: ISupportAgent | ISupportAgent[] | boolean | null;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
    });
    expectedResult = null;
    service = TestBed.inject(SupportAgentService);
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

    it('should create a SupportAgent', () => {
      // eslint-disable-next-line @typescript-eslint/no-unused-vars
      const supportAgent = { ...sampleWithNewData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.create(supportAgent).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'POST' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should update a SupportAgent', () => {
      const supportAgent = { ...sampleWithRequiredData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.update(supportAgent).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PUT' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should partial update a SupportAgent', () => {
      const patchObject = { ...sampleWithPartialData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.partialUpdate(patchObject).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PATCH' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should return a list of SupportAgent', () => {
      const returnedFromService = { ...requireRestSample };

      const expected = { ...sampleWithRequiredData };

      service.query().subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush([returnedFromService]);
      httpMock.verify();
      expect(expectedResult).toMatchObject([expected]);
    });

    it('should delete a SupportAgent', () => {
      const expected = true;

      service.delete(123).subscribe(resp => (expectedResult = resp.ok));

      const req = httpMock.expectOne({ method: 'DELETE' });
      req.flush({ status: 200 });
      expect(expectedResult).toBe(expected);
    });

    describe('addSupportAgentToCollectionIfMissing', () => {
      it('should add a SupportAgent to an empty array', () => {
        const supportAgent: ISupportAgent = sampleWithRequiredData;
        expectedResult = service.addSupportAgentToCollectionIfMissing([], supportAgent);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(supportAgent);
      });

      it('should not add a SupportAgent to an array that contains it', () => {
        const supportAgent: ISupportAgent = sampleWithRequiredData;
        const supportAgentCollection: ISupportAgent[] = [
          {
            ...supportAgent,
          },
          sampleWithPartialData,
        ];
        expectedResult = service.addSupportAgentToCollectionIfMissing(supportAgentCollection, supportAgent);
        expect(expectedResult).toHaveLength(2);
      });

      it("should add a SupportAgent to an array that doesn't contain it", () => {
        const supportAgent: ISupportAgent = sampleWithRequiredData;
        const supportAgentCollection: ISupportAgent[] = [sampleWithPartialData];
        expectedResult = service.addSupportAgentToCollectionIfMissing(supportAgentCollection, supportAgent);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(supportAgent);
      });

      it('should add only unique SupportAgent to an array', () => {
        const supportAgentArray: ISupportAgent[] = [sampleWithRequiredData, sampleWithPartialData, sampleWithFullData];
        const supportAgentCollection: ISupportAgent[] = [sampleWithRequiredData];
        expectedResult = service.addSupportAgentToCollectionIfMissing(supportAgentCollection, ...supportAgentArray);
        expect(expectedResult).toHaveLength(3);
      });

      it('should accept varargs', () => {
        const supportAgent: ISupportAgent = sampleWithRequiredData;
        const supportAgent2: ISupportAgent = sampleWithPartialData;
        expectedResult = service.addSupportAgentToCollectionIfMissing([], supportAgent, supportAgent2);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(supportAgent);
        expect(expectedResult).toContain(supportAgent2);
      });

      it('should accept null and undefined values', () => {
        const supportAgent: ISupportAgent = sampleWithRequiredData;
        expectedResult = service.addSupportAgentToCollectionIfMissing([], null, supportAgent, undefined);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(supportAgent);
      });

      it('should return initial array if no SupportAgent is added', () => {
        const supportAgentCollection: ISupportAgent[] = [sampleWithRequiredData];
        expectedResult = service.addSupportAgentToCollectionIfMissing(supportAgentCollection, undefined, null);
        expect(expectedResult).toEqual(supportAgentCollection);
      });
    });

    describe('compareSupportAgent', () => {
      it('Should return true if both entities are null', () => {
        const entity1 = null;
        const entity2 = null;

        const compareResult = service.compareSupportAgent(entity1, entity2);

        expect(compareResult).toEqual(true);
      });

      it('Should return false if one entity is null', () => {
        const entity1 = { id: 123 };
        const entity2 = null;

        const compareResult1 = service.compareSupportAgent(entity1, entity2);
        const compareResult2 = service.compareSupportAgent(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('Should return false if primaryKey differs', () => {
        const entity1 = { id: 123 };
        const entity2 = { id: 456 };

        const compareResult1 = service.compareSupportAgent(entity1, entity2);
        const compareResult2 = service.compareSupportAgent(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('Should return false if primaryKey matches', () => {
        const entity1 = { id: 123 };
        const entity2 = { id: 123 };

        const compareResult1 = service.compareSupportAgent(entity1, entity2);
        const compareResult2 = service.compareSupportAgent(entity2, entity1);

        expect(compareResult1).toEqual(true);
        expect(compareResult2).toEqual(true);
      });
    });
  });

  afterEach(() => {
    httpMock.verify();
  });
});
