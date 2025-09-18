import { NgModule } from '@angular/core';
import { RouterModule } from '@angular/router';
import { SharedModule } from 'app/shared/shared.module';
import { EcomOrderConfirmationComponent } from './ecom-order-confirmation.component';

@NgModule({
  imports: [
    SharedModule,
    RouterModule.forChild([
      {
        path: '',
        component: EcomOrderConfirmationComponent,
        data: {
          pageTitle: 'Order Confirmation',
        },
      },
    ]),
  ],
  declarations: [EcomOrderConfirmationComponent],
})
export class EcomOrderConfirmationModule {}
