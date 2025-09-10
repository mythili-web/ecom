import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';

import { IRegionalPaymentMethod } from '../regional-payment-method.model';

@Component({
  selector: 'sys-regional-payment-method-detail',
  templateUrl: './regional-payment-method-detail.component.html',
})
export class RegionalPaymentMethodDetailComponent implements OnInit {
  regionalPaymentMethod: IRegionalPaymentMethod | null = null;

  constructor(protected activatedRoute: ActivatedRoute) {}

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ regionalPaymentMethod }) => {
      this.regionalPaymentMethod = regionalPaymentMethod;
    });
  }

  previousState(): void {
    window.history.back();
  }
}
