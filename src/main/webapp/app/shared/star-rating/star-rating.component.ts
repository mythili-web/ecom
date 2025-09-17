import { Component, Input, Output, EventEmitter } from '@angular/core';
import { IconProp } from '@fortawesome/fontawesome-svg-core';

@Component({
  selector: 'sys-star-rating',
  templateUrl: './star-rating.component.html',
  styleUrls: ['./star-rating.component.scss'],
})
export class StarRatingComponent {
  @Input() rating: number = 0;
  @Input() maxRating: number = 5;
  @Input() readonly: boolean = false;
  @Input() size: 'sm' | 'md' | 'lg' = 'md';
  @Input() showValue: boolean = false;

  @Output() ratingChange = new EventEmitter<number>();

  get stars(): number[] {
    return Array(this.maxRating)
      .fill(0)
      .map((_, index) => index + 1);
  }

  getStarIcon(starNumber: number): IconProp {
    const rating = this.rating || 0;
    if (rating >= starNumber) {
      return ['fas', 'star'] as unknown as IconProp;
    } else if (rating >= starNumber - 0.5) {
      return ['fas', 'star-half-alt'] as unknown as IconProp;
    } else {
      return ['far', 'star'] as unknown as IconProp;
    }
  }

  getSizeClass(): string {
    switch (this.size) {
      case 'sm':
        return 'star-sm';
      case 'lg':
        return 'star-lg';
      default:
        return 'star-md';
    }
  }

  onStarClick(starNumber: number): void {
    if (!this.readonly) {
      this.rating = starNumber;
      this.ratingChange.emit(starNumber);
    }
  }

  onStarHover(starNumber: number): void {
    if (!this.readonly) {
      // Could implement hover effects here if needed
    }
  }
}
