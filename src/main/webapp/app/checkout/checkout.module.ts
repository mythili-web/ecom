import { NgModule } from '@angular/core';
import { RouterModule } from '@angular/router';
import { SharedModule } from 'app/shared/shared.module';
import { CheckoutComponent } from './checkout.component';

@NgModule({
  imports: [
    SharedModule,
    RouterModule.forChild([
      {
        path: '',
        component: CheckoutComponent,
        data: {
          pageTitle: 'Checkout',
        },
      },
    ]),
  ],
  declarations: [CheckoutComponent],
})
export class CheckoutModule {}
