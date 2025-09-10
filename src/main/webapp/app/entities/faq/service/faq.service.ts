import { Injectable } from '@angular/core';
import { HttpClient, HttpResponse } from '@angular/common/http';
import { Observable } from 'rxjs';

import { isPresent } from 'app/core/util/operators';
import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { SearchWithPagination } from 'app/core/request/request.model';
import { IFAQ, NewFAQ } from '../faq.model';

export type PartialUpdateFAQ = Partial<IFAQ> & Pick<IFAQ, 'id'>;

export type EntityResponseType = HttpResponse<IFAQ>;
export type EntityArrayResponseType = HttpResponse<IFAQ[]>;

@Injectable({ providedIn: 'root' })
export class FAQService {
  protected resourceUrl = this.applicationConfigService.getEndpointFor('api/faqs');
  protected resourceSearchUrl = this.applicationConfigService.getEndpointFor('api/_search/faqs');

  constructor(protected http: HttpClient, protected applicationConfigService: ApplicationConfigService) {}

  create(fAQ: NewFAQ): Observable<EntityResponseType> {
    return this.http.post<IFAQ>(this.resourceUrl, fAQ, { observe: 'response' });
  }

  update(fAQ: IFAQ): Observable<EntityResponseType> {
    return this.http.put<IFAQ>(`${this.resourceUrl}/${this.getFAQIdentifier(fAQ)}`, fAQ, { observe: 'response' });
  }

  partialUpdate(fAQ: PartialUpdateFAQ): Observable<EntityResponseType> {
    return this.http.patch<IFAQ>(`${this.resourceUrl}/${this.getFAQIdentifier(fAQ)}`, fAQ, { observe: 'response' });
  }

  find(id: number): Observable<EntityResponseType> {
    return this.http.get<IFAQ>(`${this.resourceUrl}/${id}`, { observe: 'response' });
  }

  query(req?: any): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http.get<IFAQ[]>(this.resourceUrl, { params: options, observe: 'response' });
  }

  delete(id: number): Observable<HttpResponse<{}>> {
    return this.http.delete(`${this.resourceUrl}/${id}`, { observe: 'response' });
  }

  search(req: SearchWithPagination): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http.get<IFAQ[]>(this.resourceSearchUrl, { params: options, observe: 'response' });
  }

  getFAQIdentifier(fAQ: Pick<IFAQ, 'id'>): number {
    return fAQ.id;
  }

  compareFAQ(o1: Pick<IFAQ, 'id'> | null, o2: Pick<IFAQ, 'id'> | null): boolean {
    return o1 && o2 ? this.getFAQIdentifier(o1) === this.getFAQIdentifier(o2) : o1 === o2;
  }

  addFAQToCollectionIfMissing<Type extends Pick<IFAQ, 'id'>>(fAQCollection: Type[], ...fAQSToCheck: (Type | null | undefined)[]): Type[] {
    const fAQS: Type[] = fAQSToCheck.filter(isPresent);
    if (fAQS.length > 0) {
      const fAQCollectionIdentifiers = fAQCollection.map(fAQItem => this.getFAQIdentifier(fAQItem)!);
      const fAQSToAdd = fAQS.filter(fAQItem => {
        const fAQIdentifier = this.getFAQIdentifier(fAQItem);
        if (fAQCollectionIdentifiers.includes(fAQIdentifier)) {
          return false;
        }
        fAQCollectionIdentifiers.push(fAQIdentifier);
        return true;
      });
      return [...fAQSToAdd, ...fAQCollection];
    }
    return fAQCollection;
  }
}
