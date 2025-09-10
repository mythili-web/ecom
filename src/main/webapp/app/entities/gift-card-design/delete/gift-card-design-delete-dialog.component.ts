import { Component } from '@angular/core';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';

import { IGiftCardDesign } from '../gift-card-design.model';
import { GiftCardDesignService } from '../service/gift-card-design.service';
import { ITEM_DELETED_EVENT } from 'app/config/navigation.constants';

@Component({
  templateUrl: './gift-card-design-delete-dialog.component.html',
})
export class GiftCardDesignDeleteDialogComponent {
  giftCardDesign?: IGiftCardDesign;

  constructor(protected giftCardDesignService: GiftCardDesignService, protected activeModal: NgbActiveModal) {}

  cancel(): void {
    this.activeModal.dismiss();
  }

  confirmDelete(id: number): void {
    this.giftCardDesignService.delete(id).subscribe(() => {
      this.activeModal.close(ITEM_DELETED_EVENT);
    });
  }
}
