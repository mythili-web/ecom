import { NgModule } from '@angular/core';
import { SharedModule } from 'app/shared/shared.module';
import { ProductVariantComponent } from './list/product-variant.component';
import { ProductVariantDetailComponent } from './detail/product-variant-detail.component';
import { ProductVariantUpdateComponent } from './update/product-variant-update.component';
import { ProductVariantDeleteDialogComponent } from './delete/product-variant-delete-dialog.component';
import { ProductVariantRoutingModule } from './route/product-variant-routing.module';

@NgModule({
  imports: [SharedModule, ProductVariantRoutingModule],
  declarations: [
    ProductVariantComponent,
    ProductVariantDetailComponent,
    ProductVariantUpdateComponent,
    ProductVariantDeleteDialogComponent,
  ],
})
export class ProductServiceProductVariantModule {}
