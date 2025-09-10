import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';

import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';
import { SupportTicketComponent } from '../list/support-ticket.component';
import { SupportTicketDetailComponent } from '../detail/support-ticket-detail.component';
import { SupportTicketUpdateComponent } from '../update/support-ticket-update.component';
import { SupportTicketRoutingResolveService } from './support-ticket-routing-resolve.service';
import { ASC } from 'app/config/navigation.constants';

const supportTicketRoute: Routes = [
  {
    path: '',
    component: SupportTicketComponent,
    data: {
      defaultSort: 'id,' + ASC,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    component: SupportTicketDetailComponent,
    resolve: {
      supportTicket: SupportTicketRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    component: SupportTicketUpdateComponent,
    resolve: {
      supportTicket: SupportTicketRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    component: SupportTicketUpdateComponent,
    resolve: {
      supportTicket: SupportTicketRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
];

@NgModule({
  imports: [RouterModule.forChild(supportTicketRoute)],
  exports: [RouterModule],
})
export class SupportTicketRoutingModule {}
