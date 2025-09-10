import { TestBed } from '@angular/core/testing';

import { sampleWithRequiredData, sampleWithNewData } from '../ticket-escalation.test-samples';

import { TicketEscalationFormService } from './ticket-escalation-form.service';

describe('TicketEscalation Form Service', () => {
  let service: TicketEscalationFormService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(TicketEscalationFormService);
  });

  describe('Service methods', () => {
    describe('createTicketEscalationFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createTicketEscalationFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            escalationReason: expect.any(Object),
            escalationLevel: expect.any(Object),
            description: expect.any(Object),
            priority: expect.any(Object),
            escalatedDate: expect.any(Object),
            acknowledgedDate: expect.any(Object),
            resolvedDate: expect.any(Object),
            notes: expect.any(Object),
            isActive: expect.any(Object),
            createdBy: expect.any(Object),
            modifiedBy: expect.any(Object),
            escalatedByUser: expect.any(Object),
            acknowledgedByUser: expect.any(Object),
            ticket: expect.any(Object),
          })
        );
      });

      it('passing ITicketEscalation should create a new form with FormGroup', () => {
        const formGroup = service.createTicketEscalationFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            escalationReason: expect.any(Object),
            escalationLevel: expect.any(Object),
            description: expect.any(Object),
            priority: expect.any(Object),
            escalatedDate: expect.any(Object),
            acknowledgedDate: expect.any(Object),
            resolvedDate: expect.any(Object),
            notes: expect.any(Object),
            isActive: expect.any(Object),
            createdBy: expect.any(Object),
            modifiedBy: expect.any(Object),
            escalatedByUser: expect.any(Object),
            acknowledgedByUser: expect.any(Object),
            ticket: expect.any(Object),
          })
        );
      });
    });

    describe('getTicketEscalation', () => {
      it('should return NewTicketEscalation for default TicketEscalation initial value', () => {
        // eslint-disable-next-line @typescript-eslint/no-unused-vars
        const formGroup = service.createTicketEscalationFormGroup(sampleWithNewData);

        const ticketEscalation = service.getTicketEscalation(formGroup) as any;

        expect(ticketEscalation).toMatchObject(sampleWithNewData);
      });

      it('should return NewTicketEscalation for empty TicketEscalation initial value', () => {
        const formGroup = service.createTicketEscalationFormGroup();

        const ticketEscalation = service.getTicketEscalation(formGroup) as any;

        expect(ticketEscalation).toMatchObject({});
      });

      it('should return ITicketEscalation', () => {
        const formGroup = service.createTicketEscalationFormGroup(sampleWithRequiredData);

        const ticketEscalation = service.getTicketEscalation(formGroup) as any;

        expect(ticketEscalation).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing ITicketEscalation should not enable id FormControl', () => {
        const formGroup = service.createTicketEscalationFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewTicketEscalation should disable id FormControl', () => {
        const formGroup = service.createTicketEscalationFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
