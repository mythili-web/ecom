import { NgModule } from '@angular/core';
import { SharedModule } from 'app/shared/shared.module';
import { PaymentMethodTypeComponent } from './list/payment-method-type.component';
import { PaymentMethodTypeDetailComponent } from './detail/payment-method-type-detail.component';
import { PaymentMethodTypeUpdateComponent } from './update/payment-method-type-update.component';
import { PaymentMethodTypeDeleteDialogComponent } from './delete/payment-method-type-delete-dialog.component';
import { PaymentMethodTypeRoutingModule } from './route/payment-method-type-routing.module';

@NgModule({
  imports: [SharedModule, PaymentMethodTypeRoutingModule],
  declarations: [
    PaymentMethodTypeComponent,
    PaymentMethodTypeDetailComponent,
    PaymentMethodTypeUpdateComponent,
    PaymentMethodTypeDeleteDialogComponent,
  ],
})
export class PaymentServicePaymentMethodTypeModule {}
