import { Injectable } from '@angular/core';
import { HttpClient, HttpResponse } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import dayjs from 'dayjs/esm';

import { isPresent } from 'app/core/util/operators';
import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { SearchWithPagination } from 'app/core/request/request.model';
import { IProductMediaVariant, NewProductMediaVariant } from '../product-media-variant.model';

export type PartialUpdateProductMediaVariant = Partial<IProductMediaVariant> & Pick<IProductMediaVariant, 'id'>;

type RestOf<T extends IProductMediaVariant | NewProductMediaVariant> = Omit<T, 'createdDate' | 'modifiedDate'> & {
  createdDate?: string | null;
  modifiedDate?: string | null;
};

export type RestProductMediaVariant = RestOf<IProductMediaVariant>;

export type NewRestProductMediaVariant = RestOf<NewProductMediaVariant>;

export type PartialUpdateRestProductMediaVariant = RestOf<PartialUpdateProductMediaVariant>;

export type EntityResponseType = HttpResponse<IProductMediaVariant>;
export type EntityArrayResponseType = HttpResponse<IProductMediaVariant[]>;

@Injectable({ providedIn: 'root' })
export class ProductMediaVariantService {
  protected resourceUrl = this.applicationConfigService.getEndpointFor('api/product-media-variants');
  protected resourceSearchUrl = this.applicationConfigService.getEndpointFor('api/_search/product-media-variants');

  constructor(protected http: HttpClient, protected applicationConfigService: ApplicationConfigService) {}

  create(productMediaVariant: NewProductMediaVariant): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(productMediaVariant);
    return this.http
      .post<RestProductMediaVariant>(this.resourceUrl, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  update(productMediaVariant: IProductMediaVariant): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(productMediaVariant);
    return this.http
      .put<RestProductMediaVariant>(`${this.resourceUrl}/${this.getProductMediaVariantIdentifier(productMediaVariant)}`, copy, {
        observe: 'response',
      })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  partialUpdate(productMediaVariant: PartialUpdateProductMediaVariant): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(productMediaVariant);
    return this.http
      .patch<RestProductMediaVariant>(`${this.resourceUrl}/${this.getProductMediaVariantIdentifier(productMediaVariant)}`, copy, {
        observe: 'response',
      })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  find(id: number): Observable<EntityResponseType> {
    return this.http
      .get<RestProductMediaVariant>(`${this.resourceUrl}/${id}`, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  query(req?: any): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestProductMediaVariant[]>(this.resourceUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  delete(id: number): Observable<HttpResponse<{}>> {
    return this.http.delete(`${this.resourceUrl}/${id}`, { observe: 'response' });
  }

  search(req: SearchWithPagination): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestProductMediaVariant[]>(this.resourceSearchUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  getProductMediaVariantIdentifier(productMediaVariant: Pick<IProductMediaVariant, 'id'>): number {
    return productMediaVariant.id;
  }

  compareProductMediaVariant(o1: Pick<IProductMediaVariant, 'id'> | null, o2: Pick<IProductMediaVariant, 'id'> | null): boolean {
    return o1 && o2 ? this.getProductMediaVariantIdentifier(o1) === this.getProductMediaVariantIdentifier(o2) : o1 === o2;
  }

  addProductMediaVariantToCollectionIfMissing<Type extends Pick<IProductMediaVariant, 'id'>>(
    productMediaVariantCollection: Type[],
    ...productMediaVariantsToCheck: (Type | null | undefined)[]
  ): Type[] {
    const productMediaVariants: Type[] = productMediaVariantsToCheck.filter(isPresent);
    if (productMediaVariants.length > 0) {
      const productMediaVariantCollectionIdentifiers = productMediaVariantCollection.map(
        productMediaVariantItem => this.getProductMediaVariantIdentifier(productMediaVariantItem)!
      );
      const productMediaVariantsToAdd = productMediaVariants.filter(productMediaVariantItem => {
        const productMediaVariantIdentifier = this.getProductMediaVariantIdentifier(productMediaVariantItem);
        if (productMediaVariantCollectionIdentifiers.includes(productMediaVariantIdentifier)) {
          return false;
        }
        productMediaVariantCollectionIdentifiers.push(productMediaVariantIdentifier);
        return true;
      });
      return [...productMediaVariantsToAdd, ...productMediaVariantCollection];
    }
    return productMediaVariantCollection;
  }

  protected convertDateFromClient<T extends IProductMediaVariant | NewProductMediaVariant | PartialUpdateProductMediaVariant>(
    productMediaVariant: T
  ): RestOf<T> {
    return {
      ...productMediaVariant,
      createdDate: productMediaVariant.createdDate?.toJSON() ?? null,
      modifiedDate: productMediaVariant.modifiedDate?.toJSON() ?? null,
    };
  }

  protected convertDateFromServer(restProductMediaVariant: RestProductMediaVariant): IProductMediaVariant {
    return {
      ...restProductMediaVariant,
      createdDate: restProductMediaVariant.createdDate ? dayjs(restProductMediaVariant.createdDate) : undefined,
      modifiedDate: restProductMediaVariant.modifiedDate ? dayjs(restProductMediaVariant.modifiedDate) : undefined,
    };
  }

  protected convertResponseFromServer(res: HttpResponse<RestProductMediaVariant>): HttpResponse<IProductMediaVariant> {
    return res.clone({
      body: res.body ? this.convertDateFromServer(res.body) : null,
    });
  }

  protected convertResponseArrayFromServer(res: HttpResponse<RestProductMediaVariant[]>): HttpResponse<IProductMediaVariant[]> {
    return res.clone({
      body: res.body ? res.body.map(item => this.convertDateFromServer(item)) : null,
    });
  }
}
