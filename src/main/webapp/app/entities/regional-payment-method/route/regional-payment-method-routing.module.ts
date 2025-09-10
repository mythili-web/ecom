import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';

import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';
import { RegionalPaymentMethodComponent } from '../list/regional-payment-method.component';
import { RegionalPaymentMethodDetailComponent } from '../detail/regional-payment-method-detail.component';
import { RegionalPaymentMethodUpdateComponent } from '../update/regional-payment-method-update.component';
import { RegionalPaymentMethodRoutingResolveService } from './regional-payment-method-routing-resolve.service';
import { ASC } from 'app/config/navigation.constants';

const regionalPaymentMethodRoute: Routes = [
  {
    path: '',
    component: RegionalPaymentMethodComponent,
    data: {
      defaultSort: 'id,' + ASC,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    component: RegionalPaymentMethodDetailComponent,
    resolve: {
      regionalPaymentMethod: RegionalPaymentMethodRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    component: RegionalPaymentMethodUpdateComponent,
    resolve: {
      regionalPaymentMethod: RegionalPaymentMethodRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    component: RegionalPaymentMethodUpdateComponent,
    resolve: {
      regionalPaymentMethod: RegionalPaymentMethodRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
];

@NgModule({
  imports: [RouterModule.forChild(regionalPaymentMethodRoute)],
  exports: [RouterModule],
})
export class RegionalPaymentMethodRoutingModule {}
