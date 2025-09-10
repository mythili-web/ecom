import { Injectable } from '@angular/core';
import { HttpClient, HttpResponse } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import dayjs from 'dayjs/esm';

import { isPresent } from 'app/core/util/operators';
import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { SearchWithPagination } from 'app/core/request/request.model';
import { IProductVariant, NewProductVariant } from '../product-variant.model';

export type PartialUpdateProductVariant = Partial<IProductVariant> & Pick<IProductVariant, 'id'>;

type RestOf<T extends IProductVariant | NewProductVariant> = Omit<T, 'createdDate' | 'modifiedDate'> & {
  createdDate?: string | null;
  modifiedDate?: string | null;
};

export type RestProductVariant = RestOf<IProductVariant>;

export type NewRestProductVariant = RestOf<NewProductVariant>;

export type PartialUpdateRestProductVariant = RestOf<PartialUpdateProductVariant>;

export type EntityResponseType = HttpResponse<IProductVariant>;
export type EntityArrayResponseType = HttpResponse<IProductVariant[]>;

@Injectable({ providedIn: 'root' })
export class ProductVariantService {
  protected resourceUrl = this.applicationConfigService.getEndpointFor('api/product-variants');
  protected resourceSearchUrl = this.applicationConfigService.getEndpointFor('api/_search/product-variants');

  constructor(protected http: HttpClient, protected applicationConfigService: ApplicationConfigService) {}

  create(productVariant: NewProductVariant): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(productVariant);
    return this.http
      .post<RestProductVariant>(this.resourceUrl, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  update(productVariant: IProductVariant): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(productVariant);
    return this.http
      .put<RestProductVariant>(`${this.resourceUrl}/${this.getProductVariantIdentifier(productVariant)}`, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  partialUpdate(productVariant: PartialUpdateProductVariant): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(productVariant);
    return this.http
      .patch<RestProductVariant>(`${this.resourceUrl}/${this.getProductVariantIdentifier(productVariant)}`, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  find(id: number): Observable<EntityResponseType> {
    return this.http
      .get<RestProductVariant>(`${this.resourceUrl}/${id}`, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  query(req?: any): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestProductVariant[]>(this.resourceUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  delete(id: number): Observable<HttpResponse<{}>> {
    return this.http.delete(`${this.resourceUrl}/${id}`, { observe: 'response' });
  }

  search(req: SearchWithPagination): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestProductVariant[]>(this.resourceSearchUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  getProductVariantIdentifier(productVariant: Pick<IProductVariant, 'id'>): number {
    return productVariant.id;
  }

  compareProductVariant(o1: Pick<IProductVariant, 'id'> | null, o2: Pick<IProductVariant, 'id'> | null): boolean {
    return o1 && o2 ? this.getProductVariantIdentifier(o1) === this.getProductVariantIdentifier(o2) : o1 === o2;
  }

  addProductVariantToCollectionIfMissing<Type extends Pick<IProductVariant, 'id'>>(
    productVariantCollection: Type[],
    ...productVariantsToCheck: (Type | null | undefined)[]
  ): Type[] {
    const productVariants: Type[] = productVariantsToCheck.filter(isPresent);
    if (productVariants.length > 0) {
      const productVariantCollectionIdentifiers = productVariantCollection.map(
        productVariantItem => this.getProductVariantIdentifier(productVariantItem)!
      );
      const productVariantsToAdd = productVariants.filter(productVariantItem => {
        const productVariantIdentifier = this.getProductVariantIdentifier(productVariantItem);
        if (productVariantCollectionIdentifiers.includes(productVariantIdentifier)) {
          return false;
        }
        productVariantCollectionIdentifiers.push(productVariantIdentifier);
        return true;
      });
      return [...productVariantsToAdd, ...productVariantCollection];
    }
    return productVariantCollection;
  }

  protected convertDateFromClient<T extends IProductVariant | NewProductVariant | PartialUpdateProductVariant>(
    productVariant: T
  ): RestOf<T> {
    return {
      ...productVariant,
      createdDate: productVariant.createdDate?.toJSON() ?? null,
      modifiedDate: productVariant.modifiedDate?.toJSON() ?? null,
    };
  }

  protected convertDateFromServer(restProductVariant: RestProductVariant): IProductVariant {
    return {
      ...restProductVariant,
      createdDate: restProductVariant.createdDate ? dayjs(restProductVariant.createdDate) : undefined,
      modifiedDate: restProductVariant.modifiedDate ? dayjs(restProductVariant.modifiedDate) : undefined,
    };
  }

  protected convertResponseFromServer(res: HttpResponse<RestProductVariant>): HttpResponse<IProductVariant> {
    return res.clone({
      body: res.body ? this.convertDateFromServer(res.body) : null,
    });
  }

  protected convertResponseArrayFromServer(res: HttpResponse<RestProductVariant[]>): HttpResponse<IProductVariant[]> {
    return res.clone({
      body: res.body ? res.body.map(item => this.convertDateFromServer(item)) : null,
    });
  }
}
