import { Injectable } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { Resolve, ActivatedRouteSnapshot, Router } from '@angular/router';
import { Observable, of, EMPTY } from 'rxjs';
import { mergeMap } from 'rxjs/operators';

import { ISearchQuery } from '../search-query.model';
import { SearchQueryService } from '../service/search-query.service';

@Injectable({ providedIn: 'root' })
export class SearchQueryRoutingResolveService implements Resolve<ISearchQuery | null> {
  constructor(protected service: SearchQueryService, protected router: Router) {}

  resolve(route: ActivatedRouteSnapshot): Observable<ISearchQuery | null | never> {
    const id = route.params['id'];
    if (id) {
      return this.service.find(id).pipe(
        mergeMap((searchQuery: HttpResponse<ISearchQuery>) => {
          if (searchQuery.body) {
            return of(searchQuery.body);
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
