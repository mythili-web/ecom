import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpResponse } from '@angular/common/http';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { FormBuilder } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { RouterTestingModule } from '@angular/router/testing';
import { of, Subject, from } from 'rxjs';

import { TicketEscalationFormService } from './ticket-escalation-form.service';
import { TicketEscalationService } from '../service/ticket-escalation.service';
import { ITicketEscalation } from '../ticket-escalation.model';

import { IUser } from 'app/entities/user/user.model';
import { UserService } from 'app/entities/user/user.service';
import { ISupportTicket } from 'app/entities/support-ticket/support-ticket.model';
import { SupportTicketService } from 'app/entities/support-ticket/service/support-ticket.service';

import { TicketEscalationUpdateComponent } from './ticket-escalation-update.component';

describe('TicketEscalation Management Update Component', () => {
  let comp: TicketEscalationUpdateComponent;
  let fixture: ComponentFixture<TicketEscalationUpdateComponent>;
  let activatedRoute: ActivatedRoute;
  let ticketEscalationFormService: TicketEscalationFormService;
  let ticketEscalationService: TicketEscalationService;
  let userService: UserService;
  let supportTicketService: SupportTicketService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule, RouterTestingModule.withRoutes([])],
      declarations: [TicketEscalationUpdateComponent],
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
      .overrideTemplate(TicketEscalationUpdateComponent, '')
      .compileComponents();

    fixture = TestBed.createComponent(TicketEscalationUpdateComponent);
    activatedRoute = TestBed.inject(ActivatedRoute);
    ticketEscalationFormService = TestBed.inject(TicketEscalationFormService);
    ticketEscalationService = TestBed.inject(TicketEscalationService);
    userService = TestBed.inject(UserService);
    supportTicketService = TestBed.inject(SupportTicketService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('Should call User query and add missing value', () => {
      const ticketEscalation: ITicketEscalation = { id: 456 };
      const createdBy: IUser = { id: 77776 };
      ticketEscalation.createdBy = createdBy;
      const modifiedBy: IUser = { id: 81293 };
      ticketEscalation.modifiedBy = modifiedBy;
      const escalatedByUser: IUser = { id: 5070 };
      ticketEscalation.escalatedByUser = escalatedByUser;
      const acknowledgedByUser: IUser = { id: 31941 };
      ticketEscalation.acknowledgedByUser = acknowledgedByUser;

      const userCollection: IUser[] = [{ id: 44589 }];
      jest.spyOn(userService, 'query').mockReturnValue(of(new HttpResponse({ body: userCollection })));
      const additionalUsers = [createdBy, modifiedBy, escalatedByUser, acknowledgedByUser];
      const expectedCollection: IUser[] = [...additionalUsers, ...userCollection];
      jest.spyOn(userService, 'addUserToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ ticketEscalation });
      comp.ngOnInit();

      expect(userService.query).toHaveBeenCalled();
      expect(userService.addUserToCollectionIfMissing).toHaveBeenCalledWith(
        userCollection,
        ...additionalUsers.map(expect.objectContaining)
      );
      expect(comp.usersSharedCollection).toEqual(expectedCollection);
    });

    it('Should call SupportTicket query and add missing value', () => {
      const ticketEscalation: ITicketEscalation = { id: 456 };
      const ticket: ISupportTicket = { id: 95300 };
      ticketEscalation.ticket = ticket;

      const supportTicketCollection: ISupportTicket[] = [{ id: 33258 }];
      jest.spyOn(supportTicketService, 'query').mockReturnValue(of(new HttpResponse({ body: supportTicketCollection })));
      const additionalSupportTickets = [ticket];
      const expectedCollection: ISupportTicket[] = [...additionalSupportTickets, ...supportTicketCollection];
      jest.spyOn(supportTicketService, 'addSupportTicketToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ ticketEscalation });
      comp.ngOnInit();

      expect(supportTicketService.query).toHaveBeenCalled();
      expect(supportTicketService.addSupportTicketToCollectionIfMissing).toHaveBeenCalledWith(
        supportTicketCollection,
        ...additionalSupportTickets.map(expect.objectContaining)
      );
      expect(comp.supportTicketsSharedCollection).toEqual(expectedCollection);
    });

    it('Should update editForm', () => {
      const ticketEscalation: ITicketEscalation = { id: 456 };
      const createdBy: IUser = { id: 54272 };
      ticketEscalation.createdBy = createdBy;
      const modifiedBy: IUser = { id: 56333 };
      ticketEscalation.modifiedBy = modifiedBy;
      const escalatedByUser: IUser = { id: 84212 };
      ticketEscalation.escalatedByUser = escalatedByUser;
      const acknowledgedByUser: IUser = { id: 73415 };
      ticketEscalation.acknowledgedByUser = acknowledgedByUser;
      const ticket: ISupportTicket = { id: 20205 };
      ticketEscalation.ticket = ticket;

      activatedRoute.data = of({ ticketEscalation });
      comp.ngOnInit();

      expect(comp.usersSharedCollection).toContain(createdBy);
      expect(comp.usersSharedCollection).toContain(modifiedBy);
      expect(comp.usersSharedCollection).toContain(escalatedByUser);
      expect(comp.usersSharedCollection).toContain(acknowledgedByUser);
      expect(comp.supportTicketsSharedCollection).toContain(ticket);
      expect(comp.ticketEscalation).toEqual(ticketEscalation);
    });
  });

  describe('save', () => {
    it('Should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<ITicketEscalation>>();
      const ticketEscalation = { id: 123 };
      jest.spyOn(ticketEscalationFormService, 'getTicketEscalation').mockReturnValue(ticketEscalation);
      jest.spyOn(ticketEscalationService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ ticketEscalation });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: ticketEscalation }));
      saveSubject.complete();

      // THEN
      expect(ticketEscalationFormService.getTicketEscalation).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(ticketEscalationService.update).toHaveBeenCalledWith(expect.objectContaining(ticketEscalation));
      expect(comp.isSaving).toEqual(false);
    });

    it('Should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<ITicketEscalation>>();
      const ticketEscalation = { id: 123 };
      jest.spyOn(ticketEscalationFormService, 'getTicketEscalation').mockReturnValue({ id: null });
      jest.spyOn(ticketEscalationService, 'create').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ ticketEscalation: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: ticketEscalation }));
      saveSubject.complete();

      // THEN
      expect(ticketEscalationFormService.getTicketEscalation).toHaveBeenCalled();
      expect(ticketEscalationService.create).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('Should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<ITicketEscalation>>();
      const ticketEscalation = { id: 123 };
      jest.spyOn(ticketEscalationService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ ticketEscalation });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(ticketEscalationService.update).toHaveBeenCalled();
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
