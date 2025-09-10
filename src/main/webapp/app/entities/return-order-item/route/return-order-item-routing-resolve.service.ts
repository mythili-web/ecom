import { Injectable } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { Resolve, ActivatedRouteSnapshot, Router } from '@angular/router';
import { Observable, of, EMPTY } from 'rxjs';
import { mergeMap } from 'rxjs/operators';

import { IReturnOrderItem } from '../return-order-item.model';
import { ReturnOrderItemService } from '../service/return-order-item.service';

@Injectable({ providedIn: 'root' })
export class ReturnOrderItemRoutingResolveService implements Resolve<IReturnOrderItem | null> {
  constructor(protected service: ReturnOrderItemService, protected router: Router) {}

  resolve(route: ActivatedRouteSnapshot): Observable<IReturnOrderItem | null | never> {
    const id = route.params['id'];
    if (id) {
      return this.service.find(id).pipe(
        mergeMap((returnOrderItem: HttpResponse<IReturnOrderItem>) => {
          if (returnOrderItem.body) {
            return of(returnOrderItem.body);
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
