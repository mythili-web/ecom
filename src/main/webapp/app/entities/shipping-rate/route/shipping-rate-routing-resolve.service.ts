import { Injectable } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { Resolve, ActivatedRouteSnapshot, Router } from '@angular/router';
import { Observable, of, EMPTY } from 'rxjs';
import { mergeMap } from 'rxjs/operators';

import { IShippingRate } from '../shipping-rate.model';
import { ShippingRateService } from '../service/shipping-rate.service';

@Injectable({ providedIn: 'root' })
export class ShippingRateRoutingResolveService implements Resolve<IShippingRate | null> {
  constructor(protected service: ShippingRateService, protected router: Router) {}

  resolve(route: ActivatedRouteSnapshot): Observable<IShippingRate | null | never> {
    const id = route.params['id'];
    if (id) {
      return this.service.find(id).pipe(
        mergeMap((shippingRate: HttpResponse<IShippingRate>) => {
          if (shippingRate.body) {
            return of(shippingRate.body);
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
