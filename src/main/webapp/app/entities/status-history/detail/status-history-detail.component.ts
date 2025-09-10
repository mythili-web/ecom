import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';

import { IStatusHistory } from '../status-history.model';
import { DataUtils } from 'app/core/util/data-util.service';

@Component({
  selector: 'sys-status-history-detail',
  templateUrl: './status-history-detail.component.html',
})
export class StatusHistoryDetailComponent implements OnInit {
  statusHistory: IStatusHistory | null = null;

  constructor(protected dataUtils: DataUtils, protected activatedRoute: ActivatedRoute) {}

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ statusHistory }) => {
      this.statusHistory = statusHistory;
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
