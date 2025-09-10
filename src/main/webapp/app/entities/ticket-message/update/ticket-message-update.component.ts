import { Component, OnInit } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRoute } from '@angular/router';
import { Observable } from 'rxjs';
import { finalize, map } from 'rxjs/operators';

import { TicketMessageFormService, TicketMessageFormGroup } from './ticket-message-form.service';
import { ITicketMessage } from '../ticket-message.model';
import { TicketMessageService } from '../service/ticket-message.service';
import { IUser } from 'app/entities/user/user.model';
import { UserService } from 'app/entities/user/user.service';
import { ISupportTicket } from 'app/entities/support-ticket/support-ticket.model';
import { SupportTicketService } from 'app/entities/support-ticket/service/support-ticket.service';
import { MessageType } from 'app/entities/enumerations/message-type.model';
import { SenderType } from 'app/entities/enumerations/sender-type.model';

@Component({
  selector: 'sys-ticket-message-update',
  templateUrl: './ticket-message-update.component.html',
})
export class TicketMessageUpdateComponent implements OnInit {
  isSaving = false;
  ticketMessage: ITicketMessage | null = null;
  messageTypeValues = Object.keys(MessageType);
  senderTypeValues = Object.keys(SenderType);

  usersSharedCollection: IUser[] = [];
  supportTicketsSharedCollection: ISupportTicket[] = [];

  editForm: TicketMessageFormGroup = this.ticketMessageFormService.createTicketMessageFormGroup();

  constructor(
    protected ticketMessageService: TicketMessageService,
    protected ticketMessageFormService: TicketMessageFormService,
    protected userService: UserService,
    protected supportTicketService: SupportTicketService,
    protected activatedRoute: ActivatedRoute
  ) {}

  compareUser = (o1: IUser | null, o2: IUser | null): boolean => this.userService.compareUser(o1, o2);

  compareSupportTicket = (o1: ISupportTicket | null, o2: ISupportTicket | null): boolean =>
    this.supportTicketService.compareSupportTicket(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ ticketMessage }) => {
      this.ticketMessage = ticketMessage;
      if (ticketMessage) {
        this.updateForm(ticketMessage);
      }

      this.loadRelationshipsOptions();
    });
  }

  previousState(): void {
    window.history.back();
  }

  save(): void {
    this.isSaving = true;
    const ticketMessage = this.ticketMessageFormService.getTicketMessage(this.editForm);
    if (ticketMessage.id !== null) {
      this.subscribeToSaveResponse(this.ticketMessageService.update(ticketMessage));
    } else {
      this.subscribeToSaveResponse(this.ticketMessageService.create(ticketMessage));
    }
  }

  protected subscribeToSaveResponse(result: Observable<HttpResponse<ITicketMessage>>): void {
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

  protected updateForm(ticketMessage: ITicketMessage): void {
    this.ticketMessage = ticketMessage;
    this.ticketMessageFormService.resetForm(this.editForm, ticketMessage);

    this.usersSharedCollection = this.userService.addUserToCollectionIfMissing<IUser>(
      this.usersSharedCollection,
      ticketMessage.createdBy,
      ticketMessage.modifiedBy,
      ticketMessage.sender,
      ticketMessage.editedByUser
    );
    this.supportTicketsSharedCollection = this.supportTicketService.addSupportTicketToCollectionIfMissing<ISupportTicket>(
      this.supportTicketsSharedCollection,
      ticketMessage.ticket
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
            this.ticketMessage?.createdBy,
            this.ticketMessage?.modifiedBy,
            this.ticketMessage?.sender,
            this.ticketMessage?.editedByUser
          )
        )
      )
      .subscribe((users: IUser[]) => (this.usersSharedCollection = users));

    this.supportTicketService
      .query()
      .pipe(map((res: HttpResponse<ISupportTicket[]>) => res.body ?? []))
      .pipe(
        map((supportTickets: ISupportTicket[]) =>
          this.supportTicketService.addSupportTicketToCollectionIfMissing<ISupportTicket>(supportTickets, this.ticketMessage?.ticket)
        )
      )
      .subscribe((supportTickets: ISupportTicket[]) => (this.supportTicketsSharedCollection = supportTickets));
  }
}
