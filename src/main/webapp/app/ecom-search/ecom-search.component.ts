import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';

import { SearchService, SearchProduct, SearchResult } from 'app/shared/search/search.service';

@Component({
  selector: 'sys-ecom-search',
  templateUrl: './ecom-search.component.html',
  styleUrls: ['./ecom-search.component.scss'],
})
export class EcomSearchComponent implements OnInit {
  products: SearchProduct[] = [];
  loading = false;
  error = '';
  query = '';
  page = 0;
  size = 20;
  totalElements = 0;
  totalPages = 0;
  sort = 'name,asc';

  // Search filters
  priceMin: number | null = null;
  priceMax: number | null = null;
  categoryId: number | null = null;
  inStockOnly = false;
  // Rating filters (PLP-style)
  ratingOptions: Array<{ label: string; value: string }> = [
    { label: '1 & above', value: '1.0' },
    { label: '2 & above', value: '2.0' },
    { label: '3 & above', value: '3.0' },
    { label: '4 & above', value: '4.0' },
    { label: '5 & above', value: '5.0' },
  ];
  selectedRatings: Set<string> = new Set();

  constructor(private route: ActivatedRoute, private router: Router, private searchService: SearchService) {}

  ngOnInit(): void {
    // Get initial search query from URL params (similar to PLP component approach)
    const params = this.route.snapshot.queryParams;
    this.query = params['q'] || '';
    this.page = +params['page'] || 0;
    this.sort = params['sort'] || 'name,asc';
    this.priceMin = params['priceMin'] ? +params['priceMin'] : null;
    this.priceMax = params['priceMax'] ? +params['priceMax'] : null;
    this.categoryId = params['categoryId'] ? +params['categoryId'] : null;
    this.inStockOnly = params['inStockOnly'] === 'true';

    if (this.query) {
      this.performSearch();
    }
  }

  onSearchSubmit(): void {
    if (this.query.trim()) {
      this.updateUrlAndSearch();
    }
  }

  private performSearch(): void {
    this.loading = true;
    this.error = '';

    const filters = {
      query: this.query,
      page: this.page,
      size: this.size,
      sort: this.sort,
      priceMin: this.priceMin || undefined,
      priceMax: this.priceMax || undefined,
      categoryId: this.categoryId || undefined,
      inStockOnly: this.inStockOnly,
    };

    this.searchService.searchProducts(filters).subscribe({
      next: (result: SearchResult) => {
        this.products = result.products || [];
        this.totalElements = result.totalElements || 0;
        this.totalPages = result.totalPages || 0;
        this.loading = false;
      },
      error: (error: any) => {
        this.error = 'Search failed. Please try again.';
        this.loading = false;
        console.error('Search error:', error);
      },
    });
  }

  private updateUrlAndSearch(): void {
    const queryParams: any = {
      q: this.query,
      page: this.page,
      sort: this.sort,
    };

    if (this.priceMin !== null) queryParams.priceMin = this.priceMin;
    if (this.priceMax !== null) queryParams.priceMax = this.priceMax;
    if (this.categoryId !== null) queryParams.categoryId = this.categoryId;
    if (this.inStockOnly) queryParams.inStockOnly = this.inStockOnly;

    this.router.navigate([], {
      relativeTo: this.route,
      queryParams: queryParams,
      queryParamsHandling: 'merge',
    });

    // Perform search directly instead of relying on queryParams subscription
    this.performSearch();
  }

  onPageChange(newPage: number): void {
    this.page = newPage;
    this.updateUrlAndSearch();
  }

  onSortChange(event: Event): void {
    const target = event.target as HTMLSelectElement;
    const newSort = target.value;
    this.sort = newSort;
    this.page = 0; // Reset to first page
    this.updateUrlAndSearch();
  }

  applyFilters(): void {
    this.page = 0; // Reset to first page
    this.updateUrlAndSearch();
  }

  clearFilters(): void {
    this.priceMin = null;
    this.priceMax = null;
    this.categoryId = null;
    this.inStockOnly = false;
    this.page = 0;
    this.updateUrlAndSearch();
  }

  // PLP-style filter helpers
  toggleRating(value: string): void {
    if (this.selectedRatings.has(value)) {
      this.selectedRatings.delete(value);
    } else {
      this.selectedRatings.add(value);
    }
    // apply immediately for search
    this.applyFilters();
  }

  // Called when user clicks the Apply button inside filters (keeps existing applyFilters behaviour)
  onFilterApply(): void {
    this.applyFilters();
  }

  // Called by CLEAR ALL in the PLP sidebar
  onClearFilters(): void {
    this.selectedRatings.clear();
    this.clearFilters();
  }

  anyFilterApplied(): boolean {
    if (this.priceMin !== null || this.priceMax !== null) return true;
    if (this.selectedRatings && this.selectedRatings.size > 0) return true;
    if (this.inStockOnly) return true;
    if (this.categoryId !== null) return true;
    return false;
  }

  getPriceDisplay(product: SearchProduct): string {
    if (product.discountPrice && product.discountPrice < (product.basePrice || 0)) {
      return `₹${product.discountPrice} <del class="text-muted">₹${product.basePrice}</del>`;
    }
    return product.basePrice ? `₹${product.basePrice}` : 'Price not available';
  }

  getRatingStars(rating: number): number[] {
    return Array(Math.floor(rating)).fill(0);
  }

  getPaginationPages(): number[] {
    return Array(Math.min(5, this.totalPages)).fill(0);
  }

  navigateToProduct(productId: number): void {
    this.router.navigate(['/product', productId]);
  }
}
