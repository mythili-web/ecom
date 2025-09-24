import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';

export interface SearchProduct {
  id: number;
  name: string;
  productAvailability: boolean;
  totalReviews?: number;
  basePrice?: number;
  discountPrice?: number;
  currency?: string;
  mediaUrl?: string;
  averageRating?: number;
}

export interface SearchFilters {
  query: string;
  page?: number;
  size?: number;
  sort?: string;
  priceMin?: number;
  priceMax?: number;
  categoryId?: number;
  inStockOnly?: boolean;
}

export interface SearchResult {
  products: SearchProduct[];
  totalElements: number;
  totalPages: number;
  currentPage: number;
  size: number;
}

@Injectable({
  providedIn: 'root',
})
export class SearchService {
  private readonly searchUrl = '/api/_search/products';
  private readonly LOCAL_STORAGE_COUNTRY_ID = 'countryId';

  constructor(private http: HttpClient) {}

  searchProducts(filters: SearchFilters): Observable<SearchResult> {
    let params = new HttpParams().set('query', filters.query || '');

    // Get countryId from localStorage
    const countryId = localStorage.getItem(this.LOCAL_STORAGE_COUNTRY_ID);
    if (countryId) {
      params = params.set('countryId', countryId);
    }

    if (filters.page !== undefined) {
      params = params.set('page', filters.page.toString());
    }
    if (filters.size !== undefined) {
      params = params.set('size', filters.size.toString());
    }
    if (filters.sort) {
      params = params.set('sort', filters.sort);
    }
    if (filters.priceMin !== undefined && filters.priceMin !== null) {
      params = params.set('priceMin', filters.priceMin.toString());
    }
    if (filters.priceMax !== undefined && filters.priceMax !== null) {
      params = params.set('priceMax', filters.priceMax.toString());
    }
    if (filters.categoryId !== undefined && filters.categoryId !== null) {
      params = params.set('categoryId', filters.categoryId.toString());
    }
    if (filters.inStockOnly) {
      params = params.set('inStockOnly', 'true');
    }

    return this.http.get<any>(this.searchUrl, { params }).pipe(
      map(response => ({
        products: response.output.content,
        totalElements: response.output.totalElements,
        totalPages: response.output.totalPages,
        currentPage: response.output.number,
        size: response.output.size,
      }))
    );
  }

  getSearchSuggestions(query: string): Observable<string[]> {
    // This would typically call a dedicated suggestions endpoint
    // For now, return a simple observable with mock suggestions
    return new Observable(observer => {
      if (query.length < 2) {
        observer.next([]);
        observer.complete();
        return;
      }

      // Mock suggestions - in a real app, this would come from the backend
      const suggestions = [query, `${query} accessories`, `${query} for men`, `${query} for women`, `${query} online`].slice(0, 5);

      observer.next(suggestions);
      observer.complete();
    });
  }
}
