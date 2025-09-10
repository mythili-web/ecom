import { TestBed } from '@angular/core/testing';

import { sampleWithRequiredData, sampleWithNewData } from '../ticket-message.test-samples';

import { TicketMessageFormService } from './ticket-message-form.service';

describe('TicketMessage Form Service', () => {
  let service: TicketMessageFormService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(TicketMessageFormService);
  });

  describe('Service methods', () => {
    describe('createTicketMessageFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createTicketMessageFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            messageText: expect.any(Object),
            messageType: expect.any(Object),
            senderType: expect.any(Object),
            senderName: expect.any(Object),
            isInternal: expect.any(Object),
            attachments: expect.any(Object),
            readByCustomer: expect.any(Object),
            readByAgent: expect.any(Object),
            readDate: expect.any(Object),
            isEdited: expect.any(Object),
            editedDate: expect.any(Object),
            createdDate: expect.any(Object),
            isActive: expect.any(Object),
            createdBy: expect.any(Object),
            modifiedBy: expect.any(Object),
            sender: expect.any(Object),
            editedByUser: expect.any(Object),
            ticket: expect.any(Object),
          })
        );
      });

      it('passing ITicketMessage should create a new form with FormGroup', () => {
        const formGroup = service.createTicketMessageFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            messageText: expect.any(Object),
            messageType: expect.any(Object),
            senderType: expect.any(Object),
            senderName: expect.any(Object),
            isInternal: expect.any(Object),
            attachments: expect.any(Object),
            readByCustomer: expect.any(Object),
            readByAgent: expect.any(Object),
            readDate: expect.any(Object),
            isEdited: expect.any(Object),
            editedDate: expect.any(Object),
            createdDate: expect.any(Object),
            isActive: expect.any(Object),
            createdBy: expect.any(Object),
            modifiedBy: expect.any(Object),
            sender: expect.any(Object),
            editedByUser: expect.any(Object),
            ticket: expect.any(Object),
          })
        );
      });
    });

    describe('getTicketMessage', () => {
      it('should return NewTicketMessage for default TicketMessage initial value', () => {
        // eslint-disable-next-line @typescript-eslint/no-unused-vars
        const formGroup = service.createTicketMessageFormGroup(sampleWithNewData);

        const ticketMessage = service.getTicketMessage(formGroup) as any;

        expect(ticketMessage).toMatchObject(sampleWithNewData);
      });

      it('should return NewTicketMessage for empty TicketMessage initial value', () => {
        const formGroup = service.createTicketMessageFormGroup();

        const ticketMessage = service.getTicketMessage(formGroup) as any;

        expect(ticketMessage).toMatchObject({});
      });

      it('should return ITicketMessage', () => {
        const formGroup = service.createTicketMessageFormGroup(sampleWithRequiredData);

        const ticketMessage = service.getTicketMessage(formGroup) as any;

        expect(ticketMessage).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing ITicketMessage should not enable id FormControl', () => {
        const formGroup = service.createTicketMessageFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewTicketMessage should disable id FormControl', () => {
        const formGroup = service.createTicketMessageFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
