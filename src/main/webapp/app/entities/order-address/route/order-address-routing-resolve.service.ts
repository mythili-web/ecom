import { Injectable } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { Resolve, ActivatedRouteSnapshot, Router } from '@angular/router';
import { Observable, of, EMPTY } from 'rxjs';
import { mergeMap } from 'rxjs/operators';

import { IOrderAddress } from '../order-address.model';
import { OrderAddressService } from '../service/order-address.service';

@Injectable({ providedIn: 'root' })
export class OrderAddressRoutingResolveService implements Resolve<IOrderAddress | null> {
  constructor(protected service: OrderAddressService, protected router: Router) {}

  resolve(route: ActivatedRouteSnapshot): Observable<IOrderAddress | null | never> {
    const id = route.params['id'];
    if (id) {
      return this.service.find(id).pipe(
        mergeMap((orderAddress: HttpResponse<IOrderAddress>) => {
          if (orderAddress.body) {
            return of(orderAddress.body);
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
