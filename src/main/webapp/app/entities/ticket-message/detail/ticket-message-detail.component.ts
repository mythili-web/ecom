import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';

import { ITicketMessage } from '../ticket-message.model';

@Component({
  selector: 'sys-ticket-message-detail',
  templateUrl: './ticket-message-detail.component.html',
})
export class TicketMessageDetailComponent implements OnInit {
  ticketMessage: ITicketMessage | null = null;

  constructor(protected activatedRoute: ActivatedRoute) {}

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ ticketMessage }) => {
      this.ticketMessage = ticketMessage;
    });
  }

  previousState(): void {
    window.history.back();
  }
}
