import { Injectable } from '@angular/core';
import { HttpClient, HttpResponse } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import dayjs from 'dayjs/esm';

import { isPresent } from 'app/core/util/operators';
import { DATE_FORMAT } from 'app/config/input.constants';
import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { SearchWithPagination } from 'app/core/request/request.model';
import { IGiftCard, NewGiftCard } from '../gift-card.model';

export type PartialUpdateGiftCard = Partial<IGiftCard> & Pick<IGiftCard, 'id'>;

type RestOf<T extends IGiftCard | NewGiftCard> = Omit<
  T,
  'issuedDate' | 'activationDate' | 'expiryDate' | 'scheduledDeliveryDate' | 'deliveredAt' | 'lastUsedAt' | 'createdAt' | 'updatedAt'
> & {
  issuedDate?: string | null;
  activationDate?: string | null;
  expiryDate?: string | null;
  scheduledDeliveryDate?: string | null;
  deliveredAt?: string | null;
  lastUsedAt?: string | null;
  createdAt?: string | null;
  updatedAt?: string | null;
};

export type RestGiftCard = RestOf<IGiftCard>;

export type NewRestGiftCard = RestOf<NewGiftCard>;

export type PartialUpdateRestGiftCard = RestOf<PartialUpdateGiftCard>;

export type EntityResponseType = HttpResponse<IGiftCard>;
export type EntityArrayResponseType = HttpResponse<IGiftCard[]>;

@Injectable({ providedIn: 'root' })
export class GiftCardService {
  protected resourceUrl = this.applicationConfigService.getEndpointFor('api/gift-cards');
  protected resourceSearchUrl = this.applicationConfigService.getEndpointFor('api/_search/gift-cards');

  constructor(protected http: HttpClient, protected applicationConfigService: ApplicationConfigService) {}

  create(giftCard: NewGiftCard): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(giftCard);
    return this.http
      .post<RestGiftCard>(this.resourceUrl, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  update(giftCard: IGiftCard): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(giftCard);
    return this.http
      .put<RestGiftCard>(`${this.resourceUrl}/${this.getGiftCardIdentifier(giftCard)}`, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  partialUpdate(giftCard: PartialUpdateGiftCard): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(giftCard);
    return this.http
      .patch<RestGiftCard>(`${this.resourceUrl}/${this.getGiftCardIdentifier(giftCard)}`, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  find(id: number): Observable<EntityResponseType> {
    return this.http
      .get<RestGiftCard>(`${this.resourceUrl}/${id}`, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  query(req?: any): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestGiftCard[]>(this.resourceUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  delete(id: number): Observable<HttpResponse<{}>> {
    return this.http.delete(`${this.resourceUrl}/${id}`, { observe: 'response' });
  }

  search(req: SearchWithPagination): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestGiftCard[]>(this.resourceSearchUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  getGiftCardIdentifier(giftCard: Pick<IGiftCard, 'id'>): number {
    return giftCard.id;
  }

  compareGiftCard(o1: Pick<IGiftCard, 'id'> | null, o2: Pick<IGiftCard, 'id'> | null): boolean {
    return o1 && o2 ? this.getGiftCardIdentifier(o1) === this.getGiftCardIdentifier(o2) : o1 === o2;
  }

  addGiftCardToCollectionIfMissing<Type extends Pick<IGiftCard, 'id'>>(
    giftCardCollection: Type[],
    ...giftCardsToCheck: (Type | null | undefined)[]
  ): Type[] {
    const giftCards: Type[] = giftCardsToCheck.filter(isPresent);
    if (giftCards.length > 0) {
      const giftCardCollectionIdentifiers = giftCardCollection.map(giftCardItem => this.getGiftCardIdentifier(giftCardItem)!);
      const giftCardsToAdd = giftCards.filter(giftCardItem => {
        const giftCardIdentifier = this.getGiftCardIdentifier(giftCardItem);
        if (giftCardCollectionIdentifiers.includes(giftCardIdentifier)) {
          return false;
        }
        giftCardCollectionIdentifiers.push(giftCardIdentifier);
        return true;
      });
      return [...giftCardsToAdd, ...giftCardCollection];
    }
    return giftCardCollection;
  }

  protected convertDateFromClient<T extends IGiftCard | NewGiftCard | PartialUpdateGiftCard>(giftCard: T): RestOf<T> {
    return {
      ...giftCard,
      issuedDate: giftCard.issuedDate?.toJSON() ?? null,
      activationDate: giftCard.activationDate?.toJSON() ?? null,
      expiryDate: giftCard.expiryDate?.format(DATE_FORMAT) ?? null,
      scheduledDeliveryDate: giftCard.scheduledDeliveryDate?.format(DATE_FORMAT) ?? null,
      deliveredAt: giftCard.deliveredAt?.toJSON() ?? null,
      lastUsedAt: giftCard.lastUsedAt?.toJSON() ?? null,
      createdAt: giftCard.createdAt?.toJSON() ?? null,
      updatedAt: giftCard.updatedAt?.toJSON() ?? null,
    };
  }

  protected convertDateFromServer(restGiftCard: RestGiftCard): IGiftCard {
    return {
      ...restGiftCard,
      issuedDate: restGiftCard.issuedDate ? dayjs(restGiftCard.issuedDate) : undefined,
      activationDate: restGiftCard.activationDate ? dayjs(restGiftCard.activationDate) : undefined,
      expiryDate: restGiftCard.expiryDate ? dayjs(restGiftCard.expiryDate) : undefined,
      scheduledDeliveryDate: restGiftCard.scheduledDeliveryDate ? dayjs(restGiftCard.scheduledDeliveryDate) : undefined,
      deliveredAt: restGiftCard.deliveredAt ? dayjs(restGiftCard.deliveredAt) : undefined,
      lastUsedAt: restGiftCard.lastUsedAt ? dayjs(restGiftCard.lastUsedAt) : undefined,
      createdAt: restGiftCard.createdAt ? dayjs(restGiftCard.createdAt) : undefined,
      updatedAt: restGiftCard.updatedAt ? dayjs(restGiftCard.updatedAt) : undefined,
    };
  }

  protected convertResponseFromServer(res: HttpResponse<RestGiftCard>): HttpResponse<IGiftCard> {
    return res.clone({
      body: res.body ? this.convertDateFromServer(res.body) : null,
    });
  }

  protected convertResponseArrayFromServer(res: HttpResponse<RestGiftCard[]>): HttpResponse<IGiftCard[]> {
    return res.clone({
      body: res.body ? res.body.map(item => this.convertDateFromServer(item)) : null,
    });
  }
}
