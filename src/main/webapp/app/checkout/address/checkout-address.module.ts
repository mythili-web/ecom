import { NgModule } from '@angular/core';
import { RouterModule } from '@angular/router';
import { SharedModule } from 'app/shared/shared.module';
import { AddressComponent } from 'app/shared/address/address.component';
import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';

@NgModule({
  imports: [
    SharedModule,
    RouterModule,
    RouterModule.forChild([
      {
        path: '',
        component: AddressComponent,
        data: {
          pageTitle: 'Shipping Address',
          context: 'checkout',
        },
        canActivate: [UserRouteAccessService],
      },
    ]),
  ],
  declarations: [],
})
export class CheckoutAddressModule {}
