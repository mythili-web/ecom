import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';

import { IPaymentGateway } from '../payment-gateway.model';

@Component({
  selector: 'sys-payment-gateway-detail',
  templateUrl: './payment-gateway-detail.component.html',
})
export class PaymentGatewayDetailComponent implements OnInit {
  paymentGateway: IPaymentGateway | null = null;

  constructor(protected activatedRoute: ActivatedRoute) {}

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ paymentGateway }) => {
      this.paymentGateway = paymentGateway;
    });
  }

  previousState(): void {
    window.history.back();
  }
}
