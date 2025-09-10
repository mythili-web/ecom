import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';

import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';
import { PincodeComponent } from '../list/pincode.component';
import { PincodeDetailComponent } from '../detail/pincode-detail.component';
import { PincodeUpdateComponent } from '../update/pincode-update.component';
import { PincodeRoutingResolveService } from './pincode-routing-resolve.service';
import { ASC } from 'app/config/navigation.constants';

const pincodeRoute: Routes = [
  {
    path: '',
    component: PincodeComponent,
    data: {
      defaultSort: 'id,' + ASC,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    component: PincodeDetailComponent,
    resolve: {
      pincode: PincodeRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    component: PincodeUpdateComponent,
    resolve: {
      pincode: PincodeRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    component: PincodeUpdateComponent,
    resolve: {
      pincode: PincodeRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
];

@NgModule({
  imports: [RouterModule.forChild(pincodeRoute)],
  exports: [RouterModule],
})
export class PincodeRoutingModule {}
