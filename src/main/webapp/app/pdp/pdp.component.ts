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
  getEmbedUrl(url: string): string {
    // If YouTube URL, convert to embed format
    const ytMatch = url.match(/(?:youtube\.com\/watch\?v=|youtu\.be\/)([\w-]+)/);
    if (ytMatch) {
      return `https://www.youtube.com/embed/${ytMatch[1]}`;
    }
    return url;
  }
  productId: string | null = null;
  countryId: string | null = null;
  product: any = null;
  mediaList: any[] = [];
  selectedMediaIndex: number = 0;
  thumbnailStart: number = 0;
  thumbnailVisibleCount: number = 5;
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
          this.prepareMediaList();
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

  prepareMediaList(): void {
    if (this.product && this.product.media) {
      this.mediaList = this.product.media.filter((m: any) => m.mediaType === 'IMAGE' || m.mediaType === 'VIDEO');
      const mainIdx = this.mediaList.findIndex((m: any) => m.isMain);
      this.selectedMediaIndex = mainIdx >= 0 ? mainIdx : 0;
    } else {
      this.mediaList = [];
      this.selectedMediaIndex = 0;
    }
    this.thumbnailStart = 0;
  }

  selectMedia(idx: number): void {
    this.selectedMediaIndex = idx;
  }

  scrollThumbnails(direction: 'up' | 'down'): void {
    if (direction === 'up' && this.thumbnailStart > 0) {
      this.thumbnailStart--;
    } else if (direction === 'down' && this.thumbnailStart + this.thumbnailVisibleCount < this.mediaList.length) {
      this.thumbnailStart++;
    }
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
