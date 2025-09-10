import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';

import { IAppConfiguration } from '../app-configuration.model';
import { sampleWithRequiredData, sampleWithNewData, sampleWithPartialData, sampleWithFullData } from '../app-configuration.test-samples';

import { AppConfigurationService, RestAppConfiguration } from './app-configuration.service';

const requireRestSample: RestAppConfiguration = {
  ...sampleWithRequiredData,
  createdDate: sampleWithRequiredData.createdDate?.toJSON(),
  modifiedDate: sampleWithRequiredData.modifiedDate?.toJSON(),
};

describe('AppConfiguration Service', () => {
  let service: AppConfigurationService;
  let httpMock: HttpTestingController;
  let expectedResult: IAppConfiguration | IAppConfiguration[] | boolean | null;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
    });
    expectedResult = null;
    service = TestBed.inject(AppConfigurationService);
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

    it('should create a AppConfiguration', () => {
      // eslint-disable-next-line @typescript-eslint/no-unused-vars
      const appConfiguration = { ...sampleWithNewData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.create(appConfiguration).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'POST' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should update a AppConfiguration', () => {
      const appConfiguration = { ...sampleWithRequiredData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.update(appConfiguration).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PUT' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should partial update a AppConfiguration', () => {
      const patchObject = { ...sampleWithPartialData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.partialUpdate(patchObject).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PATCH' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should return a list of AppConfiguration', () => {
      const returnedFromService = { ...requireRestSample };

      const expected = { ...sampleWithRequiredData };

      service.query().subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush([returnedFromService]);
      httpMock.verify();
      expect(expectedResult).toMatchObject([expected]);
    });

    it('should delete a AppConfiguration', () => {
      const expected = true;

      service.delete(123).subscribe(resp => (expectedResult = resp.ok));

      const req = httpMock.expectOne({ method: 'DELETE' });
      req.flush({ status: 200 });
      expect(expectedResult).toBe(expected);
    });

    describe('addAppConfigurationToCollectionIfMissing', () => {
      it('should add a AppConfiguration to an empty array', () => {
        const appConfiguration: IAppConfiguration = sampleWithRequiredData;
        expectedResult = service.addAppConfigurationToCollectionIfMissing([], appConfiguration);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(appConfiguration);
      });

      it('should not add a AppConfiguration to an array that contains it', () => {
        const appConfiguration: IAppConfiguration = sampleWithRequiredData;
        const appConfigurationCollection: IAppConfiguration[] = [
          {
            ...appConfiguration,
          },
          sampleWithPartialData,
        ];
        expectedResult = service.addAppConfigurationToCollectionIfMissing(appConfigurationCollection, appConfiguration);
        expect(expectedResult).toHaveLength(2);
      });

      it("should add a AppConfiguration to an array that doesn't contain it", () => {
        const appConfiguration: IAppConfiguration = sampleWithRequiredData;
        const appConfigurationCollection: IAppConfiguration[] = [sampleWithPartialData];
        expectedResult = service.addAppConfigurationToCollectionIfMissing(appConfigurationCollection, appConfiguration);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(appConfiguration);
      });

      it('should add only unique AppConfiguration to an array', () => {
        const appConfigurationArray: IAppConfiguration[] = [sampleWithRequiredData, sampleWithPartialData, sampleWithFullData];
        const appConfigurationCollection: IAppConfiguration[] = [sampleWithRequiredData];
        expectedResult = service.addAppConfigurationToCollectionIfMissing(appConfigurationCollection, ...appConfigurationArray);
        expect(expectedResult).toHaveLength(3);
      });

      it('should accept varargs', () => {
        const appConfiguration: IAppConfiguration = sampleWithRequiredData;
        const appConfiguration2: IAppConfiguration = sampleWithPartialData;
        expectedResult = service.addAppConfigurationToCollectionIfMissing([], appConfiguration, appConfiguration2);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(appConfiguration);
        expect(expectedResult).toContain(appConfiguration2);
      });

      it('should accept null and undefined values', () => {
        const appConfiguration: IAppConfiguration = sampleWithRequiredData;
        expectedResult = service.addAppConfigurationToCollectionIfMissing([], null, appConfiguration, undefined);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(appConfiguration);
      });

      it('should return initial array if no AppConfiguration is added', () => {
        const appConfigurationCollection: IAppConfiguration[] = [sampleWithRequiredData];
        expectedResult = service.addAppConfigurationToCollectionIfMissing(appConfigurationCollection, undefined, null);
        expect(expectedResult).toEqual(appConfigurationCollection);
      });
    });

    describe('compareAppConfiguration', () => {
      it('Should return true if both entities are null', () => {
        const entity1 = null;
        const entity2 = null;

        const compareResult = service.compareAppConfiguration(entity1, entity2);

        expect(compareResult).toEqual(true);
      });

      it('Should return false if one entity is null', () => {
        const entity1 = { id: 123 };
        const entity2 = null;

        const compareResult1 = service.compareAppConfiguration(entity1, entity2);
        const compareResult2 = service.compareAppConfiguration(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('Should return false if primaryKey differs', () => {
        const entity1 = { id: 123 };
        const entity2 = { id: 456 };

        const compareResult1 = service.compareAppConfiguration(entity1, entity2);
        const compareResult2 = service.compareAppConfiguration(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('Should return false if primaryKey matches', () => {
        const entity1 = { id: 123 };
        const entity2 = { id: 123 };

        const compareResult1 = service.compareAppConfiguration(entity1, entity2);
        const compareResult2 = service.compareAppConfiguration(entity2, entity1);

        expect(compareResult1).toEqual(true);
        expect(compareResult2).toEqual(true);
      });
    });
  });

  afterEach(() => {
    httpMock.verify();
  });
});
