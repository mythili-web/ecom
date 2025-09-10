import { Injectable } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { Resolve, ActivatedRouteSnapshot, Router } from '@angular/router';
import { Observable, of, EMPTY } from 'rxjs';
import { mergeMap } from 'rxjs/operators';

import { IReviewResponse } from '../review-response.model';
import { ReviewResponseService } from '../service/review-response.service';

@Injectable({ providedIn: 'root' })
export class ReviewResponseRoutingResolveService implements Resolve<IReviewResponse | null> {
  constructor(protected service: ReviewResponseService, protected router: Router) {}

  resolve(route: ActivatedRouteSnapshot): Observable<IReviewResponse | null | never> {
    const id = route.params['id'];
    if (id) {
      return this.service.find(id).pipe(
        mergeMap((reviewResponse: HttpResponse<IReviewResponse>) => {
          if (reviewResponse.body) {
            return of(reviewResponse.body);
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
