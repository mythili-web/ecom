import { Injectable } from '@angular/core';
import { HttpClient, HttpResponse } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import dayjs from 'dayjs/esm';

import { isPresent } from 'app/core/util/operators';
import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { SearchWithPagination } from 'app/core/request/request.model';
import { IGiftCardTransaction, NewGiftCardTransaction } from '../gift-card-transaction.model';

export type PartialUpdateGiftCardTransaction = Partial<IGiftCardTransaction> & Pick<IGiftCardTransaction, 'id'>;

type RestOf<T extends IGiftCardTransaction | NewGiftCardTransaction> = Omit<T, 'transactionDate' | 'reversedAt'> & {
  transactionDate?: string | null;
  reversedAt?: string | null;
};

export type RestGiftCardTransaction = RestOf<IGiftCardTransaction>;

export type NewRestGiftCardTransaction = RestOf<NewGiftCardTransaction>;

export type PartialUpdateRestGiftCardTransaction = RestOf<PartialUpdateGiftCardTransaction>;

export type EntityResponseType = HttpResponse<IGiftCardTransaction>;
export type EntityArrayResponseType = HttpResponse<IGiftCardTransaction[]>;

@Injectable({ providedIn: 'root' })
export class GiftCardTransactionService {
  protected resourceUrl = this.applicationConfigService.getEndpointFor('api/gift-card-transactions');
  protected resourceSearchUrl = this.applicationConfigService.getEndpointFor('api/_search/gift-card-transactions');

  constructor(protected http: HttpClient, protected applicationConfigService: ApplicationConfigService) {}

  create(giftCardTransaction: NewGiftCardTransaction): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(giftCardTransaction);
    return this.http
      .post<RestGiftCardTransaction>(this.resourceUrl, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  update(giftCardTransaction: IGiftCardTransaction): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(giftCardTransaction);
    return this.http
      .put<RestGiftCardTransaction>(`${this.resourceUrl}/${this.getGiftCardTransactionIdentifier(giftCardTransaction)}`, copy, {
        observe: 'response',
      })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  partialUpdate(giftCardTransaction: PartialUpdateGiftCardTransaction): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(giftCardTransaction);
    return this.http
      .patch<RestGiftCardTransaction>(`${this.resourceUrl}/${this.getGiftCardTransactionIdentifier(giftCardTransaction)}`, copy, {
        observe: 'response',
      })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  find(id: number): Observable<EntityResponseType> {
    return this.http
      .get<RestGiftCardTransaction>(`${this.resourceUrl}/${id}`, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  query(req?: any): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestGiftCardTransaction[]>(this.resourceUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  delete(id: number): Observable<HttpResponse<{}>> {
    return this.http.delete(`${this.resourceUrl}/${id}`, { observe: 'response' });
  }

  search(req: SearchWithPagination): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestGiftCardTransaction[]>(this.resourceSearchUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  getGiftCardTransactionIdentifier(giftCardTransaction: Pick<IGiftCardTransaction, 'id'>): number {
    return giftCardTransaction.id;
  }

  compareGiftCardTransaction(o1: Pick<IGiftCardTransaction, 'id'> | null, o2: Pick<IGiftCardTransaction, 'id'> | null): boolean {
    return o1 && o2 ? this.getGiftCardTransactionIdentifier(o1) === this.getGiftCardTransactionIdentifier(o2) : o1 === o2;
  }

  addGiftCardTransactionToCollectionIfMissing<Type extends Pick<IGiftCardTransaction, 'id'>>(
    giftCardTransactionCollection: Type[],
    ...giftCardTransactionsToCheck: (Type | null | undefined)[]
  ): Type[] {
    const giftCardTransactions: Type[] = giftCardTransactionsToCheck.filter(isPresent);
    if (giftCardTransactions.length > 0) {
      const giftCardTransactionCollectionIdentifiers = giftCardTransactionCollection.map(
        giftCardTransactionItem => this.getGiftCardTransactionIdentifier(giftCardTransactionItem)!
      );
      const giftCardTransactionsToAdd = giftCardTransactions.filter(giftCardTransactionItem => {
        const giftCardTransactionIdentifier = this.getGiftCardTransactionIdentifier(giftCardTransactionItem);
        if (giftCardTransactionCollectionIdentifiers.includes(giftCardTransactionIdentifier)) {
          return false;
        }
        giftCardTransactionCollectionIdentifiers.push(giftCardTransactionIdentifier);
        return true;
      });
      return [...giftCardTransactionsToAdd, ...giftCardTransactionCollection];
    }
    return giftCardTransactionCollection;
  }

  protected convertDateFromClient<T extends IGiftCardTransaction | NewGiftCardTransaction | PartialUpdateGiftCardTransaction>(
    giftCardTransaction: T
  ): RestOf<T> {
    return {
      ...giftCardTransaction,
      transactionDate: giftCardTransaction.transactionDate?.toJSON() ?? null,
      reversedAt: giftCardTransaction.reversedAt?.toJSON() ?? null,
    };
  }

  protected convertDateFromServer(restGiftCardTransaction: RestGiftCardTransaction): IGiftCardTransaction {
    return {
      ...restGiftCardTransaction,
      transactionDate: restGiftCardTransaction.transactionDate ? dayjs(restGiftCardTransaction.transactionDate) : undefined,
      reversedAt: restGiftCardTransaction.reversedAt ? dayjs(restGiftCardTransaction.reversedAt) : undefined,
    };
  }

  protected convertResponseFromServer(res: HttpResponse<RestGiftCardTransaction>): HttpResponse<IGiftCardTransaction> {
    return res.clone({
      body: res.body ? this.convertDateFromServer(res.body) : null,
    });
  }

  protected convertResponseArrayFromServer(res: HttpResponse<RestGiftCardTransaction[]>): HttpResponse<IGiftCardTransaction[]> {
    return res.clone({
      body: res.body ? res.body.map(item => this.convertDateFromServer(item)) : null,
    });
  }
}
