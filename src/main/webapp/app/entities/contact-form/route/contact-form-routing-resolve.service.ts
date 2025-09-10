import { Injectable } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { Resolve, ActivatedRouteSnapshot, Router } from '@angular/router';
import { Observable, of, EMPTY } from 'rxjs';
import { mergeMap } from 'rxjs/operators';

import { IContactForm } from '../contact-form.model';
import { ContactFormService } from '../service/contact-form.service';

@Injectable({ providedIn: 'root' })
export class ContactFormRoutingResolveService implements Resolve<IContactForm | null> {
  constructor(protected service: ContactFormService, protected router: Router) {}

  resolve(route: ActivatedRouteSnapshot): Observable<IContactForm | null | never> {
    const id = route.params['id'];
    if (id) {
      return this.service.find(id).pipe(
        mergeMap((contactForm: HttpResponse<IContactForm>) => {
          if (contactForm.body) {
            return of(contactForm.body);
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
