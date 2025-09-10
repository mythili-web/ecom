import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';

import { IGiftCardTransaction } from '../gift-card-transaction.model';

@Component({
  selector: 'sys-gift-card-transaction-detail',
  templateUrl: './gift-card-transaction-detail.component.html',
})
export class GiftCardTransactionDetailComponent implements OnInit {
  giftCardTransaction: IGiftCardTransaction | null = null;

  constructor(protected activatedRoute: ActivatedRoute) {}

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ giftCardTransaction }) => {
      this.giftCardTransaction = giftCardTransaction;
    });
  }

  previousState(): void {
    window.history.back();
  }
}
