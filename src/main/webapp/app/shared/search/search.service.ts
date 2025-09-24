import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface SearchProduct {
  id: number;
  name: string;
  description?: string;
  shortDescription?: string;
  sku: string;
  barcode?: string;
  price?: number;
  discountPrice?: number;
  weight?: number;
  dimensions?: string;
  isActive?: boolean;
  isFeatured?: boolean;
  isDigital?: boolean;
  isVirtual?: boolean;
  allowBackorder?: boolean;
  trackQuantity?: boolean;
  minimumQuantity?: number;
  maximumQuantity?: number;
  stockStatus?: string;
  visibility?: string;
  metaTitle?: string;
  metaDescription?: string;
  metaKeywords?: string;
  tags?: string;
  averageRating?: number;
  totalReviews?: number;
  totalSales?: number;
  createdDate?: string;
  modifiedDate?: string;
  category?: any;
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

@Injectable({
  providedIn: 'root',
})
export class SearchService {
  private readonly searchUrl = '/api/_search/products';

  constructor(private http: HttpClient) {}

  searchProducts(filters: SearchFilters): Observable<SearchProduct[]> {
    let params = new HttpParams().set('query', filters.query || '');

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

    return this.http.get<SearchProduct[]>(this.searchUrl, { params });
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
