import { Component } from '@angular/core';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';

import { IShippingRate } from '../shipping-rate.model';
import { ShippingRateService } from '../service/shipping-rate.service';
import { ITEM_DELETED_EVENT } from 'app/config/navigation.constants';

@Component({
  templateUrl: './shipping-rate-delete-dialog.component.html',
})
export class ShippingRateDeleteDialogComponent {
  shippingRate?: IShippingRate;

  constructor(protected shippingRateService: ShippingRateService, protected activeModal: NgbActiveModal) {}

  cancel(): void {
    this.activeModal.dismiss();
  }

  confirmDelete(id: number): void {
    this.shippingRateService.delete(id).subscribe(() => {
      this.activeModal.close(ITEM_DELETED_EVENT);
    });
  }
}
