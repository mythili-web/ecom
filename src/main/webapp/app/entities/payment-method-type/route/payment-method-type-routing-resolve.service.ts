import { Injectable } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { Resolve, ActivatedRouteSnapshot, Router } from '@angular/router';
import { Observable, of, EMPTY } from 'rxjs';
import { mergeMap } from 'rxjs/operators';

import { IPaymentMethodType } from '../payment-method-type.model';
import { PaymentMethodTypeService } from '../service/payment-method-type.service';

@Injectable({ providedIn: 'root' })
export class PaymentMethodTypeRoutingResolveService implements Resolve<IPaymentMethodType | null> {
  constructor(protected service: PaymentMethodTypeService, protected router: Router) {}

  resolve(route: ActivatedRouteSnapshot): Observable<IPaymentMethodType | null | never> {
    const id = route.params['id'];
    if (id) {
      return this.service.find(id).pipe(
        mergeMap((paymentMethodType: HttpResponse<IPaymentMethodType>) => {
          if (paymentMethodType.body) {
            return of(paymentMethodType.body);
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
