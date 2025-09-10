import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';

import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';
import { TicketEscalationComponent } from '../list/ticket-escalation.component';
import { TicketEscalationDetailComponent } from '../detail/ticket-escalation-detail.component';
import { TicketEscalationUpdateComponent } from '../update/ticket-escalation-update.component';
import { TicketEscalationRoutingResolveService } from './ticket-escalation-routing-resolve.service';
import { ASC } from 'app/config/navigation.constants';

const ticketEscalationRoute: Routes = [
  {
    path: '',
    component: TicketEscalationComponent,
    data: {
      defaultSort: 'id,' + ASC,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    component: TicketEscalationDetailComponent,
    resolve: {
      ticketEscalation: TicketEscalationRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    component: TicketEscalationUpdateComponent,
    resolve: {
      ticketEscalation: TicketEscalationRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    component: TicketEscalationUpdateComponent,
    resolve: {
      ticketEscalation: TicketEscalationRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
];

@NgModule({
  imports: [RouterModule.forChild(ticketEscalationRoute)],
  exports: [RouterModule],
})
export class TicketEscalationRoutingModule {}
