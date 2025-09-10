import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';

import { ITicketEscalation } from '../ticket-escalation.model';

@Component({
  selector: 'sys-ticket-escalation-detail',
  templateUrl: './ticket-escalation-detail.component.html',
})
export class TicketEscalationDetailComponent implements OnInit {
  ticketEscalation: ITicketEscalation | null = null;

  constructor(protected activatedRoute: ActivatedRoute) {}

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ ticketEscalation }) => {
      this.ticketEscalation = ticketEscalation;
    });
  }

  previousState(): void {
    window.history.back();
  }
}
