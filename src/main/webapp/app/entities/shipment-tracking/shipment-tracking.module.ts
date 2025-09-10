import { NgModule } from '@angular/core';
import { SharedModule } from 'app/shared/shared.module';
import { ShipmentTrackingComponent } from './list/shipment-tracking.component';
import { ShipmentTrackingDetailComponent } from './detail/shipment-tracking-detail.component';
import { ShipmentTrackingUpdateComponent } from './update/shipment-tracking-update.component';
import { ShipmentTrackingDeleteDialogComponent } from './delete/shipment-tracking-delete-dialog.component';
import { ShipmentTrackingRoutingModule } from './route/shipment-tracking-routing.module';

@NgModule({
  imports: [SharedModule, ShipmentTrackingRoutingModule],
  declarations: [
    ShipmentTrackingComponent,
    ShipmentTrackingDetailComponent,
    ShipmentTrackingUpdateComponent,
    ShipmentTrackingDeleteDialogComponent,
  ],
})
export class OrderServiceShipmentTrackingModule {}
