import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { Subject, debounceTime, distinctUntilChanged } from 'rxjs';

import { SearchService, SearchProduct } from 'app/shared/search/search.service';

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

  // Search suggestions
  searchSuggestions: string[] = [];
  showSuggestions = false;

  private searchSubject = new Subject<string>();

  constructor(private route: ActivatedRoute, private router: Router, private searchService: SearchService) {}

  ngOnInit(): void {
    // Get search query from URL params
    this.route.queryParams.subscribe(params => {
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
    });

    // Setup debounced search for suggestions
    this.searchSubject.pipe(debounceTime(300), distinctUntilChanged()).subscribe(query => {
      if (query.length >= 2) {
        this.loadSearchSuggestions(query);
      } else {
        this.searchSuggestions = [];
        this.showSuggestions = false;
      }
    });
  }

  onSearchInput(event: any): void {
    const query = event.target.value;
    this.query = query;
    this.searchSubject.next(query);
  }

  onSearchSubmit(): void {
    if (this.query.trim()) {
      this.updateUrlAndSearch();
    }
  }

  selectSuggestion(suggestion: string): void {
    this.query = suggestion;
    this.showSuggestions = false;
    this.updateUrlAndSearch();
  }

  hideSuggestions(): void {
    setTimeout(() => (this.showSuggestions = false), 200);
  }

  private loadSearchSuggestions(query: string): void {
    this.searchService.getSearchSuggestions(query).subscribe(suggestions => {
      this.searchSuggestions = suggestions;
      this.showSuggestions = suggestions.length > 0;
    });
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
      next: (response: SearchProduct[]) => {
        this.products = response || [];
        this.totalElements = response?.length || 0;
        this.totalPages = Math.ceil((response?.length || 0) / this.size);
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

  getPriceDisplay(product: SearchProduct): string {
    if (product.discountPrice && product.discountPrice < (product.price || 0)) {
      return `₹${product.discountPrice} <del class="text-muted">₹${product.price}</del>`;
    }
    return product.price ? `₹${product.price}` : 'Price not available';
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
