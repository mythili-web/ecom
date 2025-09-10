import { Injectable } from '@angular/core';
import { HttpClient, HttpResponse } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import dayjs from 'dayjs/esm';

import { isPresent } from 'app/core/util/operators';
import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { SearchWithPagination } from 'app/core/request/request.model';
import { IPaymentGateway, NewPaymentGateway } from '../payment-gateway.model';

export type PartialUpdatePaymentGateway = Partial<IPaymentGateway> & Pick<IPaymentGateway, 'id'>;

type RestOf<T extends IPaymentGateway | NewPaymentGateway> = Omit<T, 'createdDate' | 'modifiedDate'> & {
  createdDate?: string | null;
  modifiedDate?: string | null;
};

export type RestPaymentGateway = RestOf<IPaymentGateway>;

export type NewRestPaymentGateway = RestOf<NewPaymentGateway>;

export type PartialUpdateRestPaymentGateway = RestOf<PartialUpdatePaymentGateway>;

export type EntityResponseType = HttpResponse<IPaymentGateway>;
export type EntityArrayResponseType = HttpResponse<IPaymentGateway[]>;

@Injectable({ providedIn: 'root' })
export class PaymentGatewayService {
  protected resourceUrl = this.applicationConfigService.getEndpointFor('api/payment-gateways');
  protected resourceSearchUrl = this.applicationConfigService.getEndpointFor('api/_search/payment-gateways');

  constructor(protected http: HttpClient, protected applicationConfigService: ApplicationConfigService) {}

  create(paymentGateway: NewPaymentGateway): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(paymentGateway);
    return this.http
      .post<RestPaymentGateway>(this.resourceUrl, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  update(paymentGateway: IPaymentGateway): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(paymentGateway);
    return this.http
      .put<RestPaymentGateway>(`${this.resourceUrl}/${this.getPaymentGatewayIdentifier(paymentGateway)}`, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  partialUpdate(paymentGateway: PartialUpdatePaymentGateway): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(paymentGateway);
    return this.http
      .patch<RestPaymentGateway>(`${this.resourceUrl}/${this.getPaymentGatewayIdentifier(paymentGateway)}`, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  find(id: number): Observable<EntityResponseType> {
    return this.http
      .get<RestPaymentGateway>(`${this.resourceUrl}/${id}`, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  query(req?: any): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestPaymentGateway[]>(this.resourceUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  delete(id: number): Observable<HttpResponse<{}>> {
    return this.http.delete(`${this.resourceUrl}/${id}`, { observe: 'response' });
  }

  search(req: SearchWithPagination): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestPaymentGateway[]>(this.resourceSearchUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  getPaymentGatewayIdentifier(paymentGateway: Pick<IPaymentGateway, 'id'>): number {
    return paymentGateway.id;
  }

  comparePaymentGateway(o1: Pick<IPaymentGateway, 'id'> | null, o2: Pick<IPaymentGateway, 'id'> | null): boolean {
    return o1 && o2 ? this.getPaymentGatewayIdentifier(o1) === this.getPaymentGatewayIdentifier(o2) : o1 === o2;
  }

  addPaymentGatewayToCollectionIfMissing<Type extends Pick<IPaymentGateway, 'id'>>(
    paymentGatewayCollection: Type[],
    ...paymentGatewaysToCheck: (Type | null | undefined)[]
  ): Type[] {
    const paymentGateways: Type[] = paymentGatewaysToCheck.filter(isPresent);
    if (paymentGateways.length > 0) {
      const paymentGatewayCollectionIdentifiers = paymentGatewayCollection.map(
        paymentGatewayItem => this.getPaymentGatewayIdentifier(paymentGatewayItem)!
      );
      const paymentGatewaysToAdd = paymentGateways.filter(paymentGatewayItem => {
        const paymentGatewayIdentifier = this.getPaymentGatewayIdentifier(paymentGatewayItem);
        if (paymentGatewayCollectionIdentifiers.includes(paymentGatewayIdentifier)) {
          return false;
        }
        paymentGatewayCollectionIdentifiers.push(paymentGatewayIdentifier);
        return true;
      });
      return [...paymentGatewaysToAdd, ...paymentGatewayCollection];
    }
    return paymentGatewayCollection;
  }

  protected convertDateFromClient<T extends IPaymentGateway | NewPaymentGateway | PartialUpdatePaymentGateway>(
    paymentGateway: T
  ): RestOf<T> {
    return {
      ...paymentGateway,
      createdDate: paymentGateway.createdDate?.toJSON() ?? null,
      modifiedDate: paymentGateway.modifiedDate?.toJSON() ?? null,
    };
  }

  protected convertDateFromServer(restPaymentGateway: RestPaymentGateway): IPaymentGateway {
    return {
      ...restPaymentGateway,
      createdDate: restPaymentGateway.createdDate ? dayjs(restPaymentGateway.createdDate) : undefined,
      modifiedDate: restPaymentGateway.modifiedDate ? dayjs(restPaymentGateway.modifiedDate) : undefined,
    };
  }

  protected convertResponseFromServer(res: HttpResponse<RestPaymentGateway>): HttpResponse<IPaymentGateway> {
    return res.clone({
      body: res.body ? this.convertDateFromServer(res.body) : null,
    });
  }

  protected convertResponseArrayFromServer(res: HttpResponse<RestPaymentGateway[]>): HttpResponse<IPaymentGateway[]> {
    return res.clone({
      body: res.body ? res.body.map(item => this.convertDateFromServer(item)) : null,
    });
  }
}
