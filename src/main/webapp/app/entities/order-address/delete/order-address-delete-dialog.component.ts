import { Component } from '@angular/core';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';

import { IOrderAddress } from '../order-address.model';
import { OrderAddressService } from '../service/order-address.service';
import { ITEM_DELETED_EVENT } from 'app/config/navigation.constants';

@Component({
  templateUrl: './order-address-delete-dialog.component.html',
})
export class OrderAddressDeleteDialogComponent {
  orderAddress?: IOrderAddress;

  constructor(protected orderAddressService: OrderAddressService, protected activeModal: NgbActiveModal) {}

  cancel(): void {
    this.activeModal.dismiss();
  }

  confirmDelete(id: number): void {
    this.orderAddressService.delete(id).subscribe(() => {
      this.activeModal.close(ITEM_DELETED_EVENT);
    });
  }
}
