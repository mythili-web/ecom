import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';

import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';
import { TicketMessageComponent } from '../list/ticket-message.component';
import { TicketMessageDetailComponent } from '../detail/ticket-message-detail.component';
import { TicketMessageUpdateComponent } from '../update/ticket-message-update.component';
import { TicketMessageRoutingResolveService } from './ticket-message-routing-resolve.service';
import { ASC } from 'app/config/navigation.constants';

const ticketMessageRoute: Routes = [
  {
    path: '',
    component: TicketMessageComponent,
    data: {
      defaultSort: 'id,' + ASC,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    component: TicketMessageDetailComponent,
    resolve: {
      ticketMessage: TicketMessageRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    component: TicketMessageUpdateComponent,
    resolve: {
      ticketMessage: TicketMessageRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    component: TicketMessageUpdateComponent,
    resolve: {
      ticketMessage: TicketMessageRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
];

@NgModule({
  imports: [RouterModule.forChild(ticketMessageRoute)],
  exports: [RouterModule],
})
export class TicketMessageRoutingModule {}
