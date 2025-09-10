import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';

import { IReviewResponse } from '../review-response.model';
import { DataUtils } from 'app/core/util/data-util.service';

@Component({
  selector: 'sys-review-response-detail',
  templateUrl: './review-response-detail.component.html',
})
export class ReviewResponseDetailComponent implements OnInit {
  reviewResponse: IReviewResponse | null = null;

  constructor(protected dataUtils: DataUtils, protected activatedRoute: ActivatedRoute) {}

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ reviewResponse }) => {
      this.reviewResponse = reviewResponse;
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
