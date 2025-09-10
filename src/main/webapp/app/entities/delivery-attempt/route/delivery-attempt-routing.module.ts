import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';

import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';
import { DeliveryAttemptComponent } from '../list/delivery-attempt.component';
import { DeliveryAttemptDetailComponent } from '../detail/delivery-attempt-detail.component';
import { DeliveryAttemptUpdateComponent } from '../update/delivery-attempt-update.component';
import { DeliveryAttemptRoutingResolveService } from './delivery-attempt-routing-resolve.service';
import { ASC } from 'app/config/navigation.constants';

const deliveryAttemptRoute: Routes = [
  {
    path: '',
    component: DeliveryAttemptComponent,
    data: {
      defaultSort: 'id,' + ASC,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    component: DeliveryAttemptDetailComponent,
    resolve: {
      deliveryAttempt: DeliveryAttemptRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    component: DeliveryAttemptUpdateComponent,
    resolve: {
      deliveryAttempt: DeliveryAttemptRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    component: DeliveryAttemptUpdateComponent,
    resolve: {
      deliveryAttempt: DeliveryAttemptRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
];

@NgModule({
  imports: [RouterModule.forChild(deliveryAttemptRoute)],
  exports: [RouterModule],
})
export class DeliveryAttemptRoutingModule {}
