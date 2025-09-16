import { Component, OnInit } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { ActivatedRoute, Router } from '@angular/router';
import { PLP_CONSTANTS } from './plp.constants';

@Component({
  selector: 'app-plp',
  templateUrl: './plp.component.html',
  styleUrls: ['./plp.component.scss'],
})
export class PlpComponent implements OnInit {
  products: any[] = [];
  loading = false;
  error = '';
  page = 0;
  size = 20;
  totalElements = 0;
  sort = 'name,asc';
  priceMin: number | null = null;
  priceMax: number | null = null;
  ratingMin: number | null = null;
  categoryId: string | null = null;
  countryId: string | null = null;

  constructor(private http: HttpClient, private route: ActivatedRoute, private router: Router) {}

  ngOnInit(): void {
    this.categoryId = this.route.snapshot.paramMap.get('categoryId');
    this.countryId = localStorage.getItem(PLP_CONSTANTS.LOCAL_STORAGE_COUNTRY_ID) || null;
    if (!this.countryId) {
      this.countryId = this.getCountryIdFromCookieOrSession();
    }
    this.loadPage();
  }

  getCountryIdFromCookieOrSession(): string | null {
    return null;
  }

  buildParams(): HttpParams {
    let params = new HttpParams();
    // Use JHipster Criteria filter format so ProductCriteria binds correctly on the backend
    if (this.categoryId) {
      params = params.set('categoryId.equals', this.categoryId as string);
    }
    params = params.set('countryId', (this.countryId || '') as string);
    params = params.set('page', String(this.page));
    params = params.set('size', String(this.size));
    params = params.set('sort', this.sort);
    if (this.priceMin !== null) params = params.set('price.greaterThanOrEqual', String(this.priceMin));
    if (this.priceMax !== null) params = params.set('price.lessThanOrEqual', String(this.priceMax));
    if (this.ratingMin !== null) params = params.set('averageRating.greaterThanOrEqual', String(this.ratingMin));
    return params;
  }

  loadPage(pageIndex: number = 0): void {
    this.page = pageIndex;
    this.loading = true;
    this.error = '';
    const params = this.buildParams();
    this.http.get(PLP_CONSTANTS.API_URL_PLP, { params, observe: 'response' }).subscribe({
      next: (res: any) => {
        if (res.body && res.body.statusCode === PLP_CONSTANTS.SUCCESS_STATUS_CODE) {
          // ApiResponseDTO contains output inside .output
          const out = res.body.output;
          // If backend returns Page-like structure, pull content or handle direct list
          this.products = out.content || out;
          this.totalElements = out.totalElements || this.products.length;
        } else {
          this.error = res.body?.message || 'Error fetching products';
        }
        this.loading = false;
      },
      error: err => {
        this.error = 'Error fetching products';
        this.loading = false;
      },
    });
  }

  onFilterApply(): void {
    this.loadPage(0);
  }

  onClearFilters(): void {
    this.priceMin = null;
    this.priceMax = null;
    this.ratingMin = null;
    this.sort = 'name,asc';
    this.loadPage(0);
  }

  getStarsArray(rating: number): number[] {
    return Array(5)
      .fill(0)
      .map((_, i) => (i < Math.round(rating) ? 1 : 0));
  }
}
