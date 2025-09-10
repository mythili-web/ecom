import { Component } from '@angular/core';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';

import { IPaymentMethodType } from '../payment-method-type.model';
import { PaymentMethodTypeService } from '../service/payment-method-type.service';
import { ITEM_DELETED_EVENT } from 'app/config/navigation.constants';

@Component({
  templateUrl: './payment-method-type-delete-dialog.component.html',
})
export class PaymentMethodTypeDeleteDialogComponent {
  paymentMethodType?: IPaymentMethodType;

  constructor(protected paymentMethodTypeService: PaymentMethodTypeService, protected activeModal: NgbActiveModal) {}

  cancel(): void {
    this.activeModal.dismiss();
  }

  confirmDelete(id: number): void {
    this.paymentMethodTypeService.delete(id).subscribe(() => {
      this.activeModal.close(ITEM_DELETED_EVENT);
    });
  }
}
