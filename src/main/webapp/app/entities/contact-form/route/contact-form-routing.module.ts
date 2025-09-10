import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';

import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';
import { ContactFormComponent } from '../list/contact-form.component';
import { ContactFormDetailComponent } from '../detail/contact-form-detail.component';
import { ContactFormUpdateComponent } from '../update/contact-form-update.component';
import { ContactFormRoutingResolveService } from './contact-form-routing-resolve.service';
import { ASC } from 'app/config/navigation.constants';

const contactFormRoute: Routes = [
  {
    path: '',
    component: ContactFormComponent,
    data: {
      defaultSort: 'id,' + ASC,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    component: ContactFormDetailComponent,
    resolve: {
      contactForm: ContactFormRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    component: ContactFormUpdateComponent,
    resolve: {
      contactForm: ContactFormRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    component: ContactFormUpdateComponent,
    resolve: {
      contactForm: ContactFormRoutingResolveService,
    },
    canActivate: [UserRouteAccessService],
  },
];

@NgModule({
  imports: [RouterModule.forChild(contactFormRoute)],
  exports: [RouterModule],
})
export class ContactFormRoutingModule {}
