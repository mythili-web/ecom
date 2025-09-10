import { NgModule } from '@angular/core';
import { SharedModule } from 'app/shared/shared.module';
import { CouponUsageComponent } from './list/coupon-usage.component';
import { CouponUsageDetailComponent } from './detail/coupon-usage-detail.component';
import { CouponUsageUpdateComponent } from './update/coupon-usage-update.component';
import { CouponUsageDeleteDialogComponent } from './delete/coupon-usage-delete-dialog.component';
import { CouponUsageRoutingModule } from './route/coupon-usage-routing.module';

@NgModule({
  imports: [SharedModule, CouponUsageRoutingModule],
  declarations: [CouponUsageComponent, CouponUsageDetailComponent, CouponUsageUpdateComponent, CouponUsageDeleteDialogComponent],
})
export class PaymentServiceCouponUsageModule {}
