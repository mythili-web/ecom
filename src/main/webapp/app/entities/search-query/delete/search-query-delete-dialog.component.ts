import { Component } from '@angular/core';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';

import { ISearchQuery } from '../search-query.model';
import { SearchQueryService } from '../service/search-query.service';
import { ITEM_DELETED_EVENT } from 'app/config/navigation.constants';

@Component({
  templateUrl: './search-query-delete-dialog.component.html',
})
export class SearchQueryDeleteDialogComponent {
  searchQuery?: ISearchQuery;

  constructor(protected searchQueryService: SearchQueryService, protected activeModal: NgbActiveModal) {}

  cancel(): void {
    this.activeModal.dismiss();
  }

  confirmDelete(id: number): void {
    this.searchQueryService.delete(id).subscribe(() => {
      this.activeModal.close(ITEM_DELETED_EVENT);
    });
  }
}
