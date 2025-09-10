import { Injectable } from '@angular/core';
import { HttpClient, HttpResponse } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import dayjs from 'dayjs/esm';

import { isPresent } from 'app/core/util/operators';
import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { SearchWithPagination } from 'app/core/request/request.model';
import { IGiftCardDesign, NewGiftCardDesign } from '../gift-card-design.model';

export type PartialUpdateGiftCardDesign = Partial<IGiftCardDesign> & Pick<IGiftCardDesign, 'id'>;

type RestOf<T extends IGiftCardDesign | NewGiftCardDesign> = Omit<T, 'createdAt'> & {
  createdAt?: string | null;
};

export type RestGiftCardDesign = RestOf<IGiftCardDesign>;

export type NewRestGiftCardDesign = RestOf<NewGiftCardDesign>;

export type PartialUpdateRestGiftCardDesign = RestOf<PartialUpdateGiftCardDesign>;

export type EntityResponseType = HttpResponse<IGiftCardDesign>;
export type EntityArrayResponseType = HttpResponse<IGiftCardDesign[]>;

@Injectable({ providedIn: 'root' })
export class GiftCardDesignService {
  protected resourceUrl = this.applicationConfigService.getEndpointFor('api/gift-card-designs');
  protected resourceSearchUrl = this.applicationConfigService.getEndpointFor('api/_search/gift-card-designs');

  constructor(protected http: HttpClient, protected applicationConfigService: ApplicationConfigService) {}

  create(giftCardDesign: NewGiftCardDesign): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(giftCardDesign);
    return this.http
      .post<RestGiftCardDesign>(this.resourceUrl, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  update(giftCardDesign: IGiftCardDesign): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(giftCardDesign);
    return this.http
      .put<RestGiftCardDesign>(`${this.resourceUrl}/${this.getGiftCardDesignIdentifier(giftCardDesign)}`, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  partialUpdate(giftCardDesign: PartialUpdateGiftCardDesign): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(giftCardDesign);
    return this.http
      .patch<RestGiftCardDesign>(`${this.resourceUrl}/${this.getGiftCardDesignIdentifier(giftCardDesign)}`, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  find(id: number): Observable<EntityResponseType> {
    return this.http
      .get<RestGiftCardDesign>(`${this.resourceUrl}/${id}`, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  query(req?: any): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestGiftCardDesign[]>(this.resourceUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  delete(id: number): Observable<HttpResponse<{}>> {
    return this.http.delete(`${this.resourceUrl}/${id}`, { observe: 'response' });
  }

  search(req: SearchWithPagination): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestGiftCardDesign[]>(this.resourceSearchUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  getGiftCardDesignIdentifier(giftCardDesign: Pick<IGiftCardDesign, 'id'>): number {
    return giftCardDesign.id;
  }

  compareGiftCardDesign(o1: Pick<IGiftCardDesign, 'id'> | null, o2: Pick<IGiftCardDesign, 'id'> | null): boolean {
    return o1 && o2 ? this.getGiftCardDesignIdentifier(o1) === this.getGiftCardDesignIdentifier(o2) : o1 === o2;
  }

  addGiftCardDesignToCollectionIfMissing<Type extends Pick<IGiftCardDesign, 'id'>>(
    giftCardDesignCollection: Type[],
    ...giftCardDesignsToCheck: (Type | null | undefined)[]
  ): Type[] {
    const giftCardDesigns: Type[] = giftCardDesignsToCheck.filter(isPresent);
    if (giftCardDesigns.length > 0) {
      const giftCardDesignCollectionIdentifiers = giftCardDesignCollection.map(
        giftCardDesignItem => this.getGiftCardDesignIdentifier(giftCardDesignItem)!
      );
      const giftCardDesignsToAdd = giftCardDesigns.filter(giftCardDesignItem => {
        const giftCardDesignIdentifier = this.getGiftCardDesignIdentifier(giftCardDesignItem);
        if (giftCardDesignCollectionIdentifiers.includes(giftCardDesignIdentifier)) {
          return false;
        }
        giftCardDesignCollectionIdentifiers.push(giftCardDesignIdentifier);
        return true;
      });
      return [...giftCardDesignsToAdd, ...giftCardDesignCollection];
    }
    return giftCardDesignCollection;
  }

  protected convertDateFromClient<T extends IGiftCardDesign | NewGiftCardDesign | PartialUpdateGiftCardDesign>(
    giftCardDesign: T
  ): RestOf<T> {
    return {
      ...giftCardDesign,
      createdAt: giftCardDesign.createdAt?.toJSON() ?? null,
    };
  }

  protected convertDateFromServer(restGiftCardDesign: RestGiftCardDesign): IGiftCardDesign {
    return {
      ...restGiftCardDesign,
      createdAt: restGiftCardDesign.createdAt ? dayjs(restGiftCardDesign.createdAt) : undefined,
    };
  }

  protected convertResponseFromServer(res: HttpResponse<RestGiftCardDesign>): HttpResponse<IGiftCardDesign> {
    return res.clone({
      body: res.body ? this.convertDateFromServer(res.body) : null,
    });
  }

  protected convertResponseArrayFromServer(res: HttpResponse<RestGiftCardDesign[]>): HttpResponse<IGiftCardDesign[]> {
    return res.clone({
      body: res.body ? res.body.map(item => this.convertDateFromServer(item)) : null,
    });
  }
}
