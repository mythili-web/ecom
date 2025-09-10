import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';

import { IGiftCardDesign } from '../gift-card-design.model';

@Component({
  selector: 'sys-gift-card-design-detail',
  templateUrl: './gift-card-design-detail.component.html',
})
export class GiftCardDesignDetailComponent implements OnInit {
  giftCardDesign: IGiftCardDesign | null = null;

  constructor(protected activatedRoute: ActivatedRoute) {}

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ giftCardDesign }) => {
      this.giftCardDesign = giftCardDesign;
    });
  }

  previousState(): void {
    window.history.back();
  }
}
