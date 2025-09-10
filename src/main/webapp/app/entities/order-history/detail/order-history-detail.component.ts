import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';

import { IOrderHistory } from '../order-history.model';
import { DataUtils } from 'app/core/util/data-util.service';

@Component({
  selector: 'sys-order-history-detail',
  templateUrl: './order-history-detail.component.html',
})
export class OrderHistoryDetailComponent implements OnInit {
  orderHistory: IOrderHistory | null = null;

  constructor(protected dataUtils: DataUtils, protected activatedRoute: ActivatedRoute) {}

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ orderHistory }) => {
      this.orderHistory = orderHistory;
    });
  }

  byteSize(base64String: string): string {
    return this.dataUtils.byteSize(base64String);
  }

  openFile(base64String: string, contentType: string | null | undefined): void {
    this.dataUtils.openFile(base64String, contentType);
  }

  previousState(): void {
    window.history.back();
  }
}
