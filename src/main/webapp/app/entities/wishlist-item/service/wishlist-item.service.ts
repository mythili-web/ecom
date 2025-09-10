import { Injectable } from '@angular/core';
import { HttpClient, HttpResponse } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import dayjs from 'dayjs/esm';

import { isPresent } from 'app/core/util/operators';
import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { SearchWithPagination } from 'app/core/request/request.model';
import { IWishlistItem, NewWishlistItem } from '../wishlist-item.model';

export type PartialUpdateWishlistItem = Partial<IWishlistItem> & Pick<IWishlistItem, 'id'>;

type RestOf<T extends IWishlistItem | NewWishlistItem> = Omit<T, 'addedAt'> & {
  addedAt?: string | null;
};

export type RestWishlistItem = RestOf<IWishlistItem>;

export type NewRestWishlistItem = RestOf<NewWishlistItem>;

export type PartialUpdateRestWishlistItem = RestOf<PartialUpdateWishlistItem>;

export type EntityResponseType = HttpResponse<IWishlistItem>;
export type EntityArrayResponseType = HttpResponse<IWishlistItem[]>;

@Injectable({ providedIn: 'root' })
export class WishlistItemService {
  protected resourceUrl = this.applicationConfigService.getEndpointFor('api/wishlist-items');
  protected resourceSearchUrl = this.applicationConfigService.getEndpointFor('api/_search/wishlist-items');

  constructor(protected http: HttpClient, protected applicationConfigService: ApplicationConfigService) {}

  create(wishlistItem: NewWishlistItem): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(wishlistItem);
    return this.http
      .post<RestWishlistItem>(this.resourceUrl, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  update(wishlistItem: IWishlistItem): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(wishlistItem);
    return this.http
      .put<RestWishlistItem>(`${this.resourceUrl}/${this.getWishlistItemIdentifier(wishlistItem)}`, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  partialUpdate(wishlistItem: PartialUpdateWishlistItem): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(wishlistItem);
    return this.http
      .patch<RestWishlistItem>(`${this.resourceUrl}/${this.getWishlistItemIdentifier(wishlistItem)}`, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  find(id: number): Observable<EntityResponseType> {
    return this.http
      .get<RestWishlistItem>(`${this.resourceUrl}/${id}`, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  query(req?: any): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestWishlistItem[]>(this.resourceUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  delete(id: number): Observable<HttpResponse<{}>> {
    return this.http.delete(`${this.resourceUrl}/${id}`, { observe: 'response' });
  }

  search(req: SearchWithPagination): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestWishlistItem[]>(this.resourceSearchUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  getWishlistItemIdentifier(wishlistItem: Pick<IWishlistItem, 'id'>): number {
    return wishlistItem.id;
  }

  compareWishlistItem(o1: Pick<IWishlistItem, 'id'> | null, o2: Pick<IWishlistItem, 'id'> | null): boolean {
    return o1 && o2 ? this.getWishlistItemIdentifier(o1) === this.getWishlistItemIdentifier(o2) : o1 === o2;
  }

  addWishlistItemToCollectionIfMissing<Type extends Pick<IWishlistItem, 'id'>>(
    wishlistItemCollection: Type[],
    ...wishlistItemsToCheck: (Type | null | undefined)[]
  ): Type[] {
    const wishlistItems: Type[] = wishlistItemsToCheck.filter(isPresent);
    if (wishlistItems.length > 0) {
      const wishlistItemCollectionIdentifiers = wishlistItemCollection.map(
        wishlistItemItem => this.getWishlistItemIdentifier(wishlistItemItem)!
      );
      const wishlistItemsToAdd = wishlistItems.filter(wishlistItemItem => {
        const wishlistItemIdentifier = this.getWishlistItemIdentifier(wishlistItemItem);
        if (wishlistItemCollectionIdentifiers.includes(wishlistItemIdentifier)) {
          return false;
        }
        wishlistItemCollectionIdentifiers.push(wishlistItemIdentifier);
        return true;
      });
      return [...wishlistItemsToAdd, ...wishlistItemCollection];
    }
    return wishlistItemCollection;
  }

  protected convertDateFromClient<T extends IWishlistItem | NewWishlistItem | PartialUpdateWishlistItem>(wishlistItem: T): RestOf<T> {
    return {
      ...wishlistItem,
      addedAt: wishlistItem.addedAt?.toJSON() ?? null,
    };
  }

  protected convertDateFromServer(restWishlistItem: RestWishlistItem): IWishlistItem {
    return {
      ...restWishlistItem,
      addedAt: restWishlistItem.addedAt ? dayjs(restWishlistItem.addedAt) : undefined,
    };
  }

  protected convertResponseFromServer(res: HttpResponse<RestWishlistItem>): HttpResponse<IWishlistItem> {
    return res.clone({
      body: res.body ? this.convertDateFromServer(res.body) : null,
    });
  }

  protected convertResponseArrayFromServer(res: HttpResponse<RestWishlistItem[]>): HttpResponse<IWishlistItem[]> {
    return res.clone({
      body: res.body ? res.body.map(item => this.convertDateFromServer(item)) : null,
    });
  }
}
