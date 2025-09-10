import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';

import { ICouponUsage } from '../coupon-usage.model';

@Component({
  selector: 'sys-coupon-usage-detail',
  templateUrl: './coupon-usage-detail.component.html',
})
export class CouponUsageDetailComponent implements OnInit {
  couponUsage: ICouponUsage | null = null;

  constructor(protected activatedRoute: ActivatedRoute) {}

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ couponUsage }) => {
      this.couponUsage = couponUsage;
    });
  }

  previousState(): void {
    window.history.back();
  }
}
