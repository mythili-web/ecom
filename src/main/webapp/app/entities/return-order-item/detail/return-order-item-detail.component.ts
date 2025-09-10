import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';

import { IReturnOrderItem } from '../return-order-item.model';

@Component({
  selector: 'sys-return-order-item-detail',
  templateUrl: './return-order-item-detail.component.html',
})
export class ReturnOrderItemDetailComponent implements OnInit {
  returnOrderItem: IReturnOrderItem | null = null;

  constructor(protected activatedRoute: ActivatedRoute) {}

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ returnOrderItem }) => {
      this.returnOrderItem = returnOrderItem;
    });
  }

  previousState(): void {
    window.history.back();
  }
}
