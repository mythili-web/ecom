import { Component } from '@angular/core';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';

import { IRegionalPaymentMethod } from '../regional-payment-method.model';
import { RegionalPaymentMethodService } from '../service/regional-payment-method.service';
import { ITEM_DELETED_EVENT } from 'app/config/navigation.constants';

@Component({
  templateUrl: './regional-payment-method-delete-dialog.component.html',
})
export class RegionalPaymentMethodDeleteDialogComponent {
  regionalPaymentMethod?: IRegionalPaymentMethod;

  constructor(protected regionalPaymentMethodService: RegionalPaymentMethodService, protected activeModal: NgbActiveModal) {}

  cancel(): void {
    this.activeModal.dismiss();
  }

  confirmDelete(id: number): void {
    this.regionalPaymentMethodService.delete(id).subscribe(() => {
      this.activeModal.close(ITEM_DELETED_EVENT);
    });
  }
}
