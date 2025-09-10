import { Component } from '@angular/core';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';

import { IReturnOrder } from '../return-order.model';
import { ReturnOrderService } from '../service/return-order.service';
import { ITEM_DELETED_EVENT } from 'app/config/navigation.constants';

@Component({
  templateUrl: './return-order-delete-dialog.component.html',
})
export class ReturnOrderDeleteDialogComponent {
  returnOrder?: IReturnOrder;

  constructor(protected returnOrderService: ReturnOrderService, protected activeModal: NgbActiveModal) {}

  cancel(): void {
    this.activeModal.dismiss();
  }

  confirmDelete(id: number): void {
    this.returnOrderService.delete(id).subscribe(() => {
      this.activeModal.close(ITEM_DELETED_EVENT);
    });
  }
}
