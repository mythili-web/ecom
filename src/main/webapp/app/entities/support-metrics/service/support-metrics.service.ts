import { Injectable } from '@angular/core';
import { HttpClient, HttpResponse } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import dayjs from 'dayjs/esm';

import { isPresent } from 'app/core/util/operators';
import { DATE_FORMAT } from 'app/config/input.constants';
import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { SearchWithPagination } from 'app/core/request/request.model';
import { ISupportMetrics, NewSupportMetrics } from '../support-metrics.model';

export type PartialUpdateSupportMetrics = Partial<ISupportMetrics> & Pick<ISupportMetrics, 'id'>;

type RestOf<T extends ISupportMetrics | NewSupportMetrics> = Omit<T, 'metricDate' | 'createdDate'> & {
  metricDate?: string | null;
  createdDate?: string | null;
};

export type RestSupportMetrics = RestOf<ISupportMetrics>;

export type NewRestSupportMetrics = RestOf<NewSupportMetrics>;

export type PartialUpdateRestSupportMetrics = RestOf<PartialUpdateSupportMetrics>;

export type EntityResponseType = HttpResponse<ISupportMetrics>;
export type EntityArrayResponseType = HttpResponse<ISupportMetrics[]>;

@Injectable({ providedIn: 'root' })
export class SupportMetricsService {
  protected resourceUrl = this.applicationConfigService.getEndpointFor('api/support-metrics');
  protected resourceSearchUrl = this.applicationConfigService.getEndpointFor('api/_search/support-metrics');

  constructor(protected http: HttpClient, protected applicationConfigService: ApplicationConfigService) {}

  create(supportMetrics: NewSupportMetrics): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(supportMetrics);
    return this.http
      .post<RestSupportMetrics>(this.resourceUrl, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  update(supportMetrics: ISupportMetrics): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(supportMetrics);
    return this.http
      .put<RestSupportMetrics>(`${this.resourceUrl}/${this.getSupportMetricsIdentifier(supportMetrics)}`, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  partialUpdate(supportMetrics: PartialUpdateSupportMetrics): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(supportMetrics);
    return this.http
      .patch<RestSupportMetrics>(`${this.resourceUrl}/${this.getSupportMetricsIdentifier(supportMetrics)}`, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  find(id: number): Observable<EntityResponseType> {
    return this.http
      .get<RestSupportMetrics>(`${this.resourceUrl}/${id}`, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  query(req?: any): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestSupportMetrics[]>(this.resourceUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  delete(id: number): Observable<HttpResponse<{}>> {
    return this.http.delete(`${this.resourceUrl}/${id}`, { observe: 'response' });
  }

  search(req: SearchWithPagination): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestSupportMetrics[]>(this.resourceSearchUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  getSupportMetricsIdentifier(supportMetrics: Pick<ISupportMetrics, 'id'>): number {
    return supportMetrics.id;
  }

  compareSupportMetrics(o1: Pick<ISupportMetrics, 'id'> | null, o2: Pick<ISupportMetrics, 'id'> | null): boolean {
    return o1 && o2 ? this.getSupportMetricsIdentifier(o1) === this.getSupportMetricsIdentifier(o2) : o1 === o2;
  }

  addSupportMetricsToCollectionIfMissing<Type extends Pick<ISupportMetrics, 'id'>>(
    supportMetricsCollection: Type[],
    ...supportMetricsToCheck: (Type | null | undefined)[]
  ): Type[] {
    const supportMetrics: Type[] = supportMetricsToCheck.filter(isPresent);
    if (supportMetrics.length > 0) {
      const supportMetricsCollectionIdentifiers = supportMetricsCollection.map(
        supportMetricsItem => this.getSupportMetricsIdentifier(supportMetricsItem)!
      );
      const supportMetricsToAdd = supportMetrics.filter(supportMetricsItem => {
        const supportMetricsIdentifier = this.getSupportMetricsIdentifier(supportMetricsItem);
        if (supportMetricsCollectionIdentifiers.includes(supportMetricsIdentifier)) {
          return false;
        }
        supportMetricsCollectionIdentifiers.push(supportMetricsIdentifier);
        return true;
      });
      return [...supportMetricsToAdd, ...supportMetricsCollection];
    }
    return supportMetricsCollection;
  }

  protected convertDateFromClient<T extends ISupportMetrics | NewSupportMetrics | PartialUpdateSupportMetrics>(
    supportMetrics: T
  ): RestOf<T> {
    return {
      ...supportMetrics,
      metricDate: supportMetrics.metricDate?.format(DATE_FORMAT) ?? null,
      createdDate: supportMetrics.createdDate?.toJSON() ?? null,
    };
  }

  protected convertDateFromServer(restSupportMetrics: RestSupportMetrics): ISupportMetrics {
    return {
      ...restSupportMetrics,
      metricDate: restSupportMetrics.metricDate ? dayjs(restSupportMetrics.metricDate) : undefined,
      createdDate: restSupportMetrics.createdDate ? dayjs(restSupportMetrics.createdDate) : undefined,
    };
  }

  protected convertResponseFromServer(res: HttpResponse<RestSupportMetrics>): HttpResponse<ISupportMetrics> {
    return res.clone({
      body: res.body ? this.convertDateFromServer(res.body) : null,
    });
  }

  protected convertResponseArrayFromServer(res: HttpResponse<RestSupportMetrics[]>): HttpResponse<ISupportMetrics[]> {
    return res.clone({
      body: res.body ? res.body.map(item => this.convertDateFromServer(item)) : null,
    });
  }
}
