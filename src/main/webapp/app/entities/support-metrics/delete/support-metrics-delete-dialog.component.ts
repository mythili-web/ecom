import { Component } from '@angular/core';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';

import { ISupportMetrics } from '../support-metrics.model';
import { SupportMetricsService } from '../service/support-metrics.service';
import { ITEM_DELETED_EVENT } from 'app/config/navigation.constants';

@Component({
  templateUrl: './support-metrics-delete-dialog.component.html',
})
export class SupportMetricsDeleteDialogComponent {
  supportMetrics?: ISupportMetrics;

  constructor(protected supportMetricsService: SupportMetricsService, protected activeModal: NgbActiveModal) {}

  cancel(): void {
    this.activeModal.dismiss();
  }

  confirmDelete(id: number): void {
    this.supportMetricsService.delete(id).subscribe(() => {
      this.activeModal.close(ITEM_DELETED_EVENT);
    });
  }
}
