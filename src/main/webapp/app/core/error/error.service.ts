import { Injectable } from '@angular/core';
import { BehaviorSubject, Observable } from 'rxjs';

export interface GlobalHttpError {
  status?: number;
  message?: string;
}

@Injectable({ providedIn: 'root' })
export class ErrorService {
  private globalError$ = new BehaviorSubject<GlobalHttpError | null>(null);

  setGlobalError(err: GlobalHttpError | null): void {
    this.globalError$.next(err);
  }

  getGlobalError(): Observable<GlobalHttpError | null> {
    return this.globalError$.asObservable();
  }

  // synchronous getter (safe because BehaviorSubject holds the last value)
  getCurrentError(): GlobalHttpError | null {
    return this.globalError$.getValue();
  }
}
