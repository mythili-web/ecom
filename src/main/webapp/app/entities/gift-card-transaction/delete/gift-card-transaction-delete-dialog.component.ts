import { Component } from '@angular/core';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';

import { IGiftCardTransaction } from '../gift-card-transaction.model';
import { GiftCardTransactionService } from '../service/gift-card-transaction.service';
import { ITEM_DELETED_EVENT } from 'app/config/navigation.constants';

@Component({
  templateUrl: './gift-card-transaction-delete-dialog.component.html',
})
export class GiftCardTransactionDeleteDialogComponent {
  giftCardTransaction?: IGiftCardTransaction;

  constructor(protected giftCardTransactionService: GiftCardTransactionService, protected activeModal: NgbActiveModal) {}

  cancel(): void {
    this.activeModal.dismiss();
  }

  confirmDelete(id: number): void {
    this.giftCardTransactionService.delete(id).subscribe(() => {
      this.activeModal.close(ITEM_DELETED_EVENT);
    });
  }
}
