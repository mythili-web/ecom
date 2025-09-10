import { Component } from '@angular/core';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';

import { IProductVariant } from '../product-variant.model';
import { ProductVariantService } from '../service/product-variant.service';
import { ITEM_DELETED_EVENT } from 'app/config/navigation.constants';

@Component({
  templateUrl: './product-variant-delete-dialog.component.html',
})
export class ProductVariantDeleteDialogComponent {
  productVariant?: IProductVariant;

  constructor(protected productVariantService: ProductVariantService, protected activeModal: NgbActiveModal) {}

  cancel(): void {
    this.activeModal.dismiss();
  }

  confirmDelete(id: number): void {
    this.productVariantService.delete(id).subscribe(() => {
      this.activeModal.close(ITEM_DELETED_EVENT);
    });
  }
}
