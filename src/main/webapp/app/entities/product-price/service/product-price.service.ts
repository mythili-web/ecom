import { Injectable } from '@angular/core';
import { HttpClient, HttpResponse } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import dayjs from 'dayjs/esm';

import { isPresent } from 'app/core/util/operators';
import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { SearchWithPagination } from 'app/core/request/request.model';
import { IProductPrice, NewProductPrice } from '../product-price.model';

export type PartialUpdateProductPrice = Partial<IProductPrice> & Pick<IProductPrice, 'id'>;

type RestOf<T extends IProductPrice | NewProductPrice> = Omit<T, 'startDate' | 'endDate' | 'createdDate' | 'modifiedDate'> & {
  startDate?: string | null;
  endDate?: string | null;
  createdDate?: string | null;
  modifiedDate?: string | null;
};

export type RestProductPrice = RestOf<IProductPrice>;

export type NewRestProductPrice = RestOf<NewProductPrice>;

export type PartialUpdateRestProductPrice = RestOf<PartialUpdateProductPrice>;

export type EntityResponseType = HttpResponse<IProductPrice>;
export type EntityArrayResponseType = HttpResponse<IProductPrice[]>;

@Injectable({ providedIn: 'root' })
export class ProductPriceService {
  protected resourceUrl = this.applicationConfigService.getEndpointFor('api/product-prices');
  protected resourceSearchUrl = this.applicationConfigService.getEndpointFor('api/_search/product-prices');

  constructor(protected http: HttpClient, protected applicationConfigService: ApplicationConfigService) {}

  create(productPrice: NewProductPrice): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(productPrice);
    return this.http
      .post<RestProductPrice>(this.resourceUrl, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  update(productPrice: IProductPrice): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(productPrice);
    return this.http
      .put<RestProductPrice>(`${this.resourceUrl}/${this.getProductPriceIdentifier(productPrice)}`, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  partialUpdate(productPrice: PartialUpdateProductPrice): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(productPrice);
    return this.http
      .patch<RestProductPrice>(`${this.resourceUrl}/${this.getProductPriceIdentifier(productPrice)}`, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  find(id: number): Observable<EntityResponseType> {
    return this.http
      .get<RestProductPrice>(`${this.resourceUrl}/${id}`, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  query(req?: any): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestProductPrice[]>(this.resourceUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  delete(id: number): Observable<HttpResponse<{}>> {
    return this.http.delete(`${this.resourceUrl}/${id}`, { observe: 'response' });
  }

  search(req: SearchWithPagination): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestProductPrice[]>(this.resourceSearchUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  getProductPriceIdentifier(productPrice: Pick<IProductPrice, 'id'>): number {
    return productPrice.id;
  }

  compareProductPrice(o1: Pick<IProductPrice, 'id'> | null, o2: Pick<IProductPrice, 'id'> | null): boolean {
    return o1 && o2 ? this.getProductPriceIdentifier(o1) === this.getProductPriceIdentifier(o2) : o1 === o2;
  }

  addProductPriceToCollectionIfMissing<Type extends Pick<IProductPrice, 'id'>>(
    productPriceCollection: Type[],
    ...productPricesToCheck: (Type | null | undefined)[]
  ): Type[] {
    const productPrices: Type[] = productPricesToCheck.filter(isPresent);
    if (productPrices.length > 0) {
      const productPriceCollectionIdentifiers = productPriceCollection.map(
        productPriceItem => this.getProductPriceIdentifier(productPriceItem)!
      );
      const productPricesToAdd = productPrices.filter(productPriceItem => {
        const productPriceIdentifier = this.getProductPriceIdentifier(productPriceItem);
        if (productPriceCollectionIdentifiers.includes(productPriceIdentifier)) {
          return false;
        }
        productPriceCollectionIdentifiers.push(productPriceIdentifier);
        return true;
      });
      return [...productPricesToAdd, ...productPriceCollection];
    }
    return productPriceCollection;
  }

  protected convertDateFromClient<T extends IProductPrice | NewProductPrice | PartialUpdateProductPrice>(productPrice: T): RestOf<T> {
    return {
      ...productPrice,
      startDate: productPrice.startDate?.toJSON() ?? null,
      endDate: productPrice.endDate?.toJSON() ?? null,
      createdDate: productPrice.createdDate?.toJSON() ?? null,
      modifiedDate: productPrice.modifiedDate?.toJSON() ?? null,
    };
  }

  protected convertDateFromServer(restProductPrice: RestProductPrice): IProductPrice {
    return {
      ...restProductPrice,
      startDate: restProductPrice.startDate ? dayjs(restProductPrice.startDate) : undefined,
      endDate: restProductPrice.endDate ? dayjs(restProductPrice.endDate) : undefined,
      createdDate: restProductPrice.createdDate ? dayjs(restProductPrice.createdDate) : undefined,
      modifiedDate: restProductPrice.modifiedDate ? dayjs(restProductPrice.modifiedDate) : undefined,
    };
  }

  protected convertResponseFromServer(res: HttpResponse<RestProductPrice>): HttpResponse<IProductPrice> {
    return res.clone({
      body: res.body ? this.convertDateFromServer(res.body) : null,
    });
  }

  protected convertResponseArrayFromServer(res: HttpResponse<RestProductPrice[]>): HttpResponse<IProductPrice[]> {
    return res.clone({
      body: res.body ? res.body.map(item => this.convertDateFromServer(item)) : null,
    });
  }
}
