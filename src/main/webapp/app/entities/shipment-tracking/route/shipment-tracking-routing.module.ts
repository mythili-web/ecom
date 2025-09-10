import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';

import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';
import { ShipmentTrackingComponent } from '../list/shipment-tracking.component';
import { ShipmentTrackingDetailComponent } from '../detail/shipment-tracking-detail.component';
import { ShipmentTrackingUpdateComponent } from '../update/shipment-tracking-update.component';
import { ShipmentTrackingRoutingResolveService } from './shipment-tracking-routing-resolve.service';
import { ASC } from 'app/config/navigation.constants';

const shipmentTrackingRoute: Routes = [
  {
    path: '',
    component: ShipmentTrackingComponent,
    data: {
      defaultSort: 'id,' + ASC,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    component: ShipmentTrackingDetailComponent,
    resolve: {
      shipmentTracking: ShipmentTrackingRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    component: ShipmentTrackingUpdateComponent,
    resolve: {
      shipmentTracking: ShipmentTrackingRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    component: ShipmentTrackingUpdateComponent,
    resolve: {
      shipmentTracking: ShipmentTrackingRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
];

@NgModule({
  imports: [RouterModule.forChild(shipmentTrackingRoute)],
  exports: [RouterModule],
})
export class ShipmentTrackingRoutingModule {}
