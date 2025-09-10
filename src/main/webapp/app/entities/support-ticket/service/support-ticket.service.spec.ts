import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';

import { ISupportTicket } from '../support-ticket.model';
import { sampleWithRequiredData, sampleWithNewData, sampleWithPartialData, sampleWithFullData } from '../support-ticket.test-samples';

import { SupportTicketService, RestSupportTicket } from './support-ticket.service';

const requireRestSample: RestSupportTicket = {
  ...sampleWithRequiredData,
  estimatedResolutionTime: sampleWithRequiredData.estimatedResolutionTime?.toJSON(),
  actualResolutionTime: sampleWithRequiredData.actualResolutionTime?.toJSON(),
  lastActivity: sampleWithRequiredData.lastActivity?.toJSON(),
  createdDate: sampleWithRequiredData.createdDate?.toJSON(),
  updatedDate: sampleWithRequiredData.updatedDate?.toJSON(),
  resolvedDate: sampleWithRequiredData.resolvedDate?.toJSON(),
  closedDate: sampleWithRequiredData.closedDate?.toJSON(),
};

describe('SupportTicket Service', () => {
  let service: SupportTicketService;
  let httpMock: HttpTestingController;
  let expectedResult: ISupportTicket | ISupportTicket[] | boolean | null;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
    });
    expectedResult = null;
    service = TestBed.inject(SupportTicketService);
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

    it('should create a SupportTicket', () => {
      // eslint-disable-next-line @typescript-eslint/no-unused-vars
      const supportTicket = { ...sampleWithNewData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.create(supportTicket).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'POST' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should update a SupportTicket', () => {
      const supportTicket = { ...sampleWithRequiredData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.update(supportTicket).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PUT' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should partial update a SupportTicket', () => {
      const patchObject = { ...sampleWithPartialData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.partialUpdate(patchObject).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PATCH' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should return a list of SupportTicket', () => {
      const returnedFromService = { ...requireRestSample };

      const expected = { ...sampleWithRequiredData };

      service.query().subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush([returnedFromService]);
      httpMock.verify();
      expect(expectedResult).toMatchObject([expected]);
    });

    it('should delete a SupportTicket', () => {
      const expected = true;

      service.delete(123).subscribe(resp => (expectedResult = resp.ok));

      const req = httpMock.expectOne({ method: 'DELETE' });
      req.flush({ status: 200 });
      expect(expectedResult).toBe(expected);
    });

    describe('addSupportTicketToCollectionIfMissing', () => {
      it('should add a SupportTicket to an empty array', () => {
        const supportTicket: ISupportTicket = sampleWithRequiredData;
        expectedResult = service.addSupportTicketToCollectionIfMissing([], supportTicket);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(supportTicket);
      });

      it('should not add a SupportTicket to an array that contains it', () => {
        const supportTicket: ISupportTicket = sampleWithRequiredData;
        const supportTicketCollection: ISupportTicket[] = [
          {
            ...supportTicket,
          },
          sampleWithPartialData,
        ];
        expectedResult = service.addSupportTicketToCollectionIfMissing(supportTicketCollection, supportTicket);
        expect(expectedResult).toHaveLength(2);
      });

      it("should add a SupportTicket to an array that doesn't contain it", () => {
        const supportTicket: ISupportTicket = sampleWithRequiredData;
        const supportTicketCollection: ISupportTicket[] = [sampleWithPartialData];
        expectedResult = service.addSupportTicketToCollectionIfMissing(supportTicketCollection, supportTicket);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(supportTicket);
      });

      it('should add only unique SupportTicket to an array', () => {
        const supportTicketArray: ISupportTicket[] = [sampleWithRequiredData, sampleWithPartialData, sampleWithFullData];
        const supportTicketCollection: ISupportTicket[] = [sampleWithRequiredData];
        expectedResult = service.addSupportTicketToCollectionIfMissing(supportTicketCollection, ...supportTicketArray);
        expect(expectedResult).toHaveLength(3);
      });

      it('should accept varargs', () => {
        const supportTicket: ISupportTicket = sampleWithRequiredData;
        const supportTicket2: ISupportTicket = sampleWithPartialData;
        expectedResult = service.addSupportTicketToCollectionIfMissing([], supportTicket, supportTicket2);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(supportTicket);
        expect(expectedResult).toContain(supportTicket2);
      });

      it('should accept null and undefined values', () => {
        const supportTicket: ISupportTicket = sampleWithRequiredData;
        expectedResult = service.addSupportTicketToCollectionIfMissing([], null, supportTicket, undefined);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(supportTicket);
      });

      it('should return initial array if no SupportTicket is added', () => {
        const supportTicketCollection: ISupportTicket[] = [sampleWithRequiredData];
        expectedResult = service.addSupportTicketToCollectionIfMissing(supportTicketCollection, undefined, null);
        expect(expectedResult).toEqual(supportTicketCollection);
      });
    });

    describe('compareSupportTicket', () => {
      it('Should return true if both entities are null', () => {
        const entity1 = null;
        const entity2 = null;

        const compareResult = service.compareSupportTicket(entity1, entity2);

        expect(compareResult).toEqual(true);
      });

      it('Should return false if one entity is null', () => {
        const entity1 = { id: 123 };
        const entity2 = null;

        const compareResult1 = service.compareSupportTicket(entity1, entity2);
        const compareResult2 = service.compareSupportTicket(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('Should return false if primaryKey differs', () => {
        const entity1 = { id: 123 };
        const entity2 = { id: 456 };

        const compareResult1 = service.compareSupportTicket(entity1, entity2);
        const compareResult2 = service.compareSupportTicket(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('Should return false if primaryKey matches', () => {
        const entity1 = { id: 123 };
        const entity2 = { id: 123 };

        const compareResult1 = service.compareSupportTicket(entity1, entity2);
        const compareResult2 = service.compareSupportTicket(entity2, entity1);

        expect(compareResult1).toEqual(true);
        expect(compareResult2).toEqual(true);
      });
    });
  });

  afterEach(() => {
    httpMock.verify();
  });
});
