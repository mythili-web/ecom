import { NgModule } from '@angular/core';
import { RouterModule } from '@angular/router';
import { SharedModule } from 'app/shared/shared.module';
import { VendorOrdersComponent } from './vendor-orders.component';
import { vendorOrdersRoute } from './vendor-orders.route';

@NgModule({
  imports: [SharedModule, RouterModule.forChild([vendorOrdersRoute])],
  declarations: [VendorOrdersComponent],
  exports: [VendorOrdersComponent],
})
export class VendorOrdersModule {}
