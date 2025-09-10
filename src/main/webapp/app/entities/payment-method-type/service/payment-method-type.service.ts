import { Injectable } from '@angular/core';
import { HttpClient, HttpResponse } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import dayjs from 'dayjs/esm';

import { isPresent } from 'app/core/util/operators';
import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { SearchWithPagination } from 'app/core/request/request.model';
import { IPaymentMethodType, NewPaymentMethodType } from '../payment-method-type.model';

export type PartialUpdatePaymentMethodType = Partial<IPaymentMethodType> & Pick<IPaymentMethodType, 'id'>;

type RestOf<T extends IPaymentMethodType | NewPaymentMethodType> = Omit<T, 'createdAt' | 'updatedAt'> & {
  createdAt?: string | null;
  updatedAt?: string | null;
};

export type RestPaymentMethodType = RestOf<IPaymentMethodType>;

export type NewRestPaymentMethodType = RestOf<NewPaymentMethodType>;

export type PartialUpdateRestPaymentMethodType = RestOf<PartialUpdatePaymentMethodType>;

export type EntityResponseType = HttpResponse<IPaymentMethodType>;
export type EntityArrayResponseType = HttpResponse<IPaymentMethodType[]>;

@Injectable({ providedIn: 'root' })
export class PaymentMethodTypeService {
  protected resourceUrl = this.applicationConfigService.getEndpointFor('api/payment-method-types');
  protected resourceSearchUrl = this.applicationConfigService.getEndpointFor('api/_search/payment-method-types');

  constructor(protected http: HttpClient, protected applicationConfigService: ApplicationConfigService) {}

  create(paymentMethodType: NewPaymentMethodType): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(paymentMethodType);
    return this.http
      .post<RestPaymentMethodType>(this.resourceUrl, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  update(paymentMethodType: IPaymentMethodType): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(paymentMethodType);
    return this.http
      .put<RestPaymentMethodType>(`${this.resourceUrl}/${this.getPaymentMethodTypeIdentifier(paymentMethodType)}`, copy, {
        observe: 'response',
      })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  partialUpdate(paymentMethodType: PartialUpdatePaymentMethodType): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(paymentMethodType);
    return this.http
      .patch<RestPaymentMethodType>(`${this.resourceUrl}/${this.getPaymentMethodTypeIdentifier(paymentMethodType)}`, copy, {
        observe: 'response',
      })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  find(id: number): Observable<EntityResponseType> {
    return this.http
      .get<RestPaymentMethodType>(`${this.resourceUrl}/${id}`, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  query(req?: any): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestPaymentMethodType[]>(this.resourceUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  delete(id: number): Observable<HttpResponse<{}>> {
    return this.http.delete(`${this.resourceUrl}/${id}`, { observe: 'response' });
  }

  search(req: SearchWithPagination): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestPaymentMethodType[]>(this.resourceSearchUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  getPaymentMethodTypeIdentifier(paymentMethodType: Pick<IPaymentMethodType, 'id'>): number {
    return paymentMethodType.id;
  }

  comparePaymentMethodType(o1: Pick<IPaymentMethodType, 'id'> | null, o2: Pick<IPaymentMethodType, 'id'> | null): boolean {
    return o1 && o2 ? this.getPaymentMethodTypeIdentifier(o1) === this.getPaymentMethodTypeIdentifier(o2) : o1 === o2;
  }

  addPaymentMethodTypeToCollectionIfMissing<Type extends Pick<IPaymentMethodType, 'id'>>(
    paymentMethodTypeCollection: Type[],
    ...paymentMethodTypesToCheck: (Type | null | undefined)[]
  ): Type[] {
    const paymentMethodTypes: Type[] = paymentMethodTypesToCheck.filter(isPresent);
    if (paymentMethodTypes.length > 0) {
      const paymentMethodTypeCollectionIdentifiers = paymentMethodTypeCollection.map(
        paymentMethodTypeItem => this.getPaymentMethodTypeIdentifier(paymentMethodTypeItem)!
      );
      const paymentMethodTypesToAdd = paymentMethodTypes.filter(paymentMethodTypeItem => {
        const paymentMethodTypeIdentifier = this.getPaymentMethodTypeIdentifier(paymentMethodTypeItem);
        if (paymentMethodTypeCollectionIdentifiers.includes(paymentMethodTypeIdentifier)) {
          return false;
        }
        paymentMethodTypeCollectionIdentifiers.push(paymentMethodTypeIdentifier);
        return true;
      });
      return [...paymentMethodTypesToAdd, ...paymentMethodTypeCollection];
    }
    return paymentMethodTypeCollection;
  }

  protected convertDateFromClient<T extends IPaymentMethodType | NewPaymentMethodType | PartialUpdatePaymentMethodType>(
    paymentMethodType: T
  ): RestOf<T> {
    return {
      ...paymentMethodType,
      createdAt: paymentMethodType.createdAt?.toJSON() ?? null,
      updatedAt: paymentMethodType.updatedAt?.toJSON() ?? null,
    };
  }

  protected convertDateFromServer(restPaymentMethodType: RestPaymentMethodType): IPaymentMethodType {
    return {
      ...restPaymentMethodType,
      createdAt: restPaymentMethodType.createdAt ? dayjs(restPaymentMethodType.createdAt) : undefined,
      updatedAt: restPaymentMethodType.updatedAt ? dayjs(restPaymentMethodType.updatedAt) : undefined,
    };
  }

  protected convertResponseFromServer(res: HttpResponse<RestPaymentMethodType>): HttpResponse<IPaymentMethodType> {
    return res.clone({
      body: res.body ? this.convertDateFromServer(res.body) : null,
    });
  }

  protected convertResponseArrayFromServer(res: HttpResponse<RestPaymentMethodType[]>): HttpResponse<IPaymentMethodType[]> {
    return res.clone({
      body: res.body ? res.body.map(item => this.convertDateFromServer(item)) : null,
    });
  }
}
