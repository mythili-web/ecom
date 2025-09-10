import { TestBed } from '@angular/core/testing';

import { sampleWithRequiredData, sampleWithNewData } from '../support-ticket.test-samples';

import { SupportTicketFormService } from './support-ticket-form.service';

describe('SupportTicket Form Service', () => {
  let service: SupportTicketFormService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(SupportTicketFormService);
  });

  describe('Service methods', () => {
    describe('createSupportTicketFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createSupportTicketFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            ticketNumber: expect.any(Object),
            subject: expect.any(Object),
            description: expect.any(Object),
            priority: expect.any(Object),
            status: expect.any(Object),
            category: expect.any(Object),
            subCategory: expect.any(Object),
            source: expect.any(Object),
            estimatedResolutionTime: expect.any(Object),
            actualResolutionTime: expect.any(Object),
            customerSatisfactionRating: expect.any(Object),
            customerFeedback: expect.any(Object),
            internalNotes: expect.any(Object),
            tags: expect.any(Object),
            attachments: expect.any(Object),
            escalationLevel: expect.any(Object),
            isEscalated: expect.any(Object),
            lastActivity: expect.any(Object),
            createdDate: expect.any(Object),
            updatedDate: expect.any(Object),
            resolvedDate: expect.any(Object),
            closedDate: expect.any(Object),
            isActive: expect.any(Object),
            geoLocationId: expect.any(Object),
            createdBy: expect.any(Object),
            assignedAgent: expect.any(Object),
            assignedTeam: expect.any(Object),
            customer: expect.any(Object),
            product: expect.any(Object),
            order: expect.any(Object),
          })
        );
      });

      it('passing ISupportTicket should create a new form with FormGroup', () => {
        const formGroup = service.createSupportTicketFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            ticketNumber: expect.any(Object),
            subject: expect.any(Object),
            description: expect.any(Object),
            priority: expect.any(Object),
            status: expect.any(Object),
            category: expect.any(Object),
            subCategory: expect.any(Object),
            source: expect.any(Object),
            estimatedResolutionTime: expect.any(Object),
            actualResolutionTime: expect.any(Object),
            customerSatisfactionRating: expect.any(Object),
            customerFeedback: expect.any(Object),
            internalNotes: expect.any(Object),
            tags: expect.any(Object),
            attachments: expect.any(Object),
            escalationLevel: expect.any(Object),
            isEscalated: expect.any(Object),
            lastActivity: expect.any(Object),
            createdDate: expect.any(Object),
            updatedDate: expect.any(Object),
            resolvedDate: expect.any(Object),
            closedDate: expect.any(Object),
            isActive: expect.any(Object),
            geoLocationId: expect.any(Object),
            createdBy: expect.any(Object),
            assignedAgent: expect.any(Object),
            assignedTeam: expect.any(Object),
            customer: expect.any(Object),
            product: expect.any(Object),
            order: expect.any(Object),
          })
        );
      });
    });

    describe('getSupportTicket', () => {
      it('should return NewSupportTicket for default SupportTicket initial value', () => {
        // eslint-disable-next-line @typescript-eslint/no-unused-vars
        const formGroup = service.createSupportTicketFormGroup(sampleWithNewData);

        const supportTicket = service.getSupportTicket(formGroup) as any;

        expect(supportTicket).toMatchObject(sampleWithNewData);
      });

      it('should return NewSupportTicket for empty SupportTicket initial value', () => {
        const formGroup = service.createSupportTicketFormGroup();

        const supportTicket = service.getSupportTicket(formGroup) as any;

        expect(supportTicket).toMatchObject({});
      });

      it('should return ISupportTicket', () => {
        const formGroup = service.createSupportTicketFormGroup(sampleWithRequiredData);

        const supportTicket = service.getSupportTicket(formGroup) as any;

        expect(supportTicket).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing ISupportTicket should not enable id FormControl', () => {
        const formGroup = service.createSupportTicketFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewSupportTicket should disable id FormControl', () => {
        const formGroup = service.createSupportTicketFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
