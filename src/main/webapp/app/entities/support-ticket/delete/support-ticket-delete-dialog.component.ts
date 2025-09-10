import { Component } from '@angular/core';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';

import { ISupportTicket } from '../support-ticket.model';
import { SupportTicketService } from '../service/support-ticket.service';
import { ITEM_DELETED_EVENT } from 'app/config/navigation.constants';

@Component({
  templateUrl: './support-ticket-delete-dialog.component.html',
})
export class SupportTicketDeleteDialogComponent {
  supportTicket?: ISupportTicket;

  constructor(protected supportTicketService: SupportTicketService, protected activeModal: NgbActiveModal) {}

  cancel(): void {
    this.activeModal.dismiss();
  }

  confirmDelete(id: number): void {
    this.supportTicketService.delete(id).subscribe(() => {
      this.activeModal.close(ITEM_DELETED_EVENT);
    });
  }
}
