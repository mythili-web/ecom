import { Component } from '@angular/core';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';

import { ISecurityLevel } from '../security-level.model';
import { SecurityLevelService } from '../service/security-level.service';
import { ITEM_DELETED_EVENT } from 'app/config/navigation.constants';

@Component({
  templateUrl: './security-level-delete-dialog.component.html',
})
export class SecurityLevelDeleteDialogComponent {
  securityLevel?: ISecurityLevel;

  constructor(protected securityLevelService: SecurityLevelService, protected activeModal: NgbActiveModal) {}

  cancel(): void {
    this.activeModal.dismiss();
  }

  confirmDelete(id: number): void {
    this.securityLevelService.delete(id).subscribe(() => {
      this.activeModal.close(ITEM_DELETED_EVENT);
    });
  }
}
