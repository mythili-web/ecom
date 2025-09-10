import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';

import { IOrderAdjustment } from '../order-adjustment.model';

@Component({
  selector: 'sys-order-adjustment-detail',
  templateUrl: './order-adjustment-detail.component.html',
})
export class OrderAdjustmentDetailComponent implements OnInit {
  orderAdjustment: IOrderAdjustment | null = null;

  constructor(protected activatedRoute: ActivatedRoute) {}

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ orderAdjustment }) => {
      this.orderAdjustment = orderAdjustment;
    });
  }

  previousState(): void {
    window.history.back();
  }
}
