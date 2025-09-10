import { Component } from '@angular/core';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';

import { IDeliveryAttempt } from '../delivery-attempt.model';
import { DeliveryAttemptService } from '../service/delivery-attempt.service';
import { ITEM_DELETED_EVENT } from 'app/config/navigation.constants';

@Component({
  templateUrl: './delivery-attempt-delete-dialog.component.html',
})
export class DeliveryAttemptDeleteDialogComponent {
  deliveryAttempt?: IDeliveryAttempt;

  constructor(protected deliveryAttemptService: DeliveryAttemptService, protected activeModal: NgbActiveModal) {}

  cancel(): void {
    this.activeModal.dismiss();
  }

  confirmDelete(id: number): void {
    this.deliveryAttemptService.delete(id).subscribe(() => {
      this.activeModal.close(ITEM_DELETED_EVENT);
    });
  }
}
