import { Component, OnInit } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { ActivatedRoute, Router } from '@angular/router';
import { PLP_CONSTANTS } from './plp.constants';

interface PlpProduct {
  id: number;
  name: string;
  productAvailability?: boolean;
  totalReviews?: number;
  basePrice?: number;
  discountPrice?: number;
  currency?: string;
  mediaUrl?: string;
  averageRating?: number;
}

@Component({
  selector: 'app-plp',
  templateUrl: './plp.component.html',
  styleUrls: ['./plp.component.scss'],
})
export class PlpComponent implements OnInit {
  products: PlpProduct[] = [];
  loading = false;
  error = '';
  page = 0;
  size = 20;
  totalElements = 0;
  sort = 'name,asc';
  priceMin: number | null = null;
  priceMax: number | null = null;
  ratingMin: number | null = null;
  // For checkbox-based rating filters
  ratingOptions: Array<{ label: string; value: string }> = [
    { label: '1 & above', value: '1.0' },
    { label: '2 & above', value: '2.0' },
    { label: '3 & above', value: '3.0' },
    { label: '4 & above', value: '4.0' },
    { label: '5', value: '5.0' },
  ];
  selectedRatings: Set<string> = new Set();
  categoryId: string | null = null;
  countryId: string | null = null;
  responseRaw: any = null;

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
      params = params.set('categoryId.equals', this.categoryId);
    }
    params = params.set('countryId', this.countryId || '');

    // Use proper pagination with default size
    params = params.set('page', String(this.page));
    params = params.set('size', String(this.size)); // Use the component's size property (20)
    params = params.set('sort', this.sort);
    // Note: Price and rating filtering is now done client-side since backend filtering is not working
    // Price filtering: send as JHipster Criteria so backend can filter by discountPrice range
    if (this.priceMin != null) {
      params = params.set('discountPrice.greaterThanOrEqual', String(this.priceMin));
    }
    if (this.priceMax != null) {
      params = params.set('discountPrice.lessThanOrEqual', String(this.priceMax));
    }
    // If user selected rating checkboxes, use them. Otherwise, fall back to ratingMin numeric filter
    if (this.selectedRatings.size > 0) {
      // Determine whether selected ratings are numeric thresholds (e.g. '4.0') or special tokens (e.g. 'm-trusted')
      const values = Array.from(this.selectedRatings);
      const numericVals: number[] = [];
      const nonNumeric: string[] = [];
      for (const v of values) {
        const n = Number(v);
        if (!Number.isNaN(n)) {
          numericVals.push(n);
        } else {
          nonNumeric.push(v);
        }
      }

      if (numericVals.length > 0 && nonNumeric.length === 0) {
        // If all selected values are numeric thresholds, use greaterThanOrEqual with the smallest threshold
        const minThreshold = Math.min(...numericVals);
        params = params.set('averageRating.greaterThanOrEqual', String(minThreshold));
      } else if (numericVals.length > 0 && nonNumeric.length > 0) {
        // Mixed selection: include numeric thresholds as 'greaterThanOrEqual' using min, and also send non-numeric tokens as a separate filter if needed
        const minThreshold = Math.min(...numericVals);
        params = params.set('averageRating.greaterThanOrEqual', String(minThreshold));
        // Send non-numeric tokens as an 'in' filter (backend may ignore unknown tokens)
        params = params.set('averageRating.in', nonNumeric.join(','));
      } else {
        // No numeric selections - send as 'in' for non-numeric tokens
        params = params.set('averageRating.in', values.join(','));
      }
    } else if (this.ratingMin !== null) {
      params = params.set('averageRating.greaterThanOrEqual', String(this.ratingMin));
    }
    return params;
  }

  toggleRating(value: string): void {
    if (this.selectedRatings.has(value)) {
      this.selectedRatings.delete(value);
    } else {
      this.selectedRatings.add(value);
    }
    // trigger a new load
    this.loadPage(0);
  }

  loadPage(pageIndex = 0): void {
    this.page = pageIndex;
    this.loading = true;
    this.error = '';
    const params = this.buildParams();
    this.http.get(PLP_CONSTANTS.API_URL_PLP, { params, observe: 'response' }).subscribe({
      next: (res: any) => {
        // Support both full HttpResponse (observe: 'response') and direct body
        let body: any = res && res.body ? res.body : res;

        // Some backends may nest the payload under `body` again.
        if (body && body.body) {
          body = body.body;
        }

        // Consider the response successful if it contains an `output` payload or explicit success markers.
        if (body && (body.statusCode === PLP_CONSTANTS.SUCCESS_STATUS_CODE || body.message === 'Success' || body.output)) {
          const out = body.output;

          // Normalize content - backend may return out or out.content depending on call-site
          let content: any = out && out.content !== undefined ? out.content : out;

          if (!Array.isArray(content)) {
            // Try deeper normalization if possible
            if (content && typeof content === 'object') {
              // If someone accidentally wrapped content again
              if (Array.isArray(content.content)) {
                content = content.content;
              } else {
                // Give up and set empty array
                content = [];
              }
            } else {
              content = [];
            }
          }

          // Assign products and pagination info
          this.products = content;
          this.totalElements = (out && out.totalElements) || this.products.length || 0;

          // normalized counts assigned
        } else {
          this.error = body?.message || 'Error fetching products';
          this.autoHideError();
        }

        this.loading = false;
      },
      error: (err: any) => {
        console.error('Error fetching /api/products/plp:', err);
        this.error = 'Error fetching products';
        this.autoHideError();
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
    this.sort = 'name,asc';
    this.ratingMin = null;
    // clear checkbox-based rating selections
    this.selectedRatings.clear();
    this.loadPage(0);
  }

  autoHideError(): void {
    setTimeout(() => {
      this.error = '';
    }, 7000); // Hide error after 7 seconds
  }
  anyFilterApplied(): boolean {
    if (this.priceMin !== null || this.priceMax !== null) {
      return true;
    }
    if (this.ratingMin !== null) {
      return true;
    }
    if (this.selectedRatings && this.selectedRatings.size > 0) {
      return true;
    }
    return false;
  }

  getStarsArray(rating: number): number[] {
    return Array(5)
      .fill(0)
      .map((_, i) => (i < Math.round(rating) ? 1 : 0));
  }

  navigateToPDP(productId: number): void {
    this.router.navigate(['/product', productId]);
  }

  getPageNumbers(): number[] {
    const totalPages = Math.ceil(this.totalElements / this.size);
    const startPage = Math.max(0, this.page - 2);
    const endPage = Math.min(totalPages - 1, this.page + 2);
    const pages: number[] = [];
    for (let i = startPage; i <= endPage; i++) {
      pages.push(i);
    }
    return pages;
  }
}
