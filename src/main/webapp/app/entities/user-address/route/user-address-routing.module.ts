import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';

import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';
import { UserAddressComponent } from '../list/user-address.component';
import { UserAddressDetailComponent } from '../detail/user-address-detail.component';
import { UserAddressUpdateComponent } from '../update/user-address-update.component';
import { UserAddressRoutingResolveService } from './user-address-routing-resolve.service';
import { ASC } from 'app/config/navigation.constants';

const userAddressRoute: Routes = [
  {
    path: '',
    component: UserAddressComponent,
    data: {
      defaultSort: 'id,' + ASC,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    component: UserAddressDetailComponent,
    resolve: {
      userAddress: UserAddressRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    component: UserAddressUpdateComponent,
    resolve: {
      userAddress: UserAddressRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    component: UserAddressUpdateComponent,
    resolve: {
      userAddress: UserAddressRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
];

@NgModule({
  imports: [RouterModule.forChild(userAddressRoute)],
  exports: [RouterModule],
})
export class UserAddressRoutingModule {}
