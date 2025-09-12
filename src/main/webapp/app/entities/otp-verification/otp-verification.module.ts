import { NgModule } from '@angular/core';
import { SharedModule } from 'app/shared/shared.module';
import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { OtpVerificationComponent } from './list/otp-verification.component';
import { OtpVerificationDetailComponent } from './detail/otp-verification-detail.component';
import { OtpVerificationUpdateComponent } from './update/otp-verification-update.component';
import { OtpVerificationDeleteDialogComponent } from './delete/otp-verification-delete-dialog.component';
import { OtpVerificationRoutingModule } from './route/otp-verification-routing.module';

@NgModule({
  imports: [SharedModule, OtpVerificationRoutingModule, FontAwesomeModule],
  declarations: [
    OtpVerificationComponent,
    OtpVerificationDetailComponent,
    OtpVerificationUpdateComponent,
    OtpVerificationDeleteDialogComponent,
  ],
})
export class OtpVerificationModule {}
