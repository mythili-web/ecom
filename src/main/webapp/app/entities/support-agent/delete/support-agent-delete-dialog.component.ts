import { Component } from '@angular/core';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';

import { ISupportAgent } from '../support-agent.model';
import { SupportAgentService } from '../service/support-agent.service';
import { ITEM_DELETED_EVENT } from 'app/config/navigation.constants';

@Component({
  templateUrl: './support-agent-delete-dialog.component.html',
})
export class SupportAgentDeleteDialogComponent {
  supportAgent?: ISupportAgent;

  constructor(protected supportAgentService: SupportAgentService, protected activeModal: NgbActiveModal) {}

  cancel(): void {
    this.activeModal.dismiss();
  }

  confirmDelete(id: number): void {
    this.supportAgentService.delete(id).subscribe(() => {
      this.activeModal.close(ITEM_DELETED_EVENT);
    });
  }
}
