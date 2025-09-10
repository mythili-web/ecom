import { Component } from '@angular/core';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';

import { ITicketMessage } from '../ticket-message.model';
import { TicketMessageService } from '../service/ticket-message.service';
import { ITEM_DELETED_EVENT } from 'app/config/navigation.constants';

@Component({
  templateUrl: './ticket-message-delete-dialog.component.html',
})
export class TicketMessageDeleteDialogComponent {
  ticketMessage?: ITicketMessage;

  constructor(protected ticketMessageService: TicketMessageService, protected activeModal: NgbActiveModal) {}

  cancel(): void {
    this.activeModal.dismiss();
  }

  confirmDelete(id: number): void {
    this.ticketMessageService.delete(id).subscribe(() => {
      this.activeModal.close(ITEM_DELETED_EVENT);
    });
  }
}
