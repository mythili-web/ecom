import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';

import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';
import { SupportAgentComponent } from '../list/support-agent.component';
import { SupportAgentDetailComponent } from '../detail/support-agent-detail.component';
import { SupportAgentUpdateComponent } from '../update/support-agent-update.component';
import { SupportAgentRoutingResolveService } from './support-agent-routing-resolve.service';
import { ASC } from 'app/config/navigation.constants';

const supportAgentRoute: Routes = [
  {
    path: '',
    component: SupportAgentComponent,
    data: {
      defaultSort: 'id,' + ASC,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    component: SupportAgentDetailComponent,
    resolve: {
      supportAgent: SupportAgentRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    component: SupportAgentUpdateComponent,
    resolve: {
      supportAgent: SupportAgentRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    component: SupportAgentUpdateComponent,
    resolve: {
      supportAgent: SupportAgentRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
];

@NgModule({
  imports: [RouterModule.forChild(supportAgentRoute)],
  exports: [RouterModule],
})
export class SupportAgentRoutingModule {}
