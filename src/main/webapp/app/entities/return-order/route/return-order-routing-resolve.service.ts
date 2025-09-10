import { Injectable } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { Resolve, ActivatedRouteSnapshot, Router } from '@angular/router';
import { Observable, of, EMPTY } from 'rxjs';
import { mergeMap } from 'rxjs/operators';

import { IReturnOrder } from '../return-order.model';
import { ReturnOrderService } from '../service/return-order.service';

@Injectable({ providedIn: 'root' })
export class ReturnOrderRoutingResolveService implements Resolve<IReturnOrder | null> {
  constructor(protected service: ReturnOrderService, protected router: Router) {}

  resolve(route: ActivatedRouteSnapshot): Observable<IReturnOrder | null | never> {
    const id = route.params['id'];
    if (id) {
      return this.service.find(id).pipe(
        mergeMap((returnOrder: HttpResponse<IReturnOrder>) => {
          if (returnOrder.body) {
            return of(returnOrder.body);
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
