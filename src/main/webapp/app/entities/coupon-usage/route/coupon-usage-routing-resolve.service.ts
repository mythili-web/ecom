import { Injectable } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { Resolve, ActivatedRouteSnapshot, Router } from '@angular/router';
import { Observable, of, EMPTY } from 'rxjs';
import { mergeMap } from 'rxjs/operators';

import { ICouponUsage } from '../coupon-usage.model';
import { CouponUsageService } from '../service/coupon-usage.service';

@Injectable({ providedIn: 'root' })
export class CouponUsageRoutingResolveService implements Resolve<ICouponUsage | null> {
  constructor(protected service: CouponUsageService, protected router: Router) {}

  resolve(route: ActivatedRouteSnapshot): Observable<ICouponUsage | null | never> {
    const id = route.params['id'];
    if (id) {
      return this.service.find(id).pipe(
        mergeMap((couponUsage: HttpResponse<ICouponUsage>) => {
          if (couponUsage.body) {
            return of(couponUsage.body);
          } else {
            this.router.navigate(['404']);
            return EMPTY;
          }
        })
      );
    }
    return of(null);
  }
}
