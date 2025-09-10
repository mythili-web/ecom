import { Component } from '@angular/core';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';

import { IProductMediaVariant } from '../product-media-variant.model';
import { ProductMediaVariantService } from '../service/product-media-variant.service';
import { ITEM_DELETED_EVENT } from 'app/config/navigation.constants';

@Component({
  templateUrl: './product-media-variant-delete-dialog.component.html',
})
export class ProductMediaVariantDeleteDialogComponent {
  productMediaVariant?: IProductMediaVariant;

  constructor(protected productMediaVariantService: ProductMediaVariantService, protected activeModal: NgbActiveModal) {}

  cancel(): void {
    this.activeModal.dismiss();
  }

  confirmDelete(id: number): void {
    this.productMediaVariantService.delete(id).subscribe(() => {
      this.activeModal.close(ITEM_DELETED_EVENT);
    });
  }
}
