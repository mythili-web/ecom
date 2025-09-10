import { Injectable } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { Resolve, ActivatedRouteSnapshot, Router } from '@angular/router';
import { Observable, of, EMPTY } from 'rxjs';
import { mergeMap } from 'rxjs/operators';

import { IOrderAdjustmentHistory } from '../order-adjustment-history.model';
import { OrderAdjustmentHistoryService } from '../service/order-adjustment-history.service';

@Injectable({ providedIn: 'root' })
export class OrderAdjustmentHistoryRoutingResolveService implements Resolve<IOrderAdjustmentHistory | null> {
  constructor(protected service: OrderAdjustmentHistoryService, protected router: Router) {}

  resolve(route: ActivatedRouteSnapshot): Observable<IOrderAdjustmentHistory | null | never> {
    const id = route.params['id'];
    if (id) {
      return this.service.find(id).pipe(
        mergeMap((orderAdjustmentHistory: HttpResponse<IOrderAdjustmentHistory>) => {
          if (orderAdjustmentHistory.body) {
            return of(orderAdjustmentHistory.body);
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
