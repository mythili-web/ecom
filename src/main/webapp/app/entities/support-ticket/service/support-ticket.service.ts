import { Injectable } from '@angular/core';
import { HttpClient, HttpResponse } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import dayjs from 'dayjs/esm';

import { isPresent } from 'app/core/util/operators';
import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { SearchWithPagination } from 'app/core/request/request.model';
import { ISupportTicket, NewSupportTicket } from '../support-ticket.model';

export type PartialUpdateSupportTicket = Partial<ISupportTicket> & Pick<ISupportTicket, 'id'>;

type RestOf<T extends ISupportTicket | NewSupportTicket> = Omit<
  T,
  'estimatedResolutionTime' | 'actualResolutionTime' | 'lastActivity' | 'createdDate' | 'updatedDate' | 'resolvedDate' | 'closedDate'
> & {
  estimatedResolutionTime?: string | null;
  actualResolutionTime?: string | null;
  lastActivity?: string | null;
  createdDate?: string | null;
  updatedDate?: string | null;
  resolvedDate?: string | null;
  closedDate?: string | null;
};

export type RestSupportTicket = RestOf<ISupportTicket>;

export type NewRestSupportTicket = RestOf<NewSupportTicket>;

export type PartialUpdateRestSupportTicket = RestOf<PartialUpdateSupportTicket>;

export type EntityResponseType = HttpResponse<ISupportTicket>;
export type EntityArrayResponseType = HttpResponse<ISupportTicket[]>;

@Injectable({ providedIn: 'root' })
export class SupportTicketService {
  protected resourceUrl = this.applicationConfigService.getEndpointFor('api/support-tickets');
  protected resourceSearchUrl = this.applicationConfigService.getEndpointFor('api/_search/support-tickets');

  constructor(protected http: HttpClient, protected applicationConfigService: ApplicationConfigService) {}

  create(supportTicket: NewSupportTicket): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(supportTicket);
    return this.http
      .post<RestSupportTicket>(this.resourceUrl, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  update(supportTicket: ISupportTicket): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(supportTicket);
    return this.http
      .put<RestSupportTicket>(`${this.resourceUrl}/${this.getSupportTicketIdentifier(supportTicket)}`, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  partialUpdate(supportTicket: PartialUpdateSupportTicket): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(supportTicket);
    return this.http
      .patch<RestSupportTicket>(`${this.resourceUrl}/${this.getSupportTicketIdentifier(supportTicket)}`, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  find(id: number): Observable<EntityResponseType> {
    return this.http
      .get<RestSupportTicket>(`${this.resourceUrl}/${id}`, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  query(req?: any): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestSupportTicket[]>(this.resourceUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  delete(id: number): Observable<HttpResponse<{}>> {
    return this.http.delete(`${this.resourceUrl}/${id}`, { observe: 'response' });
  }

  search(req: SearchWithPagination): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestSupportTicket[]>(this.resourceSearchUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  getSupportTicketIdentifier(supportTicket: Pick<ISupportTicket, 'id'>): number {
    return supportTicket.id;
  }

  compareSupportTicket(o1: Pick<ISupportTicket, 'id'> | null, o2: Pick<ISupportTicket, 'id'> | null): boolean {
    return o1 && o2 ? this.getSupportTicketIdentifier(o1) === this.getSupportTicketIdentifier(o2) : o1 === o2;
  }

  addSupportTicketToCollectionIfMissing<Type extends Pick<ISupportTicket, 'id'>>(
    supportTicketCollection: Type[],
    ...supportTicketsToCheck: (Type | null | undefined)[]
  ): Type[] {
    const supportTickets: Type[] = supportTicketsToCheck.filter(isPresent);
    if (supportTickets.length > 0) {
      const supportTicketCollectionIdentifiers = supportTicketCollection.map(
        supportTicketItem => this.getSupportTicketIdentifier(supportTicketItem)!
      );
      const supportTicketsToAdd = supportTickets.filter(supportTicketItem => {
        const supportTicketIdentifier = this.getSupportTicketIdentifier(supportTicketItem);
        if (supportTicketCollectionIdentifiers.includes(supportTicketIdentifier)) {
          return false;
        }
        supportTicketCollectionIdentifiers.push(supportTicketIdentifier);
        return true;
      });
      return [...supportTicketsToAdd, ...supportTicketCollection];
    }
    return supportTicketCollection;
  }

  protected convertDateFromClient<T extends ISupportTicket | NewSupportTicket | PartialUpdateSupportTicket>(supportTicket: T): RestOf<T> {
    return {
      ...supportTicket,
      estimatedResolutionTime: supportTicket.estimatedResolutionTime?.toJSON() ?? null,
      actualResolutionTime: supportTicket.actualResolutionTime?.toJSON() ?? null,
      lastActivity: supportTicket.lastActivity?.toJSON() ?? null,
      createdDate: supportTicket.createdDate?.toJSON() ?? null,
      updatedDate: supportTicket.updatedDate?.toJSON() ?? null,
      resolvedDate: supportTicket.resolvedDate?.toJSON() ?? null,
      closedDate: supportTicket.closedDate?.toJSON() ?? null,
    };
  }

  protected convertDateFromServer(restSupportTicket: RestSupportTicket): ISupportTicket {
    return {
      ...restSupportTicket,
      estimatedResolutionTime: restSupportTicket.estimatedResolutionTime ? dayjs(restSupportTicket.estimatedResolutionTime) : undefined,
      actualResolutionTime: restSupportTicket.actualResolutionTime ? dayjs(restSupportTicket.actualResolutionTime) : undefined,
      lastActivity: restSupportTicket.lastActivity ? dayjs(restSupportTicket.lastActivity) : undefined,
      createdDate: restSupportTicket.createdDate ? dayjs(restSupportTicket.createdDate) : undefined,
      updatedDate: restSupportTicket.updatedDate ? dayjs(restSupportTicket.updatedDate) : undefined,
      resolvedDate: restSupportTicket.resolvedDate ? dayjs(restSupportTicket.resolvedDate) : undefined,
      closedDate: restSupportTicket.closedDate ? dayjs(restSupportTicket.closedDate) : undefined,
    };
  }

  protected convertResponseFromServer(res: HttpResponse<RestSupportTicket>): HttpResponse<ISupportTicket> {
    return res.clone({
      body: res.body ? this.convertDateFromServer(res.body) : null,
    });
  }

  protected convertResponseArrayFromServer(res: HttpResponse<RestSupportTicket[]>): HttpResponse<ISupportTicket[]> {
    return res.clone({
      body: res.body ? res.body.map(item => this.convertDateFromServer(item)) : null,
    });
  }
}
