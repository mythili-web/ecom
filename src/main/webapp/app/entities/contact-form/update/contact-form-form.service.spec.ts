import { TestBed } from '@angular/core/testing';

import { sampleWithRequiredData, sampleWithNewData } from '../contact-form.test-samples';

import { ContactFormFormService } from './contact-form-form.service';

describe('ContactForm Form Service', () => {
  let service: ContactFormFormService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(ContactFormFormService);
  });

  describe('Service methods', () => {
    describe('createContactFormFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createContactFormFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            name: expect.any(Object),
            email: expect.any(Object),
            phone: expect.any(Object),
            subject: expect.any(Object),
            message: expect.any(Object),
            type: expect.any(Object),
            status: expect.any(Object),
            priority: expect.any(Object),
            submittedAt: expect.any(Object),
            respondedAt: expect.any(Object),
            response: expect.any(Object),
            ipAddress: expect.any(Object),
            userAgent: expect.any(Object),
            source: expect.any(Object),
            createdDate: expect.any(Object),
            modifiedDate: expect.any(Object),
            createdBy: expect.any(Object),
            modifiedBy: expect.any(Object),
            user: expect.any(Object),
            assignedToUser: expect.any(Object),
          })
        );
      });

      it('passing IContactForm should create a new form with FormGroup', () => {
        const formGroup = service.createContactFormFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            name: expect.any(Object),
            email: expect.any(Object),
            phone: expect.any(Object),
            subject: expect.any(Object),
            message: expect.any(Object),
            type: expect.any(Object),
            status: expect.any(Object),
            priority: expect.any(Object),
            submittedAt: expect.any(Object),
            respondedAt: expect.any(Object),
            response: expect.any(Object),
            ipAddress: expect.any(Object),
            userAgent: expect.any(Object),
            source: expect.any(Object),
            createdDate: expect.any(Object),
            modifiedDate: expect.any(Object),
            createdBy: expect.any(Object),
            modifiedBy: expect.any(Object),
            user: expect.any(Object),
            assignedToUser: expect.any(Object),
          })
        );
      });
    });

    describe('getContactForm', () => {
      it('should return NewContactForm for default ContactForm initial value', () => {
        // eslint-disable-next-line @typescript-eslint/no-unused-vars
        const formGroup = service.createContactFormFormGroup(sampleWithNewData);

        const contactForm = service.getContactForm(formGroup) as any;

        expect(contactForm).toMatchObject(sampleWithNewData);
      });

      it('should return NewContactForm for empty ContactForm initial value', () => {
        const formGroup = service.createContactFormFormGroup();

        const contactForm = service.getContactForm(formGroup) as any;

        expect(contactForm).toMatchObject({});
      });

      it('should return IContactForm', () => {
        const formGroup = service.createContactFormFormGroup(sampleWithRequiredData);

        const contactForm = service.getContactForm(formGroup) as any;

        expect(contactForm).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing IContactForm should not enable id FormControl', () => {
        const formGroup = service.createContactFormFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewContactForm should disable id FormControl', () => {
        const formGroup = service.createContactFormFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
