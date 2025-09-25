import { Component, OnInit } from '@angular/core';
import { HttpHeaders } from '@angular/common/http';
import { ActivatedRoute, Router } from '@angular/router';
import { combineLatest, Observable, tap } from 'rxjs';

import { ICategory } from 'app/entities/category/category.model';
import { ITEMS_PER_PAGE, PAGE_HEADER, TOTAL_COUNT_RESPONSE_HEADER } from 'app/config/pagination.constants';
import { ASC, DESC, SORT, DEFAULT_SORT_DATA } from 'app/config/navigation.constants';
import { EntityArrayResponseType, CategoryService } from 'app/entities/category/service/category.service';

@Component({
  selector: 'ecom-vendor-category-list',
  templateUrl: './ecom-vendor-category-list.component.html',
  styleUrls: ['./ecom-vendor-category-list.component.scss'],
})
export class EcomVendorCategoryListComponent implements OnInit {
  categories?: ICategory[];
  isLoading = false;

  predicate = 'id';
  ascending = true;

  itemsPerPage = ITEMS_PER_PAGE;
  totalItems = 0;
  page = 1;

  constructor(protected categoryService: CategoryService, protected activatedRoute: ActivatedRoute, protected router: Router) {}

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.loadFromBackend().subscribe({
      next: (res: EntityArrayResponseType) => {
        this.onResponseSuccess(res);
      },
    });
  }

  navigateToPage(page = this.page): void {
    this.page = page;
    this.load();
  }

  protected loadFromBackend(): Observable<EntityArrayResponseType> {
    this.isLoading = true;
    const queryObject: any = {
      page: this.page - 1,
      size: this.itemsPerPage,
      sort: this.getSortQueryParam(),
    };
    return this.categoryService.exists(queryObject).pipe(tap(() => (this.isLoading = false)));
  }

  protected onResponseSuccess(response: EntityArrayResponseType): void {
    this.fillComponentAttributesFromResponseHeader(response.headers);
    const dataFromBody = this.fillComponentAttributesFromResponseBody(response.body);
    this.categories = dataFromBody;
  }

  protected fillComponentAttributesFromResponseBody(data: ICategory[] | null): ICategory[] {
    return data ?? [];
  }

  protected fillComponentAttributesFromResponseHeader(headers: HttpHeaders): void {
    this.totalItems = Number(headers.get(TOTAL_COUNT_RESPONSE_HEADER));
  }

  trackId = (_index: number, item: ICategory): number => this.categoryService.getCategoryIdentifier(item);

  protected getSortQueryParam(): string[] {
    const ascendingQueryParam = this.ascending ? ASC : DESC;
    return [this.predicate + ',' + ascendingQueryParam];
  }
}
