import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';

import { IShippingMethod } from '../shipping-method.model';

@Component({
  selector: 'sys-shipping-method-detail',
  templateUrl: './shipping-method-detail.component.html',
})
export class ShippingMethodDetailComponent implements OnInit {
  shippingMethod: IShippingMethod | null = null;

  constructor(protected activatedRoute: ActivatedRoute) {}

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ shippingMethod }) => {
      this.shippingMethod = shippingMethod;
    });
  }

  previousState(): void {
    window.history.back();
  }
}
