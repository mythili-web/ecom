import { Component } from '@angular/core';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';

import { IOtpVerification } from '../otp-verification.model';
import { OtpVerificationService } from '../service/otp-verification.service';
import { ITEM_DELETED_EVENT } from 'app/config/navigation.constants';

@Component({
  templateUrl: './otp-verification-delete-dialog.component.html',
})
export class OtpVerificationDeleteDialogComponent {
  otpVerification?: IOtpVerification;

  constructor(protected otpVerificationService: OtpVerificationService, protected activeModal: NgbActiveModal) {}

  cancel(): void {
    this.activeModal.dismiss();
  }

  confirmDelete(id: number): void {
    this.otpVerificationService.delete(id).subscribe(() => {
      this.activeModal.close(ITEM_DELETED_EVENT);
    });
  }
}
