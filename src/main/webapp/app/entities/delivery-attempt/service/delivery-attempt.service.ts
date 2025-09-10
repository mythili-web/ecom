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
import { IDeliveryAttempt, NewDeliveryAttempt } from '../delivery-attempt.model';

export type PartialUpdateDeliveryAttempt = Partial<IDeliveryAttempt> & Pick<IDeliveryAttempt, 'id'>;

type RestOf<T extends IDeliveryAttempt | NewDeliveryAttempt> = Omit<
  T,
  'attemptDate' | 'nextAttemptDate' | 'followUpDate' | 'attemptStartTime' | 'attemptEndTime' | 'createdAt' | 'updatedAt'
> & {
  attemptDate?: string | null;
  nextAttemptDate?: string | null;
  followUpDate?: string | null;
  attemptStartTime?: string | null;
  attemptEndTime?: string | null;
  createdAt?: string | null;
  updatedAt?: string | null;
};

export type RestDeliveryAttempt = RestOf<IDeliveryAttempt>;

export type NewRestDeliveryAttempt = RestOf<NewDeliveryAttempt>;

export type PartialUpdateRestDeliveryAttempt = RestOf<PartialUpdateDeliveryAttempt>;

export type EntityResponseType = HttpResponse<IDeliveryAttempt>;
export type EntityArrayResponseType = HttpResponse<IDeliveryAttempt[]>;

@Injectable({ providedIn: 'root' })
export class DeliveryAttemptService {
  protected resourceUrl = this.applicationConfigService.getEndpointFor('api/delivery-attempts');
  protected resourceSearchUrl = this.applicationConfigService.getEndpointFor('api/_search/delivery-attempts');

  constructor(protected http: HttpClient, protected applicationConfigService: ApplicationConfigService) {}

  create(deliveryAttempt: NewDeliveryAttempt): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(deliveryAttempt);
    return this.http
      .post<RestDeliveryAttempt>(this.resourceUrl, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  update(deliveryAttempt: IDeliveryAttempt): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(deliveryAttempt);
    return this.http
      .put<RestDeliveryAttempt>(`${this.resourceUrl}/${this.getDeliveryAttemptIdentifier(deliveryAttempt)}`, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  partialUpdate(deliveryAttempt: PartialUpdateDeliveryAttempt): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(deliveryAttempt);
    return this.http
      .patch<RestDeliveryAttempt>(`${this.resourceUrl}/${this.getDeliveryAttemptIdentifier(deliveryAttempt)}`, copy, {
        observe: 'response',
      })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  find(id: number): Observable<EntityResponseType> {
    return this.http
      .get<RestDeliveryAttempt>(`${this.resourceUrl}/${id}`, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  query(req?: any): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestDeliveryAttempt[]>(this.resourceUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  delete(id: number): Observable<HttpResponse<{}>> {
    return this.http.delete(`${this.resourceUrl}/${id}`, { observe: 'response' });
  }

  search(req: SearchWithPagination): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestDeliveryAttempt[]>(this.resourceSearchUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  getDeliveryAttemptIdentifier(deliveryAttempt: Pick<IDeliveryAttempt, 'id'>): number {
    return deliveryAttempt.id;
  }

  compareDeliveryAttempt(o1: Pick<IDeliveryAttempt, 'id'> | null, o2: Pick<IDeliveryAttempt, 'id'> | null): boolean {
    return o1 && o2 ? this.getDeliveryAttemptIdentifier(o1) === this.getDeliveryAttemptIdentifier(o2) : o1 === o2;
  }

  addDeliveryAttemptToCollectionIfMissing<Type extends Pick<IDeliveryAttempt, 'id'>>(
    deliveryAttemptCollection: Type[],
    ...deliveryAttemptsToCheck: (Type | null | undefined)[]
  ): Type[] {
    const deliveryAttempts: Type[] = deliveryAttemptsToCheck.filter(isPresent);
    if (deliveryAttempts.length > 0) {
      const deliveryAttemptCollectionIdentifiers = deliveryAttemptCollection.map(
        deliveryAttemptItem => this.getDeliveryAttemptIdentifier(deliveryAttemptItem)!
      );
      const deliveryAttemptsToAdd = deliveryAttempts.filter(deliveryAttemptItem => {
        const deliveryAttemptIdentifier = this.getDeliveryAttemptIdentifier(deliveryAttemptItem);
        if (deliveryAttemptCollectionIdentifiers.includes(deliveryAttemptIdentifier)) {
          return false;
        }
        deliveryAttemptCollectionIdentifiers.push(deliveryAttemptIdentifier);
        return true;
      });
      return [...deliveryAttemptsToAdd, ...deliveryAttemptCollection];
    }
    return deliveryAttemptCollection;
  }

  protected convertDateFromClient<T extends IDeliveryAttempt | NewDeliveryAttempt | PartialUpdateDeliveryAttempt>(
    deliveryAttempt: T
  ): RestOf<T> {
    return {
      ...deliveryAttempt,
      attemptDate: deliveryAttempt.attemptDate?.format(DATE_FORMAT) ?? null,
      nextAttemptDate: deliveryAttempt.nextAttemptDate?.format(DATE_FORMAT) ?? null,
      followUpDate: deliveryAttempt.followUpDate?.format(DATE_FORMAT) ?? null,
      attemptStartTime: deliveryAttempt.attemptStartTime?.toJSON() ?? null,
      attemptEndTime: deliveryAttempt.attemptEndTime?.toJSON() ?? null,
      createdAt: deliveryAttempt.createdAt?.toJSON() ?? null,
      updatedAt: deliveryAttempt.updatedAt?.toJSON() ?? null,
    };
  }

  protected convertDateFromServer(restDeliveryAttempt: RestDeliveryAttempt): IDeliveryAttempt {
    return {
      ...restDeliveryAttempt,
      attemptDate: restDeliveryAttempt.attemptDate ? dayjs(restDeliveryAttempt.attemptDate) : undefined,
      nextAttemptDate: restDeliveryAttempt.nextAttemptDate ? dayjs(restDeliveryAttempt.nextAttemptDate) : undefined,
      followUpDate: restDeliveryAttempt.followUpDate ? dayjs(restDeliveryAttempt.followUpDate) : undefined,
      attemptStartTime: restDeliveryAttempt.attemptStartTime ? dayjs(restDeliveryAttempt.attemptStartTime) : undefined,
      attemptEndTime: restDeliveryAttempt.attemptEndTime ? dayjs(restDeliveryAttempt.attemptEndTime) : undefined,
      createdAt: restDeliveryAttempt.createdAt ? dayjs(restDeliveryAttempt.createdAt) : undefined,
      updatedAt: restDeliveryAttempt.updatedAt ? dayjs(restDeliveryAttempt.updatedAt) : undefined,
    };
  }

  protected convertResponseFromServer(res: HttpResponse<RestDeliveryAttempt>): HttpResponse<IDeliveryAttempt> {
    return res.clone({
      body: res.body ? this.convertDateFromServer(res.body) : null,
    });
  }

  protected convertResponseArrayFromServer(res: HttpResponse<RestDeliveryAttempt[]>): HttpResponse<IDeliveryAttempt[]> {
    return res.clone({
      body: res.body ? res.body.map(item => this.convertDateFromServer(item)) : null,
    });
  }
}
