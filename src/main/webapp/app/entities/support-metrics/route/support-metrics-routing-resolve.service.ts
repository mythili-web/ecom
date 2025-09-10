import { Injectable } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { Resolve, ActivatedRouteSnapshot, Router } from '@angular/router';
import { Observable, of, EMPTY } from 'rxjs';
import { mergeMap } from 'rxjs/operators';

import { ISupportMetrics } from '../support-metrics.model';
import { SupportMetricsService } from '../service/support-metrics.service';

@Injectable({ providedIn: 'root' })
export class SupportMetricsRoutingResolveService implements Resolve<ISupportMetrics | null> {
  constructor(protected service: SupportMetricsService, protected router: Router) {}

  resolve(route: ActivatedRouteSnapshot): Observable<ISupportMetrics | null | never> {
    const id = route.params['id'];
    if (id) {
      return this.service.find(id).pipe(
        mergeMap((supportMetrics: HttpResponse<ISupportMetrics>) => {
          if (supportMetrics.body) {
            return of(supportMetrics.body);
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
