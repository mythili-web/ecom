import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';

import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';
import { PaymentGatewayComponent } from '../list/payment-gateway.component';
import { PaymentGatewayDetailComponent } from '../detail/payment-gateway-detail.component';
import { PaymentGatewayUpdateComponent } from '../update/payment-gateway-update.component';
import { PaymentGatewayRoutingResolveService } from './payment-gateway-routing-resolve.service';
import { ASC } from 'app/config/navigation.constants';

const paymentGatewayRoute: Routes = [
  {
    path: '',
    component: PaymentGatewayComponent,
    data: {
      defaultSort: 'id,' + ASC,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    component: PaymentGatewayDetailComponent,
    resolve: {
      paymentGateway: PaymentGatewayRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    component: PaymentGatewayUpdateComponent,
    resolve: {
      paymentGateway: PaymentGatewayRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    component: PaymentGatewayUpdateComponent,
    resolve: {
      paymentGateway: PaymentGatewayRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
];

@NgModule({
  imports: [RouterModule.forChild(paymentGatewayRoute)],
  exports: [RouterModule],
})
export class PaymentGatewayRoutingModule {}
