import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';

import { IOrderAdjustmentHistory } from '../order-adjustment-history.model';

@Component({
  selector: 'sys-order-adjustment-history-detail',
  templateUrl: './order-adjustment-history-detail.component.html',
})
export class OrderAdjustmentHistoryDetailComponent implements OnInit {
  orderAdjustmentHistory: IOrderAdjustmentHistory | null = null;

  constructor(protected activatedRoute: ActivatedRoute) {}

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ orderAdjustmentHistory }) => {
      this.orderAdjustmentHistory = orderAdjustmentHistory;
    });
  }

  previousState(): void {
    window.history.back();
  }
}
