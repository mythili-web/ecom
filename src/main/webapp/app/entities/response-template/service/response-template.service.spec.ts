import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';

import { IResponseTemplate } from '../response-template.model';
import { sampleWithRequiredData, sampleWithNewData, sampleWithPartialData, sampleWithFullData } from '../response-template.test-samples';

import { ResponseTemplateService, RestResponseTemplate } from './response-template.service';

const requireRestSample: RestResponseTemplate = {
  ...sampleWithRequiredData,
  lastUsedDate: sampleWithRequiredData.lastUsedDate?.toJSON(),
  createdDate: sampleWithRequiredData.createdDate?.toJSON(),
  updatedDate: sampleWithRequiredData.updatedDate?.toJSON(),
};

describe('ResponseTemplate Service', () => {
  let service: ResponseTemplateService;
  let httpMock: HttpTestingController;
  let expectedResult: IResponseTemplate | IResponseTemplate[] | boolean | null;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
    });
    expectedResult = null;
    service = TestBed.inject(ResponseTemplateService);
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

    it('should create a ResponseTemplate', () => {
      // eslint-disable-next-line @typescript-eslint/no-unused-vars
      const responseTemplate = { ...sampleWithNewData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.create(responseTemplate).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'POST' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should update a ResponseTemplate', () => {
      const responseTemplate = { ...sampleWithRequiredData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.update(responseTemplate).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PUT' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should partial update a ResponseTemplate', () => {
      const patchObject = { ...sampleWithPartialData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.partialUpdate(patchObject).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PATCH' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should return a list of ResponseTemplate', () => {
      const returnedFromService = { ...requireRestSample };

      const expected = { ...sampleWithRequiredData };

      service.query().subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush([returnedFromService]);
      httpMock.verify();
      expect(expectedResult).toMatchObject([expected]);
    });

    it('should delete a ResponseTemplate', () => {
      const expected = true;

      service.delete(123).subscribe(resp => (expectedResult = resp.ok));

      const req = httpMock.expectOne({ method: 'DELETE' });
      req.flush({ status: 200 });
      expect(expectedResult).toBe(expected);
    });

    describe('addResponseTemplateToCollectionIfMissing', () => {
      it('should add a ResponseTemplate to an empty array', () => {
        const responseTemplate: IResponseTemplate = sampleWithRequiredData;
        expectedResult = service.addResponseTemplateToCollectionIfMissing([], responseTemplate);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(responseTemplate);
      });

      it('should not add a ResponseTemplate to an array that contains it', () => {
        const responseTemplate: IResponseTemplate = sampleWithRequiredData;
        const responseTemplateCollection: IResponseTemplate[] = [
          {
            ...responseTemplate,
          },
          sampleWithPartialData,
        ];
        expectedResult = service.addResponseTemplateToCollectionIfMissing(responseTemplateCollection, responseTemplate);
        expect(expectedResult).toHaveLength(2);
      });

      it("should add a ResponseTemplate to an array that doesn't contain it", () => {
        const responseTemplate: IResponseTemplate = sampleWithRequiredData;
        const responseTemplateCollection: IResponseTemplate[] = [sampleWithPartialData];
        expectedResult = service.addResponseTemplateToCollectionIfMissing(responseTemplateCollection, responseTemplate);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(responseTemplate);
      });

      it('should add only unique ResponseTemplate to an array', () => {
        const responseTemplateArray: IResponseTemplate[] = [sampleWithRequiredData, sampleWithPartialData, sampleWithFullData];
        const responseTemplateCollection: IResponseTemplate[] = [sampleWithRequiredData];
        expectedResult = service.addResponseTemplateToCollectionIfMissing(responseTemplateCollection, ...responseTemplateArray);
        expect(expectedResult).toHaveLength(3);
      });

      it('should accept varargs', () => {
        const responseTemplate: IResponseTemplate = sampleWithRequiredData;
        const responseTemplate2: IResponseTemplate = sampleWithPartialData;
        expectedResult = service.addResponseTemplateToCollectionIfMissing([], responseTemplate, responseTemplate2);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(responseTemplate);
        expect(expectedResult).toContain(responseTemplate2);
      });

      it('should accept null and undefined values', () => {
        const responseTemplate: IResponseTemplate = sampleWithRequiredData;
        expectedResult = service.addResponseTemplateToCollectionIfMissing([], null, responseTemplate, undefined);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(responseTemplate);
      });

      it('should return initial array if no ResponseTemplate is added', () => {
        const responseTemplateCollection: IResponseTemplate[] = [sampleWithRequiredData];
        expectedResult = service.addResponseTemplateToCollectionIfMissing(responseTemplateCollection, undefined, null);
        expect(expectedResult).toEqual(responseTemplateCollection);
      });
    });

    describe('compareResponseTemplate', () => {
      it('Should return true if both entities are null', () => {
        const entity1 = null;
        const entity2 = null;

        const compareResult = service.compareResponseTemplate(entity1, entity2);

        expect(compareResult).toEqual(true);
      });

      it('Should return false if one entity is null', () => {
        const entity1 = { id: 123 };
        const entity2 = null;

        const compareResult1 = service.compareResponseTemplate(entity1, entity2);
        const compareResult2 = service.compareResponseTemplate(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('Should return false if primaryKey differs', () => {
        const entity1 = { id: 123 };
        const entity2 = { id: 456 };

        const compareResult1 = service.compareResponseTemplate(entity1, entity2);
        const compareResult2 = service.compareResponseTemplate(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('Should return false if primaryKey matches', () => {
        const entity1 = { id: 123 };
        const entity2 = { id: 123 };

        const compareResult1 = service.compareResponseTemplate(entity1, entity2);
        const compareResult2 = service.compareResponseTemplate(entity2, entity1);

        expect(compareResult1).toEqual(true);
        expect(compareResult2).toEqual(true);
      });
    });
  });

  afterEach(() => {
    httpMock.verify();
  });
});
