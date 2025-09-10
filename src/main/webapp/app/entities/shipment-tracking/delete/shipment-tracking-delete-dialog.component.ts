import { Component } from '@angular/core';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';

import { IShipmentTracking } from '../shipment-tracking.model';
import { ShipmentTrackingService } from '../service/shipment-tracking.service';
import { ITEM_DELETED_EVENT } from 'app/config/navigation.constants';

@Component({
  templateUrl: './shipment-tracking-delete-dialog.component.html',
})
export class ShipmentTrackingDeleteDialogComponent {
  shipmentTracking?: IShipmentTracking;

  constructor(protected shipmentTrackingService: ShipmentTrackingService, protected activeModal: NgbActiveModal) {}

  cancel(): void {
    this.activeModal.dismiss();
  }

  confirmDelete(id: number): void {
    this.shipmentTrackingService.delete(id).subscribe(() => {
      this.activeModal.close(ITEM_DELETED_EVENT);
    });
  }
}
