import { Component } from '@angular/core';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';

import { IReturnOrderItem } from '../return-order-item.model';
import { ReturnOrderItemService } from '../service/return-order-item.service';
import { ITEM_DELETED_EVENT } from 'app/config/navigation.constants';

@Component({
  templateUrl: './return-order-item-delete-dialog.component.html',
})
export class ReturnOrderItemDeleteDialogComponent {
  returnOrderItem?: IReturnOrderItem;

  constructor(protected returnOrderItemService: ReturnOrderItemService, protected activeModal: NgbActiveModal) {}

  cancel(): void {
    this.activeModal.dismiss();
  }

  confirmDelete(id: number): void {
    this.returnOrderItemService.delete(id).subscribe(() => {
      this.activeModal.close(ITEM_DELETED_EVENT);
    });
  }
}
