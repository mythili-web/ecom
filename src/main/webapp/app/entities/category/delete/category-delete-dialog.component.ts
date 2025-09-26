import { Component, OnDestroy } from '@angular/core';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';

import { ICategory } from '../category.model';
import { CategoryService } from '../service/category.service';
import { ITEM_DELETED_EVENT } from 'app/config/navigation.constants';

@Component({
  templateUrl: './category-delete-dialog.component.html',
})
export class CategoryDeleteDialogComponent implements OnDestroy {
  category?: ICategory;

  isProcessing = false;
  successMessage?: string | null = null;
  errorMessage?: string | null = null;

  remainingSeconds = 0;
  private closeTimer?: any;
  private countdownInterval?: any;

  constructor(protected categoryService: CategoryService, protected activeModal: NgbActiveModal) {}

  ngOnDestroy(): void {
    this.clearCloseTimer();
  }

  cancel(): void {
    this.clearCloseTimer();
    this.activeModal.dismiss();
  }

  confirmDelete(id: number): void {
    if (this.isProcessing) {
      return;
    }
    this.isProcessing = true;
    this.successMessage = null;
    this.errorMessage = null;

    this.categoryService.deleteAdmin(id).subscribe(
      response => {
        this.isProcessing = false;
        // Prefer a friendly message; response.body may contain details but show a consistent text here
        this.successMessage = 'Category deleted successfully.';
        // Auto-close the modal after 5 seconds so user sees the message
        this.clearCloseTimer();
        this.remainingSeconds = 5;
        this.countdownInterval = setInterval(() => {
          this.remainingSeconds = Math.max(0, this.remainingSeconds - 1);
        }, 1000);
        this.closeTimer = setTimeout(() => {
          this.clearCloseTimer();
          this.activeModal.close(ITEM_DELETED_EVENT);
        }, 5000);
      },
      err => {
        this.isProcessing = false;
        this.errorMessage = 'Failed to delete category. Please try again.';
        console.error('Delete error:', err);
      }
    );
  }

  private clearCloseTimer(): void {
    if (this.closeTimer) {
      clearTimeout(this.closeTimer);
      this.closeTimer = undefined;
    }
    if (this.countdownInterval) {
      clearInterval(this.countdownInterval);
      this.countdownInterval = undefined;
    }
    this.remainingSeconds = 0;
  }
}
