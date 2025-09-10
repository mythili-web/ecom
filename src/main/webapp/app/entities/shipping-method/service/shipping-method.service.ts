import { Injectable } from '@angular/core';
import { HttpClient, HttpResponse } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import dayjs from 'dayjs/esm';

import { isPresent } from 'app/core/util/operators';
import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { SearchWithPagination } from 'app/core/request/request.model';
import { IShippingMethod, NewShippingMethod } from '../shipping-method.model';

export type PartialUpdateShippingMethod = Partial<IShippingMethod> & Pick<IShippingMethod, 'id'>;

type RestOf<T extends IShippingMethod | NewShippingMethod> = Omit<T, 'createdAt' | 'updatedAt'> & {
  createdAt?: string | null;
  updatedAt?: string | null;
};

export type RestShippingMethod = RestOf<IShippingMethod>;

export type NewRestShippingMethod = RestOf<NewShippingMethod>;

export type PartialUpdateRestShippingMethod = RestOf<PartialUpdateShippingMethod>;

export type EntityResponseType = HttpResponse<IShippingMethod>;
export type EntityArrayResponseType = HttpResponse<IShippingMethod[]>;

@Injectable({ providedIn: 'root' })
export class ShippingMethodService {
  protected resourceUrl = this.applicationConfigService.getEndpointFor('api/shipping-methods');
  protected resourceSearchUrl = this.applicationConfigService.getEndpointFor('api/_search/shipping-methods');

  constructor(protected http: HttpClient, protected applicationConfigService: ApplicationConfigService) {}

  create(shippingMethod: NewShippingMethod): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(shippingMethod);
    return this.http
      .post<RestShippingMethod>(this.resourceUrl, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  update(shippingMethod: IShippingMethod): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(shippingMethod);
    return this.http
      .put<RestShippingMethod>(`${this.resourceUrl}/${this.getShippingMethodIdentifier(shippingMethod)}`, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  partialUpdate(shippingMethod: PartialUpdateShippingMethod): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(shippingMethod);
    return this.http
      .patch<RestShippingMethod>(`${this.resourceUrl}/${this.getShippingMethodIdentifier(shippingMethod)}`, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  find(id: number): Observable<EntityResponseType> {
    return this.http
      .get<RestShippingMethod>(`${this.resourceUrl}/${id}`, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  query(req?: any): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestShippingMethod[]>(this.resourceUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  delete(id: number): Observable<HttpResponse<{}>> {
    return this.http.delete(`${this.resourceUrl}/${id}`, { observe: 'response' });
  }

  search(req: SearchWithPagination): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestShippingMethod[]>(this.resourceSearchUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  getShippingMethodIdentifier(shippingMethod: Pick<IShippingMethod, 'id'>): number {
    return shippingMethod.id;
  }

  compareShippingMethod(o1: Pick<IShippingMethod, 'id'> | null, o2: Pick<IShippingMethod, 'id'> | null): boolean {
    return o1 && o2 ? this.getShippingMethodIdentifier(o1) === this.getShippingMethodIdentifier(o2) : o1 === o2;
  }

  addShippingMethodToCollectionIfMissing<Type extends Pick<IShippingMethod, 'id'>>(
    shippingMethodCollection: Type[],
    ...shippingMethodsToCheck: (Type | null | undefined)[]
  ): Type[] {
    const shippingMethods: Type[] = shippingMethodsToCheck.filter(isPresent);
    if (shippingMethods.length > 0) {
      const shippingMethodCollectionIdentifiers = shippingMethodCollection.map(
        shippingMethodItem => this.getShippingMethodIdentifier(shippingMethodItem)!
      );
      const shippingMethodsToAdd = shippingMethods.filter(shippingMethodItem => {
        const shippingMethodIdentifier = this.getShippingMethodIdentifier(shippingMethodItem);
        if (shippingMethodCollectionIdentifiers.includes(shippingMethodIdentifier)) {
          return false;
        }
        shippingMethodCollectionIdentifiers.push(shippingMethodIdentifier);
        return true;
      });
      return [...shippingMethodsToAdd, ...shippingMethodCollection];
    }
    return shippingMethodCollection;
  }

  protected convertDateFromClient<T extends IShippingMethod | NewShippingMethod | PartialUpdateShippingMethod>(
    shippingMethod: T
  ): RestOf<T> {
    return {
      ...shippingMethod,
      createdAt: shippingMethod.createdAt?.toJSON() ?? null,
      updatedAt: shippingMethod.updatedAt?.toJSON() ?? null,
    };
  }

  protected convertDateFromServer(restShippingMethod: RestShippingMethod): IShippingMethod {
    return {
      ...restShippingMethod,
      createdAt: restShippingMethod.createdAt ? dayjs(restShippingMethod.createdAt) : undefined,
      updatedAt: restShippingMethod.updatedAt ? dayjs(restShippingMethod.updatedAt) : undefined,
    };
  }

  protected convertResponseFromServer(res: HttpResponse<RestShippingMethod>): HttpResponse<IShippingMethod> {
    return res.clone({
      body: res.body ? this.convertDateFromServer(res.body) : null,
    });
  }

  protected convertResponseArrayFromServer(res: HttpResponse<RestShippingMethod[]>): HttpResponse<IShippingMethod[]> {
    return res.clone({
      body: res.body ? res.body.map(item => this.convertDateFromServer(item)) : null,
    });
  }
}
