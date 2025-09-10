import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';

import { IGiftCard } from '../gift-card.model';

@Component({
  selector: 'sys-gift-card-detail',
  templateUrl: './gift-card-detail.component.html',
})
export class GiftCardDetailComponent implements OnInit {
  giftCard: IGiftCard | null = null;

  constructor(protected activatedRoute: ActivatedRoute) {}

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ giftCard }) => {
      this.giftCard = giftCard;
    });
  }

  previousState(): void {
    window.history.back();
  }
}
