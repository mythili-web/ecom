import { NgModule } from '@angular/core';
import { SharedModule } from 'app/shared/shared.module';
import { ShippingRateComponent } from './list/shipping-rate.component';
import { ShippingRateDetailComponent } from './detail/shipping-rate-detail.component';
import { ShippingRateUpdateComponent } from './update/shipping-rate-update.component';
import { ShippingRateDeleteDialogComponent } from './delete/shipping-rate-delete-dialog.component';
import { ShippingRateRoutingModule } from './route/shipping-rate-routing.module';

@NgModule({
  imports: [SharedModule, ShippingRateRoutingModule],
  declarations: [ShippingRateComponent, ShippingRateDetailComponent, ShippingRateUpdateComponent, ShippingRateDeleteDialogComponent],
})
export class ShippingServiceShippingRateModule {}
