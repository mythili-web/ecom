import { Component } from '@angular/core';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';

import { IResponseTemplate } from '../response-template.model';
import { ResponseTemplateService } from '../service/response-template.service';
import { ITEM_DELETED_EVENT } from 'app/config/navigation.constants';

@Component({
  templateUrl: './response-template-delete-dialog.component.html',
})
export class ResponseTemplateDeleteDialogComponent {
  responseTemplate?: IResponseTemplate;

  constructor(protected responseTemplateService: ResponseTemplateService, protected activeModal: NgbActiveModal) {}

  cancel(): void {
    this.activeModal.dismiss();
  }

  confirmDelete(id: number): void {
    this.responseTemplateService.delete(id).subscribe(() => {
      this.activeModal.close(ITEM_DELETED_EVENT);
    });
  }
}
