import { NgModule } from '@angular/core';
import { SharedModule } from 'app/shared/shared.module';
import { RegionalPaymentMethodComponent } from './list/regional-payment-method.component';
import { RegionalPaymentMethodDetailComponent } from './detail/regional-payment-method-detail.component';
import { RegionalPaymentMethodUpdateComponent } from './update/regional-payment-method-update.component';
import { RegionalPaymentMethodDeleteDialogComponent } from './delete/regional-payment-method-delete-dialog.component';
import { RegionalPaymentMethodRoutingModule } from './route/regional-payment-method-routing.module';

@NgModule({
  imports: [SharedModule, RegionalPaymentMethodRoutingModule],
  declarations: [
    RegionalPaymentMethodComponent,
    RegionalPaymentMethodDetailComponent,
    RegionalPaymentMethodUpdateComponent,
    RegionalPaymentMethodDeleteDialogComponent,
  ],
})
export class PaymentServiceRegionalPaymentMethodModule {}
