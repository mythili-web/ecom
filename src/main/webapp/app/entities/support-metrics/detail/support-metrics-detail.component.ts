import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';

import { ISupportMetrics } from '../support-metrics.model';

@Component({
  selector: 'sys-support-metrics-detail',
  templateUrl: './support-metrics-detail.component.html',
})
export class SupportMetricsDetailComponent implements OnInit {
  supportMetrics: ISupportMetrics | null = null;

  constructor(protected activatedRoute: ActivatedRoute) {}

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ supportMetrics }) => {
      this.supportMetrics = supportMetrics;
    });
  }

  previousState(): void {
    window.history.back();
  }
}
