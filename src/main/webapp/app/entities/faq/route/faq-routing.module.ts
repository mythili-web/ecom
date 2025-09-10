import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';

import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';
import { FAQComponent } from '../list/faq.component';
import { FAQDetailComponent } from '../detail/faq-detail.component';
import { FAQUpdateComponent } from '../update/faq-update.component';
import { FAQRoutingResolveService } from './faq-routing-resolve.service';
import { ASC } from 'app/config/navigation.constants';

const fAQRoute: Routes = [
  {
    path: '',
    component: FAQComponent,
    data: {
      defaultSort: 'id,' + ASC,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    component: FAQDetailComponent,
    resolve: {
      fAQ: FAQRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    component: FAQUpdateComponent,
    resolve: {
      fAQ: FAQRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    component: FAQUpdateComponent,
    resolve: {
      fAQ: FAQRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
];

@NgModule({
  imports: [RouterModule.forChild(fAQRoute)],
  exports: [RouterModule],
})
export class FAQRoutingModule {}
