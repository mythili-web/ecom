import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';

import { IDeliveryAttempt } from '../delivery-attempt.model';
import { DataUtils } from 'app/core/util/data-util.service';

@Component({
  selector: 'sys-delivery-attempt-detail',
  templateUrl: './delivery-attempt-detail.component.html',
})
export class DeliveryAttemptDetailComponent implements OnInit {
  deliveryAttempt: IDeliveryAttempt | null = null;

  constructor(protected dataUtils: DataUtils, protected activatedRoute: ActivatedRoute) {}

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ deliveryAttempt }) => {
      this.deliveryAttempt = deliveryAttempt;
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
