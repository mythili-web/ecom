import { Component } from '@angular/core';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';

import { IContactForm } from '../contact-form.model';
import { ContactFormService } from '../service/contact-form.service';
import { ITEM_DELETED_EVENT } from 'app/config/navigation.constants';

@Component({
  templateUrl: './contact-form-delete-dialog.component.html',
})
export class ContactFormDeleteDialogComponent {
  contactForm?: IContactForm;

  constructor(protected contactFormService: ContactFormService, protected activeModal: NgbActiveModal) {}

  cancel(): void {
    this.activeModal.dismiss();
  }

  confirmDelete(id: number): void {
    this.contactFormService.delete(id).subscribe(() => {
      this.activeModal.close(ITEM_DELETED_EVENT);
    });
  }
}
