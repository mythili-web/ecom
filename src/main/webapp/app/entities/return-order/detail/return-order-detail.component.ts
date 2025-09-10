import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';

import { IReturnOrder } from '../return-order.model';
import { DataUtils } from 'app/core/util/data-util.service';

@Component({
  selector: 'sys-return-order-detail',
  templateUrl: './return-order-detail.component.html',
})
export class ReturnOrderDetailComponent implements OnInit {
  returnOrder: IReturnOrder | null = null;

  constructor(protected dataUtils: DataUtils, protected activatedRoute: ActivatedRoute) {}

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ returnOrder }) => {
      this.returnOrder = returnOrder;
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
