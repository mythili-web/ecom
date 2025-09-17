import { NgModule } from '@angular/core';
import { RouterModule } from '@angular/router';
import { SharedModule } from 'app/shared/shared.module';
import { EcomPaymentComponent } from './ecom-payment.component';

@NgModule({
  imports: [
    SharedModule,
    RouterModule.forChild([
      {
        path: '',
        component: EcomPaymentComponent,
        data: {
          pageTitle: 'Payment',
        },
      },
    ]),
  ],
  declarations: [EcomPaymentComponent],
})
export class CheckoutPaymentModule {}
