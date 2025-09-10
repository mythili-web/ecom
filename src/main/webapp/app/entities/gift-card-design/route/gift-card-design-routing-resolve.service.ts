import { Injectable } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { Resolve, ActivatedRouteSnapshot, Router } from '@angular/router';
import { Observable, of, EMPTY } from 'rxjs';
import { mergeMap } from 'rxjs/operators';

import { IGiftCardDesign } from '../gift-card-design.model';
import { GiftCardDesignService } from '../service/gift-card-design.service';

@Injectable({ providedIn: 'root' })
export class GiftCardDesignRoutingResolveService implements Resolve<IGiftCardDesign | null> {
  constructor(protected service: GiftCardDesignService, protected router: Router) {}

  resolve(route: ActivatedRouteSnapshot): Observable<IGiftCardDesign | null | never> {
    const id = route.params['id'];
    if (id) {
      return this.service.find(id).pipe(
        mergeMap((giftCardDesign: HttpResponse<IGiftCardDesign>) => {
          if (giftCardDesign.body) {
            return of(giftCardDesign.body);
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
