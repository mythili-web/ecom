import { Component } from '@angular/core';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';

import { IProductMedia } from '../product-media.model';
import { ProductMediaService } from '../service/product-media.service';
import { ITEM_DELETED_EVENT } from 'app/config/navigation.constants';

@Component({
  templateUrl: './product-media-delete-dialog.component.html',
})
export class ProductMediaDeleteDialogComponent {
  productMedia?: IProductMedia;

  constructor(protected productMediaService: ProductMediaService, protected activeModal: NgbActiveModal) {}

  cancel(): void {
    this.activeModal.dismiss();
  }

  confirmDelete(id: number): void {
    this.productMediaService.delete(id).subscribe(() => {
      this.activeModal.close(ITEM_DELETED_EVENT);
    });
  }
}
