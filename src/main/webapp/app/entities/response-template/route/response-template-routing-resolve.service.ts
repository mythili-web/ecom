import { Injectable } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { Resolve, ActivatedRouteSnapshot, Router } from '@angular/router';
import { Observable, of, EMPTY } from 'rxjs';
import { mergeMap } from 'rxjs/operators';

import { IResponseTemplate } from '../response-template.model';
import { ResponseTemplateService } from '../service/response-template.service';

@Injectable({ providedIn: 'root' })
export class ResponseTemplateRoutingResolveService implements Resolve<IResponseTemplate | null> {
  constructor(protected service: ResponseTemplateService, protected router: Router) {}

  resolve(route: ActivatedRouteSnapshot): Observable<IResponseTemplate | null | never> {
    const id = route.params['id'];
    if (id) {
      return this.service.find(id).pipe(
        mergeMap((responseTemplate: HttpResponse<IResponseTemplate>) => {
          if (responseTemplate.body) {
            return of(responseTemplate.body);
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
