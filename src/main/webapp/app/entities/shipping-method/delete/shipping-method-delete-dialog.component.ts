import { Component } from '@angular/core';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';

import { IShippingMethod } from '../shipping-method.model';
import { ShippingMethodService } from '../service/shipping-method.service';
import { ITEM_DELETED_EVENT } from 'app/config/navigation.constants';

@Component({
  templateUrl: './shipping-method-delete-dialog.component.html',
})
export class ShippingMethodDeleteDialogComponent {
  shippingMethod?: IShippingMethod;

  constructor(protected shippingMethodService: ShippingMethodService, protected activeModal: NgbActiveModal) {}

  cancel(): void {
    this.activeModal.dismiss();
  }

  confirmDelete(id: number): void {
    this.shippingMethodService.delete(id).subscribe(() => {
      this.activeModal.close(ITEM_DELETED_EVENT);
    });
  }
}
