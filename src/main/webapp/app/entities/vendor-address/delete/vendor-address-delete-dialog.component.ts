import { Component } from '@angular/core';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';

import { IVendorAddress } from '../vendor-address.model';
import { VendorAddressService } from '../service/vendor-address.service';
import { ITEM_DELETED_EVENT } from 'app/config/navigation.constants';

@Component({
  templateUrl: './vendor-address-delete-dialog.component.html',
})
export class VendorAddressDeleteDialogComponent {
  vendorAddress?: IVendorAddress;

  constructor(protected vendorAddressService: VendorAddressService, protected activeModal: NgbActiveModal) {}

  cancel(): void {
    this.activeModal.dismiss();
  }

  confirmDelete(id: number): void {
    this.vendorAddressService.delete(id).subscribe(() => {
      this.activeModal.close(ITEM_DELETED_EVENT);
    });
  }
}
