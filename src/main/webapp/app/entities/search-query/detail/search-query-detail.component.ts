import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';

import { ISearchQuery } from '../search-query.model';

@Component({
  selector: 'sys-search-query-detail',
  templateUrl: './search-query-detail.component.html',
})
export class SearchQueryDetailComponent implements OnInit {
  searchQuery: ISearchQuery | null = null;

  constructor(protected activatedRoute: ActivatedRoute) {}

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ searchQuery }) => {
      this.searchQuery = searchQuery;
    });
  }

  previousState(): void {
    window.history.back();
  }
}
