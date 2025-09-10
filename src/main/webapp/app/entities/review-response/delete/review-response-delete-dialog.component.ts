import { Component } from '@angular/core';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';

import { IReviewResponse } from '../review-response.model';
import { ReviewResponseService } from '../service/review-response.service';
import { ITEM_DELETED_EVENT } from 'app/config/navigation.constants';

@Component({
  templateUrl: './review-response-delete-dialog.component.html',
})
export class ReviewResponseDeleteDialogComponent {
  reviewResponse?: IReviewResponse;

  constructor(protected reviewResponseService: ReviewResponseService, protected activeModal: NgbActiveModal) {}

  cancel(): void {
    this.activeModal.dismiss();
  }

  confirmDelete(id: number): void {
    this.reviewResponseService.delete(id).subscribe(() => {
      this.activeModal.close(ITEM_DELETED_EVENT);
    });
  }
}
