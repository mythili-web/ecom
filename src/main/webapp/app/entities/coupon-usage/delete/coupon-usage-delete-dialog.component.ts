import { Component } from '@angular/core';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';

import { ICouponUsage } from '../coupon-usage.model';
import { CouponUsageService } from '../service/coupon-usage.service';
import { ITEM_DELETED_EVENT } from 'app/config/navigation.constants';

@Component({
  templateUrl: './coupon-usage-delete-dialog.component.html',
})
export class CouponUsageDeleteDialogComponent {
  couponUsage?: ICouponUsage;

  constructor(protected couponUsageService: CouponUsageService, protected activeModal: NgbActiveModal) {}

  cancel(): void {
    this.activeModal.dismiss();
  }

  confirmDelete(id: number): void {
    this.couponUsageService.delete(id).subscribe(() => {
      this.activeModal.close(ITEM_DELETED_EVENT);
    });
  }
}
