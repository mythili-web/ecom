import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';

import { ITicketMessage } from '../ticket-message.model';
import { sampleWithRequiredData, sampleWithNewData, sampleWithPartialData, sampleWithFullData } from '../ticket-message.test-samples';

import { TicketMessageService, RestTicketMessage } from './ticket-message.service';

const requireRestSample: RestTicketMessage = {
  ...sampleWithRequiredData,
  readDate: sampleWithRequiredData.readDate?.toJSON(),
  editedDate: sampleWithRequiredData.editedDate?.toJSON(),
  createdDate: sampleWithRequiredData.createdDate?.toJSON(),
};

describe('TicketMessage Service', () => {
  let service: TicketMessageService;
  let httpMock: HttpTestingController;
  let expectedResult: ITicketMessage | ITicketMessage[] | boolean | null;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
    });
    expectedResult = null;
    service = TestBed.inject(TicketMessageService);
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

    it('should create a TicketMessage', () => {
      // eslint-disable-next-line @typescript-eslint/no-unused-vars
      const ticketMessage = { ...sampleWithNewData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.create(ticketMessage).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'POST' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should update a TicketMessage', () => {
      const ticketMessage = { ...sampleWithRequiredData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.update(ticketMessage).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PUT' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should partial update a TicketMessage', () => {
      const patchObject = { ...sampleWithPartialData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.partialUpdate(patchObject).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PATCH' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should return a list of TicketMessage', () => {
      const returnedFromService = { ...requireRestSample };

      const expected = { ...sampleWithRequiredData };

      service.query().subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush([returnedFromService]);
      httpMock.verify();
      expect(expectedResult).toMatchObject([expected]);
    });

    it('should delete a TicketMessage', () => {
      const expected = true;

      service.delete(123).subscribe(resp => (expectedResult = resp.ok));

      const req = httpMock.expectOne({ method: 'DELETE' });
      req.flush({ status: 200 });
      expect(expectedResult).toBe(expected);
    });

    describe('addTicketMessageToCollectionIfMissing', () => {
      it('should add a TicketMessage to an empty array', () => {
        const ticketMessage: ITicketMessage = sampleWithRequiredData;
        expectedResult = service.addTicketMessageToCollectionIfMissing([], ticketMessage);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(ticketMessage);
      });

      it('should not add a TicketMessage to an array that contains it', () => {
        const ticketMessage: ITicketMessage = sampleWithRequiredData;
        const ticketMessageCollection: ITicketMessage[] = [
          {
            ...ticketMessage,
          },
          sampleWithPartialData,
        ];
        expectedResult = service.addTicketMessageToCollectionIfMissing(ticketMessageCollection, ticketMessage);
        expect(expectedResult).toHaveLength(2);
      });

      it("should add a TicketMessage to an array that doesn't contain it", () => {
        const ticketMessage: ITicketMessage = sampleWithRequiredData;
        const ticketMessageCollection: ITicketMessage[] = [sampleWithPartialData];
        expectedResult = service.addTicketMessageToCollectionIfMissing(ticketMessageCollection, ticketMessage);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(ticketMessage);
      });

      it('should add only unique TicketMessage to an array', () => {
        const ticketMessageArray: ITicketMessage[] = [sampleWithRequiredData, sampleWithPartialData, sampleWithFullData];
        const ticketMessageCollection: ITicketMessage[] = [sampleWithRequiredData];
        expectedResult = service.addTicketMessageToCollectionIfMissing(ticketMessageCollection, ...ticketMessageArray);
        expect(expectedResult).toHaveLength(3);
      });

      it('should accept varargs', () => {
        const ticketMessage: ITicketMessage = sampleWithRequiredData;
        const ticketMessage2: ITicketMessage = sampleWithPartialData;
        expectedResult = service.addTicketMessageToCollectionIfMissing([], ticketMessage, ticketMessage2);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(ticketMessage);
        expect(expectedResult).toContain(ticketMessage2);
      });

      it('should accept null and undefined values', () => {
        const ticketMessage: ITicketMessage = sampleWithRequiredData;
        expectedResult = service.addTicketMessageToCollectionIfMissing([], null, ticketMessage, undefined);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(ticketMessage);
      });

      it('should return initial array if no TicketMessage is added', () => {
        const ticketMessageCollection: ITicketMessage[] = [sampleWithRequiredData];
        expectedResult = service.addTicketMessageToCollectionIfMissing(ticketMessageCollection, undefined, null);
        expect(expectedResult).toEqual(ticketMessageCollection);
      });
    });

    describe('compareTicketMessage', () => {
      it('Should return true if both entities are null', () => {
        const entity1 = null;
        const entity2 = null;

        const compareResult = service.compareTicketMessage(entity1, entity2);

        expect(compareResult).toEqual(true);
      });

      it('Should return false if one entity is null', () => {
        const entity1 = { id: 123 };
        const entity2 = null;

        const compareResult1 = service.compareTicketMessage(entity1, entity2);
        const compareResult2 = service.compareTicketMessage(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('Should return false if primaryKey differs', () => {
        const entity1 = { id: 123 };
        const entity2 = { id: 456 };

        const compareResult1 = service.compareTicketMessage(entity1, entity2);
        const compareResult2 = service.compareTicketMessage(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('Should return false if primaryKey matches', () => {
        const entity1 = { id: 123 };
        const entity2 = { id: 123 };

        const compareResult1 = service.compareTicketMessage(entity1, entity2);
        const compareResult2 = service.compareTicketMessage(entity2, entity1);

        expect(compareResult1).toEqual(true);
        expect(compareResult2).toEqual(true);
      });
    });
  });

  afterEach(() => {
    httpMock.verify();
  });
});
