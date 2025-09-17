import { NgModule } from '@angular/core';
import { RouterModule } from '@angular/router';
import { SharedModule } from 'app/shared/shared.module';
import { AddressComponent } from 'app/shared/address/address.component';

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
      },
    ]),
  ],
  declarations: [],
})
export class CheckoutAddressModule {}
