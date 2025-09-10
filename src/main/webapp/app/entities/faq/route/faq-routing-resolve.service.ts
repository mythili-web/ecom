import { Injectable } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { Resolve, ActivatedRouteSnapshot, Router } from '@angular/router';
import { Observable, of, EMPTY } from 'rxjs';
import { mergeMap } from 'rxjs/operators';

import { IFAQ } from '../faq.model';
import { FAQService } from '../service/faq.service';

@Injectable({ providedIn: 'root' })
export class FAQRoutingResolveService implements Resolve<IFAQ | null> {
  constructor(protected service: FAQService, protected router: Router) {}

  resolve(route: ActivatedRouteSnapshot): Observable<IFAQ | null | never> {
    const id = route.params['id'];
    if (id) {
      return this.service.find(id).pipe(
        mergeMap((fAQ: HttpResponse<IFAQ>) => {
          if (fAQ.body) {
            return of(fAQ.body);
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
