import { Injectable } from '@angular/core';
import { HttpClient, HttpResponse } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import dayjs from 'dayjs/esm';

import { isPresent } from 'app/core/util/operators';
import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { SearchWithPagination } from 'app/core/request/request.model';
import { IProductAttribute, NewProductAttribute } from '../product-attribute.model';

export type PartialUpdateProductAttribute = Partial<IProductAttribute> & Pick<IProductAttribute, 'id'>;

type RestOf<T extends IProductAttribute | NewProductAttribute> = Omit<T, 'createdDate' | 'modifiedDate'> & {
  createdDate?: string | null;
  modifiedDate?: string | null;
};

export type RestProductAttribute = RestOf<IProductAttribute>;

export type NewRestProductAttribute = RestOf<NewProductAttribute>;

export type PartialUpdateRestProductAttribute = RestOf<PartialUpdateProductAttribute>;

export type EntityResponseType = HttpResponse<IProductAttribute>;
export type EntityArrayResponseType = HttpResponse<IProductAttribute[]>;

@Injectable({ providedIn: 'root' })
export class ProductAttributeService {
  protected resourceUrl = this.applicationConfigService.getEndpointFor('api/product-attributes');
  protected resourceSearchUrl = this.applicationConfigService.getEndpointFor('api/_search/product-attributes');

  constructor(protected http: HttpClient, protected applicationConfigService: ApplicationConfigService) {}

  create(productAttribute: NewProductAttribute): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(productAttribute);
    return this.http
      .post<RestProductAttribute>(this.resourceUrl, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  update(productAttribute: IProductAttribute): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(productAttribute);
    return this.http
      .put<RestProductAttribute>(`${this.resourceUrl}/${this.getProductAttributeIdentifier(productAttribute)}`, copy, {
        observe: 'response',
      })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  partialUpdate(productAttribute: PartialUpdateProductAttribute): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(productAttribute);
    return this.http
      .patch<RestProductAttribute>(`${this.resourceUrl}/${this.getProductAttributeIdentifier(productAttribute)}`, copy, {
        observe: 'response',
      })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  find(id: number): Observable<EntityResponseType> {
    return this.http
      .get<RestProductAttribute>(`${this.resourceUrl}/${id}`, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  query(req?: any): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestProductAttribute[]>(this.resourceUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  delete(id: number): Observable<HttpResponse<{}>> {
    return this.http.delete(`${this.resourceUrl}/${id}`, { observe: 'response' });
  }

  search(req: SearchWithPagination): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestProductAttribute[]>(this.resourceSearchUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  getProductAttributeIdentifier(productAttribute: Pick<IProductAttribute, 'id'>): number {
    return productAttribute.id;
  }

  compareProductAttribute(o1: Pick<IProductAttribute, 'id'> | null, o2: Pick<IProductAttribute, 'id'> | null): boolean {
    return o1 && o2 ? this.getProductAttributeIdentifier(o1) === this.getProductAttributeIdentifier(o2) : o1 === o2;
  }

  addProductAttributeToCollectionIfMissing<Type extends Pick<IProductAttribute, 'id'>>(
    productAttributeCollection: Type[],
    ...productAttributesToCheck: (Type | null | undefined)[]
  ): Type[] {
    const productAttributes: Type[] = productAttributesToCheck.filter(isPresent);
    if (productAttributes.length > 0) {
      const productAttributeCollectionIdentifiers = productAttributeCollection.map(
        productAttributeItem => this.getProductAttributeIdentifier(productAttributeItem)!
      );
      const productAttributesToAdd = productAttributes.filter(productAttributeItem => {
        const productAttributeIdentifier = this.getProductAttributeIdentifier(productAttributeItem);
        if (productAttributeCollectionIdentifiers.includes(productAttributeIdentifier)) {
          return false;
        }
        productAttributeCollectionIdentifiers.push(productAttributeIdentifier);
        return true;
      });
      return [...productAttributesToAdd, ...productAttributeCollection];
    }
    return productAttributeCollection;
  }

  protected convertDateFromClient<T extends IProductAttribute | NewProductAttribute | PartialUpdateProductAttribute>(
    productAttribute: T
  ): RestOf<T> {
    return {
      ...productAttribute,
      createdDate: productAttribute.createdDate?.toJSON() ?? null,
      modifiedDate: productAttribute.modifiedDate?.toJSON() ?? null,
    };
  }

  protected convertDateFromServer(restProductAttribute: RestProductAttribute): IProductAttribute {
    return {
      ...restProductAttribute,
      createdDate: restProductAttribute.createdDate ? dayjs(restProductAttribute.createdDate) : undefined,
      modifiedDate: restProductAttribute.modifiedDate ? dayjs(restProductAttribute.modifiedDate) : undefined,
    };
  }

  protected convertResponseFromServer(res: HttpResponse<RestProductAttribute>): HttpResponse<IProductAttribute> {
    return res.clone({
      body: res.body ? this.convertDateFromServer(res.body) : null,
    });
  }

  protected convertResponseArrayFromServer(res: HttpResponse<RestProductAttribute[]>): HttpResponse<IProductAttribute[]> {
    return res.clone({
      body: res.body ? res.body.map(item => this.convertDateFromServer(item)) : null,
    });
  }
}
