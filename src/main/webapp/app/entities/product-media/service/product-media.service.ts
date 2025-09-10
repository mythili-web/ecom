import { Injectable } from '@angular/core';
import { HttpClient, HttpResponse } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import dayjs from 'dayjs/esm';

import { isPresent } from 'app/core/util/operators';
import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { SearchWithPagination } from 'app/core/request/request.model';
import { IProductMedia, NewProductMedia } from '../product-media.model';

export type PartialUpdateProductMedia = Partial<IProductMedia> & Pick<IProductMedia, 'id'>;

type RestOf<T extends IProductMedia | NewProductMedia> = Omit<T, 'createdDate' | 'modifiedDate'> & {
  createdDate?: string | null;
  modifiedDate?: string | null;
};

export type RestProductMedia = RestOf<IProductMedia>;

export type NewRestProductMedia = RestOf<NewProductMedia>;

export type PartialUpdateRestProductMedia = RestOf<PartialUpdateProductMedia>;

export type EntityResponseType = HttpResponse<IProductMedia>;
export type EntityArrayResponseType = HttpResponse<IProductMedia[]>;

@Injectable({ providedIn: 'root' })
export class ProductMediaService {
  protected resourceUrl = this.applicationConfigService.getEndpointFor('api/product-medias');
  protected resourceSearchUrl = this.applicationConfigService.getEndpointFor('api/_search/product-medias');

  constructor(protected http: HttpClient, protected applicationConfigService: ApplicationConfigService) {}

  create(productMedia: NewProductMedia): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(productMedia);
    return this.http
      .post<RestProductMedia>(this.resourceUrl, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  update(productMedia: IProductMedia): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(productMedia);
    return this.http
      .put<RestProductMedia>(`${this.resourceUrl}/${this.getProductMediaIdentifier(productMedia)}`, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  partialUpdate(productMedia: PartialUpdateProductMedia): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(productMedia);
    return this.http
      .patch<RestProductMedia>(`${this.resourceUrl}/${this.getProductMediaIdentifier(productMedia)}`, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  find(id: number): Observable<EntityResponseType> {
    return this.http
      .get<RestProductMedia>(`${this.resourceUrl}/${id}`, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  query(req?: any): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestProductMedia[]>(this.resourceUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  delete(id: number): Observable<HttpResponse<{}>> {
    return this.http.delete(`${this.resourceUrl}/${id}`, { observe: 'response' });
  }

  search(req: SearchWithPagination): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestProductMedia[]>(this.resourceSearchUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  getProductMediaIdentifier(productMedia: Pick<IProductMedia, 'id'>): number {
    return productMedia.id;
  }

  compareProductMedia(o1: Pick<IProductMedia, 'id'> | null, o2: Pick<IProductMedia, 'id'> | null): boolean {
    return o1 && o2 ? this.getProductMediaIdentifier(o1) === this.getProductMediaIdentifier(o2) : o1 === o2;
  }

  addProductMediaToCollectionIfMissing<Type extends Pick<IProductMedia, 'id'>>(
    productMediaCollection: Type[],
    ...productMediasToCheck: (Type | null | undefined)[]
  ): Type[] {
    const productMedias: Type[] = productMediasToCheck.filter(isPresent);
    if (productMedias.length > 0) {
      const productMediaCollectionIdentifiers = productMediaCollection.map(
        productMediaItem => this.getProductMediaIdentifier(productMediaItem)!
      );
      const productMediasToAdd = productMedias.filter(productMediaItem => {
        const productMediaIdentifier = this.getProductMediaIdentifier(productMediaItem);
        if (productMediaCollectionIdentifiers.includes(productMediaIdentifier)) {
          return false;
        }
        productMediaCollectionIdentifiers.push(productMediaIdentifier);
        return true;
      });
      return [...productMediasToAdd, ...productMediaCollection];
    }
    return productMediaCollection;
  }

  protected convertDateFromClient<T extends IProductMedia | NewProductMedia | PartialUpdateProductMedia>(productMedia: T): RestOf<T> {
    return {
      ...productMedia,
      createdDate: productMedia.createdDate?.toJSON() ?? null,
      modifiedDate: productMedia.modifiedDate?.toJSON() ?? null,
    };
  }

  protected convertDateFromServer(restProductMedia: RestProductMedia): IProductMedia {
    return {
      ...restProductMedia,
      createdDate: restProductMedia.createdDate ? dayjs(restProductMedia.createdDate) : undefined,
      modifiedDate: restProductMedia.modifiedDate ? dayjs(restProductMedia.modifiedDate) : undefined,
    };
  }

  protected convertResponseFromServer(res: HttpResponse<RestProductMedia>): HttpResponse<IProductMedia> {
    return res.clone({
      body: res.body ? this.convertDateFromServer(res.body) : null,
    });
  }

  protected convertResponseArrayFromServer(res: HttpResponse<RestProductMedia[]>): HttpResponse<IProductMedia[]> {
    return res.clone({
      body: res.body ? res.body.map(item => this.convertDateFromServer(item)) : null,
    });
  }
}
