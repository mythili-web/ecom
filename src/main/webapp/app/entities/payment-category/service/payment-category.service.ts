import { Injectable } from '@angular/core';
import { HttpClient, HttpResponse } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import dayjs from 'dayjs/esm';

import { isPresent } from 'app/core/util/operators';
import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { SearchWithPagination } from 'app/core/request/request.model';
import { IPaymentCategory, NewPaymentCategory } from '../payment-category.model';

export type PartialUpdatePaymentCategory = Partial<IPaymentCategory> & Pick<IPaymentCategory, 'id'>;

type RestOf<T extends IPaymentCategory | NewPaymentCategory> = Omit<T, 'createdAt' | 'updatedAt'> & {
  createdAt?: string | null;
  updatedAt?: string | null;
};

export type RestPaymentCategory = RestOf<IPaymentCategory>;

export type NewRestPaymentCategory = RestOf<NewPaymentCategory>;

export type PartialUpdateRestPaymentCategory = RestOf<PartialUpdatePaymentCategory>;

export type EntityResponseType = HttpResponse<IPaymentCategory>;
export type EntityArrayResponseType = HttpResponse<IPaymentCategory[]>;

@Injectable({ providedIn: 'root' })
export class PaymentCategoryService {
  protected resourceUrl = this.applicationConfigService.getEndpointFor('api/payment-categories');
  protected resourceSearchUrl = this.applicationConfigService.getEndpointFor('api/_search/payment-categories');

  constructor(protected http: HttpClient, protected applicationConfigService: ApplicationConfigService) {}

  create(paymentCategory: NewPaymentCategory): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(paymentCategory);
    return this.http
      .post<RestPaymentCategory>(this.resourceUrl, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  update(paymentCategory: IPaymentCategory): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(paymentCategory);
    return this.http
      .put<RestPaymentCategory>(`${this.resourceUrl}/${this.getPaymentCategoryIdentifier(paymentCategory)}`, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  partialUpdate(paymentCategory: PartialUpdatePaymentCategory): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(paymentCategory);
    return this.http
      .patch<RestPaymentCategory>(`${this.resourceUrl}/${this.getPaymentCategoryIdentifier(paymentCategory)}`, copy, {
        observe: 'response',
      })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  find(id: number): Observable<EntityResponseType> {
    return this.http
      .get<RestPaymentCategory>(`${this.resourceUrl}/${id}`, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  query(req?: any): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestPaymentCategory[]>(this.resourceUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  delete(id: number): Observable<HttpResponse<{}>> {
    return this.http.delete(`${this.resourceUrl}/${id}`, { observe: 'response' });
  }

  search(req: SearchWithPagination): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestPaymentCategory[]>(this.resourceSearchUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  getPaymentCategoryIdentifier(paymentCategory: Pick<IPaymentCategory, 'id'>): number {
    return paymentCategory.id;
  }

  comparePaymentCategory(o1: Pick<IPaymentCategory, 'id'> | null, o2: Pick<IPaymentCategory, 'id'> | null): boolean {
    return o1 && o2 ? this.getPaymentCategoryIdentifier(o1) === this.getPaymentCategoryIdentifier(o2) : o1 === o2;
  }

  addPaymentCategoryToCollectionIfMissing<Type extends Pick<IPaymentCategory, 'id'>>(
    paymentCategoryCollection: Type[],
    ...paymentCategoriesToCheck: (Type | null | undefined)[]
  ): Type[] {
    const paymentCategories: Type[] = paymentCategoriesToCheck.filter(isPresent);
    if (paymentCategories.length > 0) {
      const paymentCategoryCollectionIdentifiers = paymentCategoryCollection.map(
        paymentCategoryItem => this.getPaymentCategoryIdentifier(paymentCategoryItem)!
      );
      const paymentCategoriesToAdd = paymentCategories.filter(paymentCategoryItem => {
        const paymentCategoryIdentifier = this.getPaymentCategoryIdentifier(paymentCategoryItem);
        if (paymentCategoryCollectionIdentifiers.includes(paymentCategoryIdentifier)) {
          return false;
        }
        paymentCategoryCollectionIdentifiers.push(paymentCategoryIdentifier);
        return true;
      });
      return [...paymentCategoriesToAdd, ...paymentCategoryCollection];
    }
    return paymentCategoryCollection;
  }

  protected convertDateFromClient<T extends IPaymentCategory | NewPaymentCategory | PartialUpdatePaymentCategory>(
    paymentCategory: T
  ): RestOf<T> {
    return {
      ...paymentCategory,
      createdAt: paymentCategory.createdAt?.toJSON() ?? null,
      updatedAt: paymentCategory.updatedAt?.toJSON() ?? null,
    };
  }

  protected convertDateFromServer(restPaymentCategory: RestPaymentCategory): IPaymentCategory {
    return {
      ...restPaymentCategory,
      createdAt: restPaymentCategory.createdAt ? dayjs(restPaymentCategory.createdAt) : undefined,
      updatedAt: restPaymentCategory.updatedAt ? dayjs(restPaymentCategory.updatedAt) : undefined,
    };
  }

  protected convertResponseFromServer(res: HttpResponse<RestPaymentCategory>): HttpResponse<IPaymentCategory> {
    return res.clone({
      body: res.body ? this.convertDateFromServer(res.body) : null,
    });
  }

  protected convertResponseArrayFromServer(res: HttpResponse<RestPaymentCategory[]>): HttpResponse<IPaymentCategory[]> {
    return res.clone({
      body: res.body ? res.body.map(item => this.convertDateFromServer(item)) : null,
    });
  }
}
