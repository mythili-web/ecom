import { NgModule } from '@angular/core';
import { SharedModule } from 'app/shared/shared.module';
import { ContactFormComponent } from './list/contact-form.component';
import { ContactFormDetailComponent } from './detail/contact-form-detail.component';
import { ContactFormUpdateComponent } from './update/contact-form-update.component';
import { ContactFormDeleteDialogComponent } from './delete/contact-form-delete-dialog.component';
import { ContactFormRoutingModule } from './route/contact-form-routing.module';

@NgModule({
  imports: [SharedModule, ContactFormRoutingModule],
  declarations: [ContactFormComponent, ContactFormDetailComponent, ContactFormUpdateComponent, ContactFormDeleteDialogComponent],
})
export class ContactFormModule {}
