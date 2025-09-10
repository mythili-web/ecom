import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpResponse } from '@angular/common/http';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { FormBuilder } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { RouterTestingModule } from '@angular/router/testing';
import { of, Subject, from } from 'rxjs';

import { TicketMessageFormService } from './ticket-message-form.service';
import { TicketMessageService } from '../service/ticket-message.service';
import { ITicketMessage } from '../ticket-message.model';

import { IUser } from 'app/entities/user/user.model';
import { UserService } from 'app/entities/user/user.service';
import { ISupportTicket } from 'app/entities/support-ticket/support-ticket.model';
import { SupportTicketService } from 'app/entities/support-ticket/service/support-ticket.service';

import { TicketMessageUpdateComponent } from './ticket-message-update.component';

describe('TicketMessage Management Update Component', () => {
  let comp: TicketMessageUpdateComponent;
  let fixture: ComponentFixture<TicketMessageUpdateComponent>;
  let activatedRoute: ActivatedRoute;
  let ticketMessageFormService: TicketMessageFormService;
  let ticketMessageService: TicketMessageService;
  let userService: UserService;
  let supportTicketService: SupportTicketService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule, RouterTestingModule.withRoutes([])],
      declarations: [TicketMessageUpdateComponent],
      providers: [
        FormBuilder,
        {
          provide: ActivatedRoute,
          useValue: {
            params: from([{}]),
          },
        },
      ],
    })
      .overrideTemplate(TicketMessageUpdateComponent, '')
      .compileComponents();

    fixture = TestBed.createComponent(TicketMessageUpdateComponent);
    activatedRoute = TestBed.inject(ActivatedRoute);
    ticketMessageFormService = TestBed.inject(TicketMessageFormService);
    ticketMessageService = TestBed.inject(TicketMessageService);
    userService = TestBed.inject(UserService);
    supportTicketService = TestBed.inject(SupportTicketService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('Should call User query and add missing value', () => {
      const ticketMessage: ITicketMessage = { id: 456 };
      const createdBy: IUser = { id: 3464 };
      ticketMessage.createdBy = createdBy;
      const modifiedBy: IUser = { id: 89836 };
      ticketMessage.modifiedBy = modifiedBy;
      const sender: IUser = { id: 78402 };
      ticketMessage.sender = sender;
      const editedByUser: IUser = { id: 45316 };
      ticketMessage.editedByUser = editedByUser;

      const userCollection: IUser[] = [{ id: 85504 }];
      jest.spyOn(userService, 'query').mockReturnValue(of(new HttpResponse({ body: userCollection })));
      const additionalUsers = [createdBy, modifiedBy, sender, editedByUser];
      const expectedCollection: IUser[] = [...additionalUsers, ...userCollection];
      jest.spyOn(userService, 'addUserToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ ticketMessage });
      comp.ngOnInit();

      expect(userService.query).toHaveBeenCalled();
      expect(userService.addUserToCollectionIfMissing).toHaveBeenCalledWith(
        userCollection,
        ...additionalUsers.map(expect.objectContaining)
      );
      expect(comp.usersSharedCollection).toEqual(expectedCollection);
    });

    it('Should call SupportTicket query and add missing value', () => {
      const ticketMessage: ITicketMessage = { id: 456 };
      const ticket: ISupportTicket = { id: 29880 };
      ticketMessage.ticket = ticket;

      const supportTicketCollection: ISupportTicket[] = [{ id: 65215 }];
      jest.spyOn(supportTicketService, 'query').mockReturnValue(of(new HttpResponse({ body: supportTicketCollection })));
      const additionalSupportTickets = [ticket];
      const expectedCollection: ISupportTicket[] = [...additionalSupportTickets, ...supportTicketCollection];
      jest.spyOn(supportTicketService, 'addSupportTicketToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ ticketMessage });
      comp.ngOnInit();

      expect(supportTicketService.query).toHaveBeenCalled();
      expect(supportTicketService.addSupportTicketToCollectionIfMissing).toHaveBeenCalledWith(
        supportTicketCollection,
        ...additionalSupportTickets.map(expect.objectContaining)
      );
      expect(comp.supportTicketsSharedCollection).toEqual(expectedCollection);
    });

    it('Should update editForm', () => {
      const ticketMessage: ITicketMessage = { id: 456 };
      const createdBy: IUser = { id: 13592 };
      ticketMessage.createdBy = createdBy;
      const modifiedBy: IUser = { id: 35583 };
      ticketMessage.modifiedBy = modifiedBy;
      const sender: IUser = { id: 32317 };
      ticketMessage.sender = sender;
      const editedByUser: IUser = { id: 25690 };
      ticketMessage.editedByUser = editedByUser;
      const ticket: ISupportTicket = { id: 51285 };
      ticketMessage.ticket = ticket;

      activatedRoute.data = of({ ticketMessage });
      comp.ngOnInit();

      expect(comp.usersSharedCollection).toContain(createdBy);
      expect(comp.usersSharedCollection).toContain(modifiedBy);
      expect(comp.usersSharedCollection).toContain(sender);
      expect(comp.usersSharedCollection).toContain(editedByUser);
      expect(comp.supportTicketsSharedCollection).toContain(ticket);
      expect(comp.ticketMessage).toEqual(ticketMessage);
    });
  });

  describe('save', () => {
    it('Should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<ITicketMessage>>();
      const ticketMessage = { id: 123 };
      jest.spyOn(ticketMessageFormService, 'getTicketMessage').mockReturnValue(ticketMessage);
      jest.spyOn(ticketMessageService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ ticketMessage });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: ticketMessage }));
      saveSubject.complete();

      // THEN
      expect(ticketMessageFormService.getTicketMessage).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(ticketMessageService.update).toHaveBeenCalledWith(expect.objectContaining(ticketMessage));
      expect(comp.isSaving).toEqual(false);
    });

    it('Should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<ITicketMessage>>();
      const ticketMessage = { id: 123 };
      jest.spyOn(ticketMessageFormService, 'getTicketMessage').mockReturnValue({ id: null });
      jest.spyOn(ticketMessageService, 'create').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ ticketMessage: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: ticketMessage }));
      saveSubject.complete();

      // THEN
      expect(ticketMessageFormService.getTicketMessage).toHaveBeenCalled();
      expect(ticketMessageService.create).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('Should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<ITicketMessage>>();
      const ticketMessage = { id: 123 };
      jest.spyOn(ticketMessageService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ ticketMessage });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(ticketMessageService.update).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).not.toHaveBeenCalled();
    });
  });

  describe('Compare relationships', () => {
    describe('compareUser', () => {
      it('Should forward to userService', () => {
        const entity = { id: 123 };
        const entity2 = { id: 456 };
        jest.spyOn(userService, 'compareUser');
        comp.compareUser(entity, entity2);
        expect(userService.compareUser).toHaveBeenCalledWith(entity, entity2);
      });
    });

    describe('compareSupportTicket', () => {
      it('Should forward to supportTicketService', () => {
        const entity = { id: 123 };
        const entity2 = { id: 456 };
        jest.spyOn(supportTicketService, 'compareSupportTicket');
        comp.compareSupportTicket(entity, entity2);
        expect(supportTicketService.compareSupportTicket).toHaveBeenCalledWith(entity, entity2);
      });
    });
  });
});
