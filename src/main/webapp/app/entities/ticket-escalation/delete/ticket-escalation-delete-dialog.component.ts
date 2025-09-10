import { Component } from '@angular/core';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';

import { ITicketEscalation } from '../ticket-escalation.model';
import { TicketEscalationService } from '../service/ticket-escalation.service';
import { ITEM_DELETED_EVENT } from 'app/config/navigation.constants';

@Component({
  templateUrl: './ticket-escalation-delete-dialog.component.html',
})
export class TicketEscalationDeleteDialogComponent {
  ticketEscalation?: ITicketEscalation;

  constructor(protected ticketEscalationService: TicketEscalationService, protected activeModal: NgbActiveModal) {}

  cancel(): void {
    this.activeModal.dismiss();
  }

  confirmDelete(id: number): void {
    this.ticketEscalationService.delete(id).subscribe(() => {
      this.activeModal.close(ITEM_DELETED_EVENT);
    });
  }
}
