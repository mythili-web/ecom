import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';

import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';
import { RegionalInventoryComponent } from '../list/regional-inventory.component';
import { RegionalInventoryDetailComponent } from '../detail/regional-inventory-detail.component';
import { RegionalInventoryUpdateComponent } from '../update/regional-inventory-update.component';
import { RegionalInventoryRoutingResolveService } from './regional-inventory-routing-resolve.service';
import { ASC } from 'app/config/navigation.constants';

const regionalInventoryRoute: Routes = [
  {
    path: '',
    component: RegionalInventoryComponent,
    data: {
      defaultSort: 'id,' + ASC,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    component: RegionalInventoryDetailComponent,
    resolve: {
      regionalInventory: RegionalInventoryRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    component: RegionalInventoryUpdateComponent,
    resolve: {
      regionalInventory: RegionalInventoryRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    component: RegionalInventoryUpdateComponent,
    resolve: {
      regionalInventory: RegionalInventoryRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
];

@NgModule({
  imports: [RouterModule.forChild(regionalInventoryRoute)],
  exports: [RouterModule],
})
export class RegionalInventoryRoutingModule {}
