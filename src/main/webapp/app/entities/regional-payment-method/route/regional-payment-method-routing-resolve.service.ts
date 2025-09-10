import { Injectable } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { Resolve, ActivatedRouteSnapshot, Router } from '@angular/router';
import { Observable, of, EMPTY } from 'rxjs';
import { mergeMap } from 'rxjs/operators';

import { IRegionalPaymentMethod } from '../regional-payment-method.model';
import { RegionalPaymentMethodService } from '../service/regional-payment-method.service';

@Injectable({ providedIn: 'root' })
export class RegionalPaymentMethodRoutingResolveService implements Resolve<IRegionalPaymentMethod | null> {
  constructor(protected service: RegionalPaymentMethodService, protected router: Router) {}

  resolve(route: ActivatedRouteSnapshot): Observable<IRegionalPaymentMethod | null | never> {
    const id = route.params['id'];
    if (id) {
      return this.service.find(id).pipe(
        mergeMap((regionalPaymentMethod: HttpResponse<IRegionalPaymentMethod>) => {
          if (regionalPaymentMethod.body) {
            return of(regionalPaymentMethod.body);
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
