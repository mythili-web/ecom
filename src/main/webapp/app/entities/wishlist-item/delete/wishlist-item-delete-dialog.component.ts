import { Component } from '@angular/core';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';

import { IWishlistItem } from '../wishlist-item.model';
import { WishlistItemService } from '../service/wishlist-item.service';
import { ITEM_DELETED_EVENT } from 'app/config/navigation.constants';

@Component({
  templateUrl: './wishlist-item-delete-dialog.component.html',
})
export class WishlistItemDeleteDialogComponent {
  wishlistItem?: IWishlistItem;

  constructor(protected wishlistItemService: WishlistItemService, protected activeModal: NgbActiveModal) {}

  cancel(): void {
    this.activeModal.dismiss();
  }

  confirmDelete(id: number): void {
    this.wishlistItemService.delete(id).subscribe(() => {
      this.activeModal.close(ITEM_DELETED_EVENT);
    });
  }
}
