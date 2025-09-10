import { NgModule } from '@angular/core';
import { SharedModule } from 'app/shared/shared.module';
import { OrderAddressComponent } from './list/order-address.component';
import { OrderAddressDetailComponent } from './detail/order-address-detail.component';
import { OrderAddressUpdateComponent } from './update/order-address-update.component';
import { OrderAddressDeleteDialogComponent } from './delete/order-address-delete-dialog.component';
import { OrderAddressRoutingModule } from './route/order-address-routing.module';

@NgModule({
  imports: [SharedModule, OrderAddressRoutingModule],
  declarations: [OrderAddressComponent, OrderAddressDetailComponent, OrderAddressUpdateComponent, OrderAddressDeleteDialogComponent],
})
export class OrderServiceOrderAddressModule {}
