import { NgModule } from '@angular/core';
import { SharedModule } from 'app/shared/shared.module';
import { ProductAvailabilityComponent } from './list/product-availability.component';
import { ProductAvailabilityDetailComponent } from './detail/product-availability-detail.component';
import { ProductAvailabilityUpdateComponent } from './update/product-availability-update.component';
import { ProductAvailabilityDeleteDialogComponent } from './delete/product-availability-delete-dialog.component';
import { ProductAvailabilityRoutingModule } from './route/product-availability-routing.module';

@NgModule({
  imports: [SharedModule, ProductAvailabilityRoutingModule],
  declarations: [
    ProductAvailabilityComponent,
    ProductAvailabilityDetailComponent,
    ProductAvailabilityUpdateComponent,
    ProductAvailabilityDeleteDialogComponent,
  ],
})
export class ProductAvailabilityModule {}
