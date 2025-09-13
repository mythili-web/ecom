import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { HttpClient } from '@angular/common/http';
import { PDP_CONSTANTS } from './pdp.constants';

@Component({
  selector: 'app-pdp',
  templateUrl: './pdp.component.html',
  styleUrls: ['./pdp.component.scss'],
})
export class PdpComponent implements OnInit {
  productId: string | null = null;
  countryId: string | null = null;
  product: any = null;
  loading = true;
  error = '';

  constructor(private route: ActivatedRoute, private http: HttpClient) {}

  ngOnInit(): void {
    this.productId = this.route.snapshot.paramMap.get('productId');
    this.countryId = localStorage.getItem(PDP_CONSTANTS.LOCAL_STORAGE_COUNTRY_ID) || null;
    if (!this.countryId) {
      // fallback to cookie/session if needed
      this.countryId = this.getCountryIdFromCookieOrSession();
    }
    if (this.productId && this.countryId) {
      this.fetchProductDetails();
    } else {
      this.error = 'Product or Country not found.';
      this.loading = false;
    }
  }

  fetchProductDetails(): void {
    this.loading = true;
    this.http.get(`${PDP_CONSTANTS.API_URL}?productId=${this.productId}&countryId=${this.countryId}`).subscribe({
      next: (res: any) => {
        if (res.statusCode === 200) {
          this.product = res.output;
        } else {
          this.error = res.message || 'Error fetching product details.';
        }
        this.loading = false;
      },
      error: () => {
        this.error = 'Error fetching product details.';
        this.loading = false;
      },
    });
  }

  getCountryIdFromCookieOrSession(): string | null {
    // Implement cookie/session logic if needed
    return null;
  }

  getStarsArray(rating: number): number[] {
    return Array(5)
      .fill(0)
      .map((_, i) => (i < Math.round(rating) ? 1 : 0));
  }
}
