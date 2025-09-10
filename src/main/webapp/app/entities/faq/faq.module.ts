import { NgModule } from '@angular/core';
import { SharedModule } from 'app/shared/shared.module';
import { FAQComponent } from './list/faq.component';
import { FAQDetailComponent } from './detail/faq-detail.component';
import { FAQUpdateComponent } from './update/faq-update.component';
import { FAQDeleteDialogComponent } from './delete/faq-delete-dialog.component';
import { FAQRoutingModule } from './route/faq-routing.module';

@NgModule({
  imports: [SharedModule, FAQRoutingModule],
  declarations: [FAQComponent, FAQDetailComponent, FAQUpdateComponent, FAQDeleteDialogComponent],
})
export class FAQModule {}
