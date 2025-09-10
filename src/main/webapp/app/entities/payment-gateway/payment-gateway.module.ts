import { NgModule } from '@angular/core';
import { SharedModule } from 'app/shared/shared.module';
import { PaymentGatewayComponent } from './list/payment-gateway.component';
import { PaymentGatewayDetailComponent } from './detail/payment-gateway-detail.component';
import { PaymentGatewayUpdateComponent } from './update/payment-gateway-update.component';
import { PaymentGatewayDeleteDialogComponent } from './delete/payment-gateway-delete-dialog.component';
import { PaymentGatewayRoutingModule } from './route/payment-gateway-routing.module';

@NgModule({
  imports: [SharedModule, PaymentGatewayRoutingModule],
  declarations: [
    PaymentGatewayComponent,
    PaymentGatewayDetailComponent,
    PaymentGatewayUpdateComponent,
    PaymentGatewayDeleteDialogComponent,
  ],
})
export class PaymentServicePaymentGatewayModule {}
