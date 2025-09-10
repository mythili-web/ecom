import { NgModule } from '@angular/core';
import { SharedModule } from 'app/shared/shared.module';
import { KnowledgeBaseComponent } from './list/knowledge-base.component';
import { KnowledgeBaseDetailComponent } from './detail/knowledge-base-detail.component';
import { KnowledgeBaseUpdateComponent } from './update/knowledge-base-update.component';
import { KnowledgeBaseDeleteDialogComponent } from './delete/knowledge-base-delete-dialog.component';
import { KnowledgeBaseRoutingModule } from './route/knowledge-base-routing.module';

@NgModule({
  imports: [SharedModule, KnowledgeBaseRoutingModule],
  declarations: [KnowledgeBaseComponent, KnowledgeBaseDetailComponent, KnowledgeBaseUpdateComponent, KnowledgeBaseDeleteDialogComponent],
})
export class KnowledgeServiceKnowledgeBaseModule {}
