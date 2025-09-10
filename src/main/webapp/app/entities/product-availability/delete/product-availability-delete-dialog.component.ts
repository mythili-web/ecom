import { Component } from '@angular/core';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';

import { IProductAvailability } from '../product-availability.model';
import { ProductAvailabilityService } from '../service/product-availability.service';
import { ITEM_DELETED_EVENT } from 'app/config/navigation.constants';

@Component({
  templateUrl: './product-availability-delete-dialog.component.html',
})
export class ProductAvailabilityDeleteDialogComponent {
  productAvailability?: IProductAvailability;

  constructor(protected productAvailabilityService: ProductAvailabilityService, protected activeModal: NgbActiveModal) {}

  cancel(): void {
    this.activeModal.dismiss();
  }

  confirmDelete(id: number): void {
    this.productAvailabilityService.delete(id).subscribe(() => {
      this.activeModal.close(ITEM_DELETED_EVENT);
    });
  }
}
