import { NgModule } from '@angular/core';
import { SharedModule } from 'app/shared/shared.module';
import { ProductMediaComponent } from './list/product-media.component';
import { ProductMediaDetailComponent } from './detail/product-media-detail.component';
import { ProductMediaUpdateComponent } from './update/product-media-update.component';
import { ProductMediaDeleteDialogComponent } from './delete/product-media-delete-dialog.component';
import { ProductMediaRoutingModule } from './route/product-media-routing.module';

@NgModule({
  imports: [SharedModule, ProductMediaRoutingModule],
  declarations: [ProductMediaComponent, ProductMediaDetailComponent, ProductMediaUpdateComponent, ProductMediaDeleteDialogComponent],
})
export class ProductServiceProductMediaModule {}
