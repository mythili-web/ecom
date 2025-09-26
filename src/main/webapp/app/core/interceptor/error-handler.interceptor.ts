import { Injectable } from '@angular/core';
import { HttpInterceptor, HttpRequest, HttpErrorResponse, HttpHandler, HttpEvent } from '@angular/common/http';
import { Observable } from 'rxjs';
import { tap } from 'rxjs/operators';

import { EventManager, EventWithContent } from 'app/core/util/event-manager.service';
import { ErrorService } from 'app/core/error/error.service';

@Injectable()
export class ErrorHandlerInterceptor implements HttpInterceptor {
  constructor(private eventManager: EventManager, private errorService: ErrorService) {}

  intercept(request: HttpRequest<any>, next: HttpHandler): Observable<HttpEvent<any>> {
    return next.handle(request).pipe(
      tap({
        next: () => {
          // on successful response clear any previous global backend/network error
          try {
            this.errorService.setGlobalError(null);
          } catch (e) {
            // ignore
          }
        },
        error: (err: HttpErrorResponse) => {
          if (!(err.status === 401 && (err.message === '' || err.url?.includes('api/account')))) {
            this.eventManager.broadcast(new EventWithContent('ecomApp.httpError', err));
          }
          // Also set a global error for network/backend failures so UI can show a friendly fallback
          const isNetworkOrServer = err.status === 0 || (err.status >= 500 && err.status < 600) || err.status === 504 || err.status === 502;
          if (isNetworkOrServer) {
            try {
              this.errorService.setGlobalError({ status: err.status, message: err.message || 'Backend unavailable' });
            } catch (e) {
              // ignore
            }
          }
        },
      })
    );
  }
}
