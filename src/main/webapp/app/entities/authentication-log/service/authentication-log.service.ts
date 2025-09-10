import { Injectable } from '@angular/core';
import { HttpClient, HttpResponse } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import dayjs from 'dayjs/esm';

import { isPresent } from 'app/core/util/operators';
import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { SearchWithPagination } from 'app/core/request/request.model';
import { IAuthenticationLog, NewAuthenticationLog } from '../authentication-log.model';

export type PartialUpdateAuthenticationLog = Partial<IAuthenticationLog> & Pick<IAuthenticationLog, 'id'>;

type RestOf<T extends IAuthenticationLog | NewAuthenticationLog> = Omit<
  T,
  'attemptedAt' | 'completedAt' | 'createdDate' | 'modifiedDate'
> & {
  attemptedAt?: string | null;
  completedAt?: string | null;
  createdDate?: string | null;
  modifiedDate?: string | null;
};

export type RestAuthenticationLog = RestOf<IAuthenticationLog>;

export type NewRestAuthenticationLog = RestOf<NewAuthenticationLog>;

export type PartialUpdateRestAuthenticationLog = RestOf<PartialUpdateAuthenticationLog>;

export type EntityResponseType = HttpResponse<IAuthenticationLog>;
export type EntityArrayResponseType = HttpResponse<IAuthenticationLog[]>;

@Injectable({ providedIn: 'root' })
export class AuthenticationLogService {
  protected resourceUrl = this.applicationConfigService.getEndpointFor('api/authentication-logs');
  protected resourceSearchUrl = this.applicationConfigService.getEndpointFor('api/_search/authentication-logs');

  constructor(protected http: HttpClient, protected applicationConfigService: ApplicationConfigService) {}

  create(authenticationLog: NewAuthenticationLog): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(authenticationLog);
    return this.http
      .post<RestAuthenticationLog>(this.resourceUrl, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  update(authenticationLog: IAuthenticationLog): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(authenticationLog);
    return this.http
      .put<RestAuthenticationLog>(`${this.resourceUrl}/${this.getAuthenticationLogIdentifier(authenticationLog)}`, copy, {
        observe: 'response',
      })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  partialUpdate(authenticationLog: PartialUpdateAuthenticationLog): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(authenticationLog);
    return this.http
      .patch<RestAuthenticationLog>(`${this.resourceUrl}/${this.getAuthenticationLogIdentifier(authenticationLog)}`, copy, {
        observe: 'response',
      })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  find(id: number): Observable<EntityResponseType> {
    return this.http
      .get<RestAuthenticationLog>(`${this.resourceUrl}/${id}`, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  query(req?: any): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestAuthenticationLog[]>(this.resourceUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  delete(id: number): Observable<HttpResponse<{}>> {
    return this.http.delete(`${this.resourceUrl}/${id}`, { observe: 'response' });
  }

  search(req: SearchWithPagination): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestAuthenticationLog[]>(this.resourceSearchUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  getAuthenticationLogIdentifier(authenticationLog: Pick<IAuthenticationLog, 'id'>): number {
    return authenticationLog.id;
  }

  compareAuthenticationLog(o1: Pick<IAuthenticationLog, 'id'> | null, o2: Pick<IAuthenticationLog, 'id'> | null): boolean {
    return o1 && o2 ? this.getAuthenticationLogIdentifier(o1) === this.getAuthenticationLogIdentifier(o2) : o1 === o2;
  }

  addAuthenticationLogToCollectionIfMissing<Type extends Pick<IAuthenticationLog, 'id'>>(
    authenticationLogCollection: Type[],
    ...authenticationLogsToCheck: (Type | null | undefined)[]
  ): Type[] {
    const authenticationLogs: Type[] = authenticationLogsToCheck.filter(isPresent);
    if (authenticationLogs.length > 0) {
      const authenticationLogCollectionIdentifiers = authenticationLogCollection.map(
        authenticationLogItem => this.getAuthenticationLogIdentifier(authenticationLogItem)!
      );
      const authenticationLogsToAdd = authenticationLogs.filter(authenticationLogItem => {
        const authenticationLogIdentifier = this.getAuthenticationLogIdentifier(authenticationLogItem);
        if (authenticationLogCollectionIdentifiers.includes(authenticationLogIdentifier)) {
          return false;
        }
        authenticationLogCollectionIdentifiers.push(authenticationLogIdentifier);
        return true;
      });
      return [...authenticationLogsToAdd, ...authenticationLogCollection];
    }
    return authenticationLogCollection;
  }

  protected convertDateFromClient<T extends IAuthenticationLog | NewAuthenticationLog | PartialUpdateAuthenticationLog>(
    authenticationLog: T
  ): RestOf<T> {
    return {
      ...authenticationLog,
      attemptedAt: authenticationLog.attemptedAt?.toJSON() ?? null,
      completedAt: authenticationLog.completedAt?.toJSON() ?? null,
      createdDate: authenticationLog.createdDate?.toJSON() ?? null,
      modifiedDate: authenticationLog.modifiedDate?.toJSON() ?? null,
    };
  }

  protected convertDateFromServer(restAuthenticationLog: RestAuthenticationLog): IAuthenticationLog {
    return {
      ...restAuthenticationLog,
      attemptedAt: restAuthenticationLog.attemptedAt ? dayjs(restAuthenticationLog.attemptedAt) : undefined,
      completedAt: restAuthenticationLog.completedAt ? dayjs(restAuthenticationLog.completedAt) : undefined,
      createdDate: restAuthenticationLog.createdDate ? dayjs(restAuthenticationLog.createdDate) : undefined,
      modifiedDate: restAuthenticationLog.modifiedDate ? dayjs(restAuthenticationLog.modifiedDate) : undefined,
    };
  }

  protected convertResponseFromServer(res: HttpResponse<RestAuthenticationLog>): HttpResponse<IAuthenticationLog> {
    return res.clone({
      body: res.body ? this.convertDateFromServer(res.body) : null,
    });
  }

  protected convertResponseArrayFromServer(res: HttpResponse<RestAuthenticationLog[]>): HttpResponse<IAuthenticationLog[]> {
    return res.clone({
      body: res.body ? res.body.map(item => this.convertDateFromServer(item)) : null,
    });
  }
}
