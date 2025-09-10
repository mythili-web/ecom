import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';

import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';
import { SupportMetricsComponent } from '../list/support-metrics.component';
import { SupportMetricsDetailComponent } from '../detail/support-metrics-detail.component';
import { SupportMetricsUpdateComponent } from '../update/support-metrics-update.component';
import { SupportMetricsRoutingResolveService } from './support-metrics-routing-resolve.service';
import { ASC } from 'app/config/navigation.constants';

const supportMetricsRoute: Routes = [
  {
    path: '',
    component: SupportMetricsComponent,
    data: {
      defaultSort: 'id,' + ASC,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    component: SupportMetricsDetailComponent,
    resolve: {
      supportMetrics: SupportMetricsRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    component: SupportMetricsUpdateComponent,
    resolve: {
      supportMetrics: SupportMetricsRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    component: SupportMetricsUpdateComponent,
    resolve: {
      supportMetrics: SupportMetricsRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
];

@NgModule({
  imports: [RouterModule.forChild(supportMetricsRoute)],
  exports: [RouterModule],
})
export class SupportMetricsRoutingModule {}
