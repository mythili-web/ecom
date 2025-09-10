import { NgModule } from '@angular/core';
import { SharedModule } from 'app/shared/shared.module';
import { ResponseTemplateComponent } from './list/response-template.component';
import { ResponseTemplateDetailComponent } from './detail/response-template-detail.component';
import { ResponseTemplateUpdateComponent } from './update/response-template-update.component';
import { ResponseTemplateDeleteDialogComponent } from './delete/response-template-delete-dialog.component';
import { ResponseTemplateRoutingModule } from './route/response-template-routing.module';

@NgModule({
  imports: [SharedModule, ResponseTemplateRoutingModule],
  declarations: [
    ResponseTemplateComponent,
    ResponseTemplateDetailComponent,
    ResponseTemplateUpdateComponent,
    ResponseTemplateDeleteDialogComponent,
  ],
})
export class SupportServiceResponseTemplateModule {}
