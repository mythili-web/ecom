import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';

import { DATE_FORMAT } from 'app/config/input.constants';
import { ISupportMetrics } from '../support-metrics.model';
import { sampleWithRequiredData, sampleWithNewData, sampleWithPartialData, sampleWithFullData } from '../support-metrics.test-samples';

import { SupportMetricsService, RestSupportMetrics } from './support-metrics.service';

const requireRestSample: RestSupportMetrics = {
  ...sampleWithRequiredData,
  metricDate: sampleWithRequiredData.metricDate?.format(DATE_FORMAT),
  createdDate: sampleWithRequiredData.createdDate?.toJSON(),
};

describe('SupportMetrics Service', () => {
  let service: SupportMetricsService;
  let httpMock: HttpTestingController;
  let expectedResult: ISupportMetrics | ISupportMetrics[] | boolean | null;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
    });
    expectedResult = null;
    service = TestBed.inject(SupportMetricsService);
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

    it('should create a SupportMetrics', () => {
      // eslint-disable-next-line @typescript-eslint/no-unused-vars
      const supportMetrics = { ...sampleWithNewData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.create(supportMetrics).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'POST' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should update a SupportMetrics', () => {
      const supportMetrics = { ...sampleWithRequiredData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.update(supportMetrics).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PUT' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should partial update a SupportMetrics', () => {
      const patchObject = { ...sampleWithPartialData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.partialUpdate(patchObject).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PATCH' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should return a list of SupportMetrics', () => {
      const returnedFromService = { ...requireRestSample };

      const expected = { ...sampleWithRequiredData };

      service.query().subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush([returnedFromService]);
      httpMock.verify();
      expect(expectedResult).toMatchObject([expected]);
    });

    it('should delete a SupportMetrics', () => {
      const expected = true;

      service.delete(123).subscribe(resp => (expectedResult = resp.ok));

      const req = httpMock.expectOne({ method: 'DELETE' });
      req.flush({ status: 200 });
      expect(expectedResult).toBe(expected);
    });

    describe('addSupportMetricsToCollectionIfMissing', () => {
      it('should add a SupportMetrics to an empty array', () => {
        const supportMetrics: ISupportMetrics = sampleWithRequiredData;
        expectedResult = service.addSupportMetricsToCollectionIfMissing([], supportMetrics);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(supportMetrics);
      });

      it('should not add a SupportMetrics to an array that contains it', () => {
        const supportMetrics: ISupportMetrics = sampleWithRequiredData;
        const supportMetricsCollection: ISupportMetrics[] = [
          {
            ...supportMetrics,
          },
          sampleWithPartialData,
        ];
        expectedResult = service.addSupportMetricsToCollectionIfMissing(supportMetricsCollection, supportMetrics);
        expect(expectedResult).toHaveLength(2);
      });

      it("should add a SupportMetrics to an array that doesn't contain it", () => {
        const supportMetrics: ISupportMetrics = sampleWithRequiredData;
        const supportMetricsCollection: ISupportMetrics[] = [sampleWithPartialData];
        expectedResult = service.addSupportMetricsToCollectionIfMissing(supportMetricsCollection, supportMetrics);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(supportMetrics);
      });

      it('should add only unique SupportMetrics to an array', () => {
        const supportMetricsArray: ISupportMetrics[] = [sampleWithRequiredData, sampleWithPartialData, sampleWithFullData];
        const supportMetricsCollection: ISupportMetrics[] = [sampleWithRequiredData];
        expectedResult = service.addSupportMetricsToCollectionIfMissing(supportMetricsCollection, ...supportMetricsArray);
        expect(expectedResult).toHaveLength(3);
      });

      it('should accept varargs', () => {
        const supportMetrics: ISupportMetrics = sampleWithRequiredData;
        const supportMetrics2: ISupportMetrics = sampleWithPartialData;
        expectedResult = service.addSupportMetricsToCollectionIfMissing([], supportMetrics, supportMetrics2);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(supportMetrics);
        expect(expectedResult).toContain(supportMetrics2);
      });

      it('should accept null and undefined values', () => {
        const supportMetrics: ISupportMetrics = sampleWithRequiredData;
        expectedResult = service.addSupportMetricsToCollectionIfMissing([], null, supportMetrics, undefined);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(supportMetrics);
      });

      it('should return initial array if no SupportMetrics is added', () => {
        const supportMetricsCollection: ISupportMetrics[] = [sampleWithRequiredData];
        expectedResult = service.addSupportMetricsToCollectionIfMissing(supportMetricsCollection, undefined, null);
        expect(expectedResult).toEqual(supportMetricsCollection);
      });
    });

    describe('compareSupportMetrics', () => {
      it('Should return true if both entities are null', () => {
        const entity1 = null;
        const entity2 = null;

        const compareResult = service.compareSupportMetrics(entity1, entity2);

        expect(compareResult).toEqual(true);
      });

      it('Should return false if one entity is null', () => {
        const entity1 = { id: 123 };
        const entity2 = null;

        const compareResult1 = service.compareSupportMetrics(entity1, entity2);
        const compareResult2 = service.compareSupportMetrics(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('Should return false if primaryKey differs', () => {
        const entity1 = { id: 123 };
        const entity2 = { id: 456 };

        const compareResult1 = service.compareSupportMetrics(entity1, entity2);
        const compareResult2 = service.compareSupportMetrics(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('Should return false if primaryKey matches', () => {
        const entity1 = { id: 123 };
        const entity2 = { id: 123 };

        const compareResult1 = service.compareSupportMetrics(entity1, entity2);
        const compareResult2 = service.compareSupportMetrics(entity2, entity1);

        expect(compareResult1).toEqual(true);
        expect(compareResult2).toEqual(true);
      });
    });
  });

  afterEach(() => {
    httpMock.verify();
  });
});
