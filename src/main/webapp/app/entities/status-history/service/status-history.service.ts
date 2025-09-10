import { Injectable } from '@angular/core';
import { HttpClient, HttpResponse } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import dayjs from 'dayjs/esm';

import { isPresent } from 'app/core/util/operators';
import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { SearchWithPagination } from 'app/core/request/request.model';
import { IStatusHistory, NewStatusHistory } from '../status-history.model';

export type PartialUpdateStatusHistory = Partial<IStatusHistory> & Pick<IStatusHistory, 'id'>;

type RestOf<T extends IStatusHistory | NewStatusHistory> = Omit<T, 'changedAt' | 'createdDate' | 'modifiedDate'> & {
  changedAt?: string | null;
  createdDate?: string | null;
  modifiedDate?: string | null;
};

export type RestStatusHistory = RestOf<IStatusHistory>;

export type NewRestStatusHistory = RestOf<NewStatusHistory>;

export type PartialUpdateRestStatusHistory = RestOf<PartialUpdateStatusHistory>;

export type EntityResponseType = HttpResponse<IStatusHistory>;
export type EntityArrayResponseType = HttpResponse<IStatusHistory[]>;

@Injectable({ providedIn: 'root' })
export class StatusHistoryService {
  protected resourceUrl = this.applicationConfigService.getEndpointFor('api/status-histories');
  protected resourceSearchUrl = this.applicationConfigService.getEndpointFor('api/_search/status-histories');

  constructor(protected http: HttpClient, protected applicationConfigService: ApplicationConfigService) {}

  create(statusHistory: NewStatusHistory): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(statusHistory);
    return this.http
      .post<RestStatusHistory>(this.resourceUrl, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  update(statusHistory: IStatusHistory): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(statusHistory);
    return this.http
      .put<RestStatusHistory>(`${this.resourceUrl}/${this.getStatusHistoryIdentifier(statusHistory)}`, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  partialUpdate(statusHistory: PartialUpdateStatusHistory): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(statusHistory);
    return this.http
      .patch<RestStatusHistory>(`${this.resourceUrl}/${this.getStatusHistoryIdentifier(statusHistory)}`, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  find(id: number): Observable<EntityResponseType> {
    return this.http
      .get<RestStatusHistory>(`${this.resourceUrl}/${id}`, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  query(req?: any): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestStatusHistory[]>(this.resourceUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  delete(id: number): Observable<HttpResponse<{}>> {
    return this.http.delete(`${this.resourceUrl}/${id}`, { observe: 'response' });
  }

  search(req: SearchWithPagination): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestStatusHistory[]>(this.resourceSearchUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  getStatusHistoryIdentifier(statusHistory: Pick<IStatusHistory, 'id'>): number {
    return statusHistory.id;
  }

  compareStatusHistory(o1: Pick<IStatusHistory, 'id'> | null, o2: Pick<IStatusHistory, 'id'> | null): boolean {
    return o1 && o2 ? this.getStatusHistoryIdentifier(o1) === this.getStatusHistoryIdentifier(o2) : o1 === o2;
  }

  addStatusHistoryToCollectionIfMissing<Type extends Pick<IStatusHistory, 'id'>>(
    statusHistoryCollection: Type[],
    ...statusHistoriesToCheck: (Type | null | undefined)[]
  ): Type[] {
    const statusHistories: Type[] = statusHistoriesToCheck.filter(isPresent);
    if (statusHistories.length > 0) {
      const statusHistoryCollectionIdentifiers = statusHistoryCollection.map(
        statusHistoryItem => this.getStatusHistoryIdentifier(statusHistoryItem)!
      );
      const statusHistoriesToAdd = statusHistories.filter(statusHistoryItem => {
        const statusHistoryIdentifier = this.getStatusHistoryIdentifier(statusHistoryItem);
        if (statusHistoryCollectionIdentifiers.includes(statusHistoryIdentifier)) {
          return false;
        }
        statusHistoryCollectionIdentifiers.push(statusHistoryIdentifier);
        return true;
      });
      return [...statusHistoriesToAdd, ...statusHistoryCollection];
    }
    return statusHistoryCollection;
  }

  protected convertDateFromClient<T extends IStatusHistory | NewStatusHistory | PartialUpdateStatusHistory>(statusHistory: T): RestOf<T> {
    return {
      ...statusHistory,
      changedAt: statusHistory.changedAt?.toJSON() ?? null,
      createdDate: statusHistory.createdDate?.toJSON() ?? null,
      modifiedDate: statusHistory.modifiedDate?.toJSON() ?? null,
    };
  }

  protected convertDateFromServer(restStatusHistory: RestStatusHistory): IStatusHistory {
    return {
      ...restStatusHistory,
      changedAt: restStatusHistory.changedAt ? dayjs(restStatusHistory.changedAt) : undefined,
      createdDate: restStatusHistory.createdDate ? dayjs(restStatusHistory.createdDate) : undefined,
      modifiedDate: restStatusHistory.modifiedDate ? dayjs(restStatusHistory.modifiedDate) : undefined,
    };
  }

  protected convertResponseFromServer(res: HttpResponse<RestStatusHistory>): HttpResponse<IStatusHistory> {
    return res.clone({
      body: res.body ? this.convertDateFromServer(res.body) : null,
    });
  }

  protected convertResponseArrayFromServer(res: HttpResponse<RestStatusHistory[]>): HttpResponse<IStatusHistory[]> {
    return res.clone({
      body: res.body ? res.body.map(item => this.convertDateFromServer(item)) : null,
    });
  }
}
