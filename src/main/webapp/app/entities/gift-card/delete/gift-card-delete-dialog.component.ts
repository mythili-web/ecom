import { Component } from '@angular/core';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';

import { IGiftCard } from '../gift-card.model';
import { GiftCardService } from '../service/gift-card.service';
import { ITEM_DELETED_EVENT } from 'app/config/navigation.constants';

@Component({
  templateUrl: './gift-card-delete-dialog.component.html',
})
export class GiftCardDeleteDialogComponent {
  giftCard?: IGiftCard;

  constructor(protected giftCardService: GiftCardService, protected activeModal: NgbActiveModal) {}

  cancel(): void {
    this.activeModal.dismiss();
  }

  confirmDelete(id: number): void {
    this.giftCardService.delete(id).subscribe(() => {
      this.activeModal.close(ITEM_DELETED_EVENT);
    });
  }
}
