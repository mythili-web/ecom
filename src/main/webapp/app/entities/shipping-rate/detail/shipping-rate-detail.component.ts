import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';

import { IShippingRate } from '../shipping-rate.model';

@Component({
  selector: 'sys-shipping-rate-detail',
  templateUrl: './shipping-rate-detail.component.html',
})
export class ShippingRateDetailComponent implements OnInit {
  shippingRate: IShippingRate | null = null;

  constructor(protected activatedRoute: ActivatedRoute) {}

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ shippingRate }) => {
      this.shippingRate = shippingRate;
    });
  }

  previousState(): void {
    window.history.back();
  }
}
