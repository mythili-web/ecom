import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';

import { IWishlistItem } from '../wishlist-item.model';

@Component({
  selector: 'sys-wishlist-item-detail',
  templateUrl: './wishlist-item-detail.component.html',
})
export class WishlistItemDetailComponent implements OnInit {
  wishlistItem: IWishlistItem | null = null;

  constructor(protected activatedRoute: ActivatedRoute) {}

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ wishlistItem }) => {
      this.wishlistItem = wishlistItem;
    });
  }

  previousState(): void {
    window.history.back();
  }
}
