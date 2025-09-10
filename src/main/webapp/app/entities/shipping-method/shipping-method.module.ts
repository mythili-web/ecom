import { NgModule } from '@angular/core';
import { SharedModule } from 'app/shared/shared.module';
import { ShippingMethodComponent } from './list/shipping-method.component';
import { ShippingMethodDetailComponent } from './detail/shipping-method-detail.component';
import { ShippingMethodUpdateComponent } from './update/shipping-method-update.component';
import { ShippingMethodDeleteDialogComponent } from './delete/shipping-method-delete-dialog.component';
import { ShippingMethodRoutingModule } from './route/shipping-method-routing.module';

@NgModule({
  imports: [SharedModule, ShippingMethodRoutingModule],
  declarations: [
    ShippingMethodComponent,
    ShippingMethodDetailComponent,
    ShippingMethodUpdateComponent,
    ShippingMethodDeleteDialogComponent,
  ],
})
export class ShippingServiceShippingMethodModule {}
