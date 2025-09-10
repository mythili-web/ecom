import { Injectable } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { Resolve, ActivatedRouteSnapshot, Router } from '@angular/router';
import { Observable, of, EMPTY } from 'rxjs';
import { mergeMap } from 'rxjs/operators';

import { IGiftCard } from '../gift-card.model';
import { GiftCardService } from '../service/gift-card.service';

@Injectable({ providedIn: 'root' })
export class GiftCardRoutingResolveService implements Resolve<IGiftCard | null> {
  constructor(protected service: GiftCardService, protected router: Router) {}

  resolve(route: ActivatedRouteSnapshot): Observable<IGiftCard | null | never> {
    const id = route.params['id'];
    if (id) {
      return this.service.find(id).pipe(
        mergeMap((giftCard: HttpResponse<IGiftCard>) => {
          if (giftCard.body) {
            return of(giftCard.body);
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
