import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';

import { IOrderAddress } from '../order-address.model';

@Component({
  selector: 'sys-order-address-detail',
  templateUrl: './order-address-detail.component.html',
})
export class OrderAddressDetailComponent implements OnInit {
  orderAddress: IOrderAddress | null = null;

  constructor(protected activatedRoute: ActivatedRoute) {}

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ orderAddress }) => {
      this.orderAddress = orderAddress;
    });
  }

  previousState(): void {
    window.history.back();
  }
}
