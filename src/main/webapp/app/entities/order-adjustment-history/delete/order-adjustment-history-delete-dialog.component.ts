import { Component } from '@angular/core';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';

import { IOrderAdjustmentHistory } from '../order-adjustment-history.model';
import { OrderAdjustmentHistoryService } from '../service/order-adjustment-history.service';
import { ITEM_DELETED_EVENT } from 'app/config/navigation.constants';

@Component({
  templateUrl: './order-adjustment-history-delete-dialog.component.html',
})
export class OrderAdjustmentHistoryDeleteDialogComponent {
  orderAdjustmentHistory?: IOrderAdjustmentHistory;

  constructor(protected orderAdjustmentHistoryService: OrderAdjustmentHistoryService, protected activeModal: NgbActiveModal) {}

  cancel(): void {
    this.activeModal.dismiss();
  }

  confirmDelete(id: number): void {
    this.orderAdjustmentHistoryService.delete(id).subscribe(() => {
      this.activeModal.close(ITEM_DELETED_EVENT);
    });
  }
}
