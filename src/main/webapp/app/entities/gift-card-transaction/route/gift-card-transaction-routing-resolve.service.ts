import { Injectable } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { Resolve, ActivatedRouteSnapshot, Router } from '@angular/router';
import { Observable, of, EMPTY } from 'rxjs';
import { mergeMap } from 'rxjs/operators';

import { IGiftCardTransaction } from '../gift-card-transaction.model';
import { GiftCardTransactionService } from '../service/gift-card-transaction.service';

@Injectable({ providedIn: 'root' })
export class GiftCardTransactionRoutingResolveService implements Resolve<IGiftCardTransaction | null> {
  constructor(protected service: GiftCardTransactionService, protected router: Router) {}

  resolve(route: ActivatedRouteSnapshot): Observable<IGiftCardTransaction | null | never> {
    const id = route.params['id'];
    if (id) {
      return this.service.find(id).pipe(
        mergeMap((giftCardTransaction: HttpResponse<IGiftCardTransaction>) => {
          if (giftCardTransaction.body) {
            return of(giftCardTransaction.body);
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
