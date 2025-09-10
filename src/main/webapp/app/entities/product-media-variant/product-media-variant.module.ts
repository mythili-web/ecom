import { NgModule } from '@angular/core';
import { SharedModule } from 'app/shared/shared.module';
import { ProductMediaVariantComponent } from './list/product-media-variant.component';
import { ProductMediaVariantDetailComponent } from './detail/product-media-variant-detail.component';
import { ProductMediaVariantUpdateComponent } from './update/product-media-variant-update.component';
import { ProductMediaVariantDeleteDialogComponent } from './delete/product-media-variant-delete-dialog.component';
import { ProductMediaVariantRoutingModule } from './route/product-media-variant-routing.module';

@NgModule({
  imports: [SharedModule, ProductMediaVariantRoutingModule],
  declarations: [
    ProductMediaVariantComponent,
    ProductMediaVariantDetailComponent,
    ProductMediaVariantUpdateComponent,
    ProductMediaVariantDeleteDialogComponent,
  ],
})
export class ProductServiceProductMediaVariantModule {}
