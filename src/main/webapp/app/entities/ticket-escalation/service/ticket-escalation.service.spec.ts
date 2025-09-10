import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';

import { ITicketEscalation } from '../ticket-escalation.model';
import { sampleWithRequiredData, sampleWithNewData, sampleWithPartialData, sampleWithFullData } from '../ticket-escalation.test-samples';

import { TicketEscalationService, RestTicketEscalation } from './ticket-escalation.service';

const requireRestSample: RestTicketEscalation = {
  ...sampleWithRequiredData,
  escalatedDate: sampleWithRequiredData.escalatedDate?.toJSON(),
  acknowledgedDate: sampleWithRequiredData.acknowledgedDate?.toJSON(),
  resolvedDate: sampleWithRequiredData.resolvedDate?.toJSON(),
};

describe('TicketEscalation Service', () => {
  let service: TicketEscalationService;
  let httpMock: HttpTestingController;
  let expectedResult: ITicketEscalation | ITicketEscalation[] | boolean | null;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
    });
    expectedResult = null;
    service = TestBed.inject(TicketEscalationService);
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

    it('should create a TicketEscalation', () => {
      // eslint-disable-next-line @typescript-eslint/no-unused-vars
      const ticketEscalation = { ...sampleWithNewData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.create(ticketEscalation).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'POST' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should update a TicketEscalation', () => {
      const ticketEscalation = { ...sampleWithRequiredData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.update(ticketEscalation).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PUT' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should partial update a TicketEscalation', () => {
      const patchObject = { ...sampleWithPartialData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.partialUpdate(patchObject).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PATCH' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should return a list of TicketEscalation', () => {
      const returnedFromService = { ...requireRestSample };

      const expected = { ...sampleWithRequiredData };

      service.query().subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush([returnedFromService]);
      httpMock.verify();
      expect(expectedResult).toMatchObject([expected]);
    });

    it('should delete a TicketEscalation', () => {
      const expected = true;

      service.delete(123).subscribe(resp => (expectedResult = resp.ok));

      const req = httpMock.expectOne({ method: 'DELETE' });
      req.flush({ status: 200 });
      expect(expectedResult).toBe(expected);
    });

    describe('addTicketEscalationToCollectionIfMissing', () => {
      it('should add a TicketEscalation to an empty array', () => {
        const ticketEscalation: ITicketEscalation = sampleWithRequiredData;
        expectedResult = service.addTicketEscalationToCollectionIfMissing([], ticketEscalation);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(ticketEscalation);
      });

      it('should not add a TicketEscalation to an array that contains it', () => {
        const ticketEscalation: ITicketEscalation = sampleWithRequiredData;
        const ticketEscalationCollection: ITicketEscalation[] = [
          {
            ...ticketEscalation,
          },
          sampleWithPartialData,
        ];
        expectedResult = service.addTicketEscalationToCollectionIfMissing(ticketEscalationCollection, ticketEscalation);
        expect(expectedResult).toHaveLength(2);
      });

      it("should add a TicketEscalation to an array that doesn't contain it", () => {
        const ticketEscalation: ITicketEscalation = sampleWithRequiredData;
        const ticketEscalationCollection: ITicketEscalation[] = [sampleWithPartialData];
        expectedResult = service.addTicketEscalationToCollectionIfMissing(ticketEscalationCollection, ticketEscalation);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(ticketEscalation);
      });

      it('should add only unique TicketEscalation to an array', () => {
        const ticketEscalationArray: ITicketEscalation[] = [sampleWithRequiredData, sampleWithPartialData, sampleWithFullData];
        const ticketEscalationCollection: ITicketEscalation[] = [sampleWithRequiredData];
        expectedResult = service.addTicketEscalationToCollectionIfMissing(ticketEscalationCollection, ...ticketEscalationArray);
        expect(expectedResult).toHaveLength(3);
      });

      it('should accept varargs', () => {
        const ticketEscalation: ITicketEscalation = sampleWithRequiredData;
        const ticketEscalation2: ITicketEscalation = sampleWithPartialData;
        expectedResult = service.addTicketEscalationToCollectionIfMissing([], ticketEscalation, ticketEscalation2);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(ticketEscalation);
        expect(expectedResult).toContain(ticketEscalation2);
      });

      it('should accept null and undefined values', () => {
        const ticketEscalation: ITicketEscalation = sampleWithRequiredData;
        expectedResult = service.addTicketEscalationToCollectionIfMissing([], null, ticketEscalation, undefined);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(ticketEscalation);
      });

      it('should return initial array if no TicketEscalation is added', () => {
        const ticketEscalationCollection: ITicketEscalation[] = [sampleWithRequiredData];
        expectedResult = service.addTicketEscalationToCollectionIfMissing(ticketEscalationCollection, undefined, null);
        expect(expectedResult).toEqual(ticketEscalationCollection);
      });
    });

    describe('compareTicketEscalation', () => {
      it('Should return true if both entities are null', () => {
        const entity1 = null;
        const entity2 = null;

        const compareResult = service.compareTicketEscalation(entity1, entity2);

        expect(compareResult).toEqual(true);
      });

      it('Should return false if one entity is null', () => {
        const entity1 = { id: 123 };
        const entity2 = null;

        const compareResult1 = service.compareTicketEscalation(entity1, entity2);
        const compareResult2 = service.compareTicketEscalation(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('Should return false if primaryKey differs', () => {
        const entity1 = { id: 123 };
        const entity2 = { id: 456 };

        const compareResult1 = service.compareTicketEscalation(entity1, entity2);
        const compareResult2 = service.compareTicketEscalation(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('Should return false if primaryKey matches', () => {
        const entity1 = { id: 123 };
        const entity2 = { id: 123 };

        const compareResult1 = service.compareTicketEscalation(entity1, entity2);
        const compareResult2 = service.compareTicketEscalation(entity2, entity1);

        expect(compareResult1).toEqual(true);
        expect(compareResult2).toEqual(true);
      });
    });
  });

  afterEach(() => {
    httpMock.verify();
  });
});
