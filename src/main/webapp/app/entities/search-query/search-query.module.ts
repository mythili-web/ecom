import { NgModule } from '@angular/core';
import { SharedModule } from 'app/shared/shared.module';
import { SearchQueryComponent } from './list/search-query.component';
import { SearchQueryDetailComponent } from './detail/search-query-detail.component';
import { SearchQueryUpdateComponent } from './update/search-query-update.component';
import { SearchQueryDeleteDialogComponent } from './delete/search-query-delete-dialog.component';
import { SearchQueryRoutingModule } from './route/search-query-routing.module';

@NgModule({
  imports: [SharedModule, SearchQueryRoutingModule],
  declarations: [SearchQueryComponent, SearchQueryDetailComponent, SearchQueryUpdateComponent, SearchQueryDeleteDialogComponent],
})
export class SearchQueryModule {}
