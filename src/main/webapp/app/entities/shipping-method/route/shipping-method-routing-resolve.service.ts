import { Injectable } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { Resolve, ActivatedRouteSnapshot, Router } from '@angular/router';
import { Observable, of, EMPTY } from 'rxjs';
import { mergeMap } from 'rxjs/operators';

import { IShippingMethod } from '../shipping-method.model';
import { ShippingMethodService } from '../service/shipping-method.service';

@Injectable({ providedIn: 'root' })
export class ShippingMethodRoutingResolveService implements Resolve<IShippingMethod | null> {
  constructor(protected service: ShippingMethodService, protected router: Router) {}

  resolve(route: ActivatedRouteSnapshot): Observable<IShippingMethod | null | never> {
    const id = route.params['id'];
    if (id) {
      return this.service.find(id).pipe(
        mergeMap((shippingMethod: HttpResponse<IShippingMethod>) => {
          if (shippingMethod.body) {
            return of(shippingMethod.body);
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
