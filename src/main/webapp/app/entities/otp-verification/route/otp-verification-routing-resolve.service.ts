import { Injectable } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { Resolve, ActivatedRouteSnapshot, Router } from '@angular/router';
import { Observable, of, EMPTY } from 'rxjs';
import { mergeMap } from 'rxjs/operators';

import { IOtpVerification } from '../otp-verification.model';
import { OtpVerificationService } from '../service/otp-verification.service';

@Injectable({ providedIn: 'root' })
export class OtpVerificationRoutingResolveService implements Resolve<IOtpVerification | null> {
  constructor(protected service: OtpVerificationService, protected router: Router) {}

  resolve(route: ActivatedRouteSnapshot): Observable<IOtpVerification | null | never> {
    const id = route.params['id'];
    if (id) {
      return this.service.find(id).pipe(
        mergeMap((otpVerification: HttpResponse<IOtpVerification>) => {
          if (otpVerification.body) {
            return of(otpVerification.body);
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
