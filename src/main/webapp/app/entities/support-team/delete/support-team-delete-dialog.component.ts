import { Component } from '@angular/core';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';

import { ISupportTeam } from '../support-team.model';
import { SupportTeamService } from '../service/support-team.service';
import { ITEM_DELETED_EVENT } from 'app/config/navigation.constants';

@Component({
  templateUrl: './support-team-delete-dialog.component.html',
})
export class SupportTeamDeleteDialogComponent {
  supportTeam?: ISupportTeam;

  constructor(protected supportTeamService: SupportTeamService, protected activeModal: NgbActiveModal) {}

  cancel(): void {
    this.activeModal.dismiss();
  }

  confirmDelete(id: number): void {
    this.supportTeamService.delete(id).subscribe(() => {
      this.activeModal.close(ITEM_DELETED_EVENT);
    });
  }
}
