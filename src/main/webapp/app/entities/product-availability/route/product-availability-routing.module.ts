import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';

import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';
import { ProductAvailabilityComponent } from '../list/product-availability.component';
import { ProductAvailabilityDetailComponent } from '../detail/product-availability-detail.component';
import { ProductAvailabilityUpdateComponent } from '../update/product-availability-update.component';
import { ProductAvailabilityRoutingResolveService } from './product-availability-routing-resolve.service';
import { ASC } from 'app/config/navigation.constants';

const productAvailabilityRoute: Routes = [
  {
    path: '',
    component: ProductAvailabilityComponent,
    data: {
      defaultSort: 'id,' + ASC,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    component: ProductAvailabilityDetailComponent,
    resolve: {
      productAvailability: ProductAvailabilityRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    component: ProductAvailabilityUpdateComponent,
    resolve: {
      productAvailability: ProductAvailabilityRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    component: ProductAvailabilityUpdateComponent,
    resolve: {
      productAvailability: ProductAvailabilityRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
];

@NgModule({
  imports: [RouterModule.forChild(productAvailabilityRoute)],
  exports: [RouterModule],
})
export class ProductAvailabilityRoutingModule {}
