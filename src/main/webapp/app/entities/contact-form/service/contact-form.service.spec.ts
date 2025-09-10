import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';

import { IContactForm } from '../contact-form.model';
import { sampleWithRequiredData, sampleWithNewData, sampleWithPartialData, sampleWithFullData } from '../contact-form.test-samples';

import { ContactFormService, RestContactForm } from './contact-form.service';

const requireRestSample: RestContactForm = {
  ...sampleWithRequiredData,
  submittedAt: sampleWithRequiredData.submittedAt?.toJSON(),
  respondedAt: sampleWithRequiredData.respondedAt?.toJSON(),
  createdDate: sampleWithRequiredData.createdDate?.toJSON(),
  modifiedDate: sampleWithRequiredData.modifiedDate?.toJSON(),
};

describe('ContactForm Service', () => {
  let service: ContactFormService;
  let httpMock: HttpTestingController;
  let expectedResult: IContactForm | IContactForm[] | boolean | null;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
    });
    expectedResult = null;
    service = TestBed.inject(ContactFormService);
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

    it('should create a ContactForm', () => {
      // eslint-disable-next-line @typescript-eslint/no-unused-vars
      const contactForm = { ...sampleWithNewData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.create(contactForm).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'POST' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should update a ContactForm', () => {
      const contactForm = { ...sampleWithRequiredData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.update(contactForm).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PUT' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should partial update a ContactForm', () => {
      const patchObject = { ...sampleWithPartialData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.partialUpdate(patchObject).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PATCH' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should return a list of ContactForm', () => {
      const returnedFromService = { ...requireRestSample };

      const expected = { ...sampleWithRequiredData };

      service.query().subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush([returnedFromService]);
      httpMock.verify();
      expect(expectedResult).toMatchObject([expected]);
    });

    it('should delete a ContactForm', () => {
      const expected = true;

      service.delete(123).subscribe(resp => (expectedResult = resp.ok));

      const req = httpMock.expectOne({ method: 'DELETE' });
      req.flush({ status: 200 });
      expect(expectedResult).toBe(expected);
    });

    describe('addContactFormToCollectionIfMissing', () => {
      it('should add a ContactForm to an empty array', () => {
        const contactForm: IContactForm = sampleWithRequiredData;
        expectedResult = service.addContactFormToCollectionIfMissing([], contactForm);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(contactForm);
      });

      it('should not add a ContactForm to an array that contains it', () => {
        const contactForm: IContactForm = sampleWithRequiredData;
        const contactFormCollection: IContactForm[] = [
          {
            ...contactForm,
          },
          sampleWithPartialData,
        ];
        expectedResult = service.addContactFormToCollectionIfMissing(contactFormCollection, contactForm);
        expect(expectedResult).toHaveLength(2);
      });

      it("should add a ContactForm to an array that doesn't contain it", () => {
        const contactForm: IContactForm = sampleWithRequiredData;
        const contactFormCollection: IContactForm[] = [sampleWithPartialData];
        expectedResult = service.addContactFormToCollectionIfMissing(contactFormCollection, contactForm);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(contactForm);
      });

      it('should add only unique ContactForm to an array', () => {
        const contactFormArray: IContactForm[] = [sampleWithRequiredData, sampleWithPartialData, sampleWithFullData];
        const contactFormCollection: IContactForm[] = [sampleWithRequiredData];
        expectedResult = service.addContactFormToCollectionIfMissing(contactFormCollection, ...contactFormArray);
        expect(expectedResult).toHaveLength(3);
      });

      it('should accept varargs', () => {
        const contactForm: IContactForm = sampleWithRequiredData;
        const contactForm2: IContactForm = sampleWithPartialData;
        expectedResult = service.addContactFormToCollectionIfMissing([], contactForm, contactForm2);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(contactForm);
        expect(expectedResult).toContain(contactForm2);
      });

      it('should accept null and undefined values', () => {
        const contactForm: IContactForm = sampleWithRequiredData;
        expectedResult = service.addContactFormToCollectionIfMissing([], null, contactForm, undefined);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(contactForm);
      });

      it('should return initial array if no ContactForm is added', () => {
        const contactFormCollection: IContactForm[] = [sampleWithRequiredData];
        expectedResult = service.addContactFormToCollectionIfMissing(contactFormCollection, undefined, null);
        expect(expectedResult).toEqual(contactFormCollection);
      });
    });

    describe('compareContactForm', () => {
      it('Should return true if both entities are null', () => {
        const entity1 = null;
        const entity2 = null;

        const compareResult = service.compareContactForm(entity1, entity2);

        expect(compareResult).toEqual(true);
      });

      it('Should return false if one entity is null', () => {
        const entity1 = { id: 123 };
        const entity2 = null;

        const compareResult1 = service.compareContactForm(entity1, entity2);
        const compareResult2 = service.compareContactForm(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('Should return false if primaryKey differs', () => {
        const entity1 = { id: 123 };
        const entity2 = { id: 456 };

        const compareResult1 = service.compareContactForm(entity1, entity2);
        const compareResult2 = service.compareContactForm(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('Should return false if primaryKey matches', () => {
        const entity1 = { id: 123 };
        const entity2 = { id: 123 };

        const compareResult1 = service.compareContactForm(entity1, entity2);
        const compareResult2 = service.compareContactForm(entity2, entity1);

        expect(compareResult1).toEqual(true);
        expect(compareResult2).toEqual(true);
      });
    });
  });

  afterEach(() => {
    httpMock.verify();
  });
});
