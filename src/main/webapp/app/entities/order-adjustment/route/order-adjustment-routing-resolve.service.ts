import { Injectable } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { Resolve, ActivatedRouteSnapshot, Router } from '@angular/router';
import { Observable, of, EMPTY } from 'rxjs';
import { mergeMap } from 'rxjs/operators';

import { IOrderAdjustment } from '../order-adjustment.model';
import { OrderAdjustmentService } from '../service/order-adjustment.service';

@Injectable({ providedIn: 'root' })
export class OrderAdjustmentRoutingResolveService implements Resolve<IOrderAdjustment | null> {
  constructor(protected service: OrderAdjustmentService, protected router: Router) {}

  resolve(route: ActivatedRouteSnapshot): Observable<IOrderAdjustment | null | never> {
    const id = route.params['id'];
    if (id) {
      return this.service.find(id).pipe(
        mergeMap((orderAdjustment: HttpResponse<IOrderAdjustment>) => {
          if (orderAdjustment.body) {
            return of(orderAdjustment.body);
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
