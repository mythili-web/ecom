import { Component } from '@angular/core';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';

import { IAuthenticationLog } from '../authentication-log.model';
import { AuthenticationLogService } from '../service/authentication-log.service';
import { ITEM_DELETED_EVENT } from 'app/config/navigation.constants';

@Component({
  templateUrl: './authentication-log-delete-dialog.component.html',
})
export class AuthenticationLogDeleteDialogComponent {
  authenticationLog?: IAuthenticationLog;

  constructor(protected authenticationLogService: AuthenticationLogService, protected activeModal: NgbActiveModal) {}

  cancel(): void {
    this.activeModal.dismiss();
  }

  confirmDelete(id: number): void {
    this.authenticationLogService.delete(id).subscribe(() => {
      this.activeModal.close(ITEM_DELETED_EVENT);
    });
  }
}
