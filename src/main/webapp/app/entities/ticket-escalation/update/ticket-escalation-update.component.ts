import { Component, OnInit } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRoute } from '@angular/router';
import { Observable } from 'rxjs';
import { finalize, map } from 'rxjs/operators';

import { TicketEscalationFormService, TicketEscalationFormGroup } from './ticket-escalation-form.service';
import { ITicketEscalation } from '../ticket-escalation.model';
import { TicketEscalationService } from '../service/ticket-escalation.service';
import { IUser } from 'app/entities/user/user.model';
import { UserService } from 'app/entities/user/user.service';
import { ISupportTicket } from 'app/entities/support-ticket/support-ticket.model';
import { SupportTicketService } from 'app/entities/support-ticket/service/support-ticket.service';
import { EscalationReason } from 'app/entities/enumerations/escalation-reason.model';
import { TicketPriority } from 'app/entities/enumerations/ticket-priority.model';

@Component({
  selector: 'sys-ticket-escalation-update',
  templateUrl: './ticket-escalation-update.component.html',
})
export class TicketEscalationUpdateComponent implements OnInit {
  isSaving = false;
  ticketEscalation: ITicketEscalation | null = null;
  escalationReasonValues = Object.keys(EscalationReason);
  ticketPriorityValues = Object.keys(TicketPriority);

  usersSharedCollection: IUser[] = [];
  supportTicketsSharedCollection: ISupportTicket[] = [];

  editForm: TicketEscalationFormGroup = this.ticketEscalationFormService.createTicketEscalationFormGroup();

  constructor(
    protected ticketEscalationService: TicketEscalationService,
    protected ticketEscalationFormService: TicketEscalationFormService,
    protected userService: UserService,
    protected supportTicketService: SupportTicketService,
    protected activatedRoute: ActivatedRoute
  ) {}

  compareUser = (o1: IUser | null, o2: IUser | null): boolean => this.userService.compareUser(o1, o2);

  compareSupportTicket = (o1: ISupportTicket | null, o2: ISupportTicket | null): boolean =>
    this.supportTicketService.compareSupportTicket(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ ticketEscalation }) => {
      this.ticketEscalation = ticketEscalation;
      if (ticketEscalation) {
        this.updateForm(ticketEscalation);
      }

      this.loadRelationshipsOptions();
    });
  }

  previousState(): void {
    window.history.back();
  }

  save(): void {
    this.isSaving = true;
    const ticketEscalation = this.ticketEscalationFormService.getTicketEscalation(this.editForm);
    if (ticketEscalation.id !== null) {
      this.subscribeToSaveResponse(this.ticketEscalationService.update(ticketEscalation));
    } else {
      this.subscribeToSaveResponse(this.ticketEscalationService.create(ticketEscalation));
    }
  }

  protected subscribeToSaveResponse(result: Observable<HttpResponse<ITicketEscalation>>): void {
    result.pipe(finalize(() => this.onSaveFinalize())).subscribe({
      next: () => this.onSaveSuccess(),
      error: () => this.onSaveError(),
    });
  }

  protected onSaveSuccess(): void {
    this.previousState();
  }

  protected onSaveError(): void {
    // Api for inheritance.
  }

  protected onSaveFinalize(): void {
    this.isSaving = false;
  }

  protected updateForm(ticketEscalation: ITicketEscalation): void {
    this.ticketEscalation = ticketEscalation;
    this.ticketEscalationFormService.resetForm(this.editForm, ticketEscalation);

    this.usersSharedCollection = this.userService.addUserToCollectionIfMissing<IUser>(
      this.usersSharedCollection,
      ticketEscalation.createdBy,
      ticketEscalation.modifiedBy,
      ticketEscalation.escalatedByUser,
      ticketEscalation.acknowledgedByUser
    );
    this.supportTicketsSharedCollection = this.supportTicketService.addSupportTicketToCollectionIfMissing<ISupportTicket>(
      this.supportTicketsSharedCollection,
      ticketEscalation.ticket
    );
  }

  protected loadRelationshipsOptions(): void {
    this.userService
      .query()
      .pipe(map((res: HttpResponse<IUser[]>) => res.body ?? []))
      .pipe(
        map((users: IUser[]) =>
          this.userService.addUserToCollectionIfMissing<IUser>(
            users,
            this.ticketEscalation?.createdBy,
            this.ticketEscalation?.modifiedBy,
            this.ticketEscalation?.escalatedByUser,
            this.ticketEscalation?.acknowledgedByUser
          )
        )
      )
      .subscribe((users: IUser[]) => (this.usersSharedCollection = users));

    this.supportTicketService
      .query()
      .pipe(map((res: HttpResponse<ISupportTicket[]>) => res.body ?? []))
      .pipe(
        map((supportTickets: ISupportTicket[]) =>
          this.supportTicketService.addSupportTicketToCollectionIfMissing<ISupportTicket>(supportTickets, this.ticketEscalation?.ticket)
        )
      )
      .subscribe((supportTickets: ISupportTicket[]) => (this.supportTicketsSharedCollection = supportTickets));
  }
}
