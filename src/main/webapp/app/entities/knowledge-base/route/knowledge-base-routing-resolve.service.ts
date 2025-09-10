import { Injectable } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { Resolve, ActivatedRouteSnapshot, Router } from '@angular/router';
import { Observable, of, EMPTY } from 'rxjs';
import { mergeMap } from 'rxjs/operators';

import { IKnowledgeBase } from '../knowledge-base.model';
import { KnowledgeBaseService } from '../service/knowledge-base.service';

@Injectable({ providedIn: 'root' })
export class KnowledgeBaseRoutingResolveService implements Resolve<IKnowledgeBase | null> {
  constructor(protected service: KnowledgeBaseService, protected router: Router) {}

  resolve(route: ActivatedRouteSnapshot): Observable<IKnowledgeBase | null | never> {
    const id = route.params['id'];
    if (id) {
      return this.service.find(id).pipe(
        mergeMap((knowledgeBase: HttpResponse<IKnowledgeBase>) => {
          if (knowledgeBase.body) {
            return of(knowledgeBase.body);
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
