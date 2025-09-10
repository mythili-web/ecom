import { Injectable } from '@angular/core';
import { HttpClient, HttpResponse } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import dayjs from 'dayjs/esm';

import { isPresent } from 'app/core/util/operators';
import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { SearchWithPagination } from 'app/core/request/request.model';
import { ITicketEscalation, NewTicketEscalation } from '../ticket-escalation.model';

export type PartialUpdateTicketEscalation = Partial<ITicketEscalation> & Pick<ITicketEscalation, 'id'>;

type RestOf<T extends ITicketEscalation | NewTicketEscalation> = Omit<T, 'escalatedDate' | 'acknowledgedDate' | 'resolvedDate'> & {
  escalatedDate?: string | null;
  acknowledgedDate?: string | null;
  resolvedDate?: string | null;
};

export type RestTicketEscalation = RestOf<ITicketEscalation>;

export type NewRestTicketEscalation = RestOf<NewTicketEscalation>;

export type PartialUpdateRestTicketEscalation = RestOf<PartialUpdateTicketEscalation>;

export type EntityResponseType = HttpResponse<ITicketEscalation>;
export type EntityArrayResponseType = HttpResponse<ITicketEscalation[]>;

@Injectable({ providedIn: 'root' })
export class TicketEscalationService {
  protected resourceUrl = this.applicationConfigService.getEndpointFor('api/ticket-escalations');
  protected resourceSearchUrl = this.applicationConfigService.getEndpointFor('api/_search/ticket-escalations');

  constructor(protected http: HttpClient, protected applicationConfigService: ApplicationConfigService) {}

  create(ticketEscalation: NewTicketEscalation): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(ticketEscalation);
    return this.http
      .post<RestTicketEscalation>(this.resourceUrl, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  update(ticketEscalation: ITicketEscalation): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(ticketEscalation);
    return this.http
      .put<RestTicketEscalation>(`${this.resourceUrl}/${this.getTicketEscalationIdentifier(ticketEscalation)}`, copy, {
        observe: 'response',
      })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  partialUpdate(ticketEscalation: PartialUpdateTicketEscalation): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(ticketEscalation);
    return this.http
      .patch<RestTicketEscalation>(`${this.resourceUrl}/${this.getTicketEscalationIdentifier(ticketEscalation)}`, copy, {
        observe: 'response',
      })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  find(id: number): Observable<EntityResponseType> {
    return this.http
      .get<RestTicketEscalation>(`${this.resourceUrl}/${id}`, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  query(req?: any): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestTicketEscalation[]>(this.resourceUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  delete(id: number): Observable<HttpResponse<{}>> {
    return this.http.delete(`${this.resourceUrl}/${id}`, { observe: 'response' });
  }

  search(req: SearchWithPagination): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestTicketEscalation[]>(this.resourceSearchUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  getTicketEscalationIdentifier(ticketEscalation: Pick<ITicketEscalation, 'id'>): number {
    return ticketEscalation.id;
  }

  compareTicketEscalation(o1: Pick<ITicketEscalation, 'id'> | null, o2: Pick<ITicketEscalation, 'id'> | null): boolean {
    return o1 && o2 ? this.getTicketEscalationIdentifier(o1) === this.getTicketEscalationIdentifier(o2) : o1 === o2;
  }

  addTicketEscalationToCollectionIfMissing<Type extends Pick<ITicketEscalation, 'id'>>(
    ticketEscalationCollection: Type[],
    ...ticketEscalationsToCheck: (Type | null | undefined)[]
  ): Type[] {
    const ticketEscalations: Type[] = ticketEscalationsToCheck.filter(isPresent);
    if (ticketEscalations.length > 0) {
      const ticketEscalationCollectionIdentifiers = ticketEscalationCollection.map(
        ticketEscalationItem => this.getTicketEscalationIdentifier(ticketEscalationItem)!
      );
      const ticketEscalationsToAdd = ticketEscalations.filter(ticketEscalationItem => {
        const ticketEscalationIdentifier = this.getTicketEscalationIdentifier(ticketEscalationItem);
        if (ticketEscalationCollectionIdentifiers.includes(ticketEscalationIdentifier)) {
          return false;
        }
        ticketEscalationCollectionIdentifiers.push(ticketEscalationIdentifier);
        return true;
      });
      return [...ticketEscalationsToAdd, ...ticketEscalationCollection];
    }
    return ticketEscalationCollection;
  }

  protected convertDateFromClient<T extends ITicketEscalation | NewTicketEscalation | PartialUpdateTicketEscalation>(
    ticketEscalation: T
  ): RestOf<T> {
    return {
      ...ticketEscalation,
      escalatedDate: ticketEscalation.escalatedDate?.toJSON() ?? null,
      acknowledgedDate: ticketEscalation.acknowledgedDate?.toJSON() ?? null,
      resolvedDate: ticketEscalation.resolvedDate?.toJSON() ?? null,
    };
  }

  protected convertDateFromServer(restTicketEscalation: RestTicketEscalation): ITicketEscalation {
    return {
      ...restTicketEscalation,
      escalatedDate: restTicketEscalation.escalatedDate ? dayjs(restTicketEscalation.escalatedDate) : undefined,
      acknowledgedDate: restTicketEscalation.acknowledgedDate ? dayjs(restTicketEscalation.acknowledgedDate) : undefined,
      resolvedDate: restTicketEscalation.resolvedDate ? dayjs(restTicketEscalation.resolvedDate) : undefined,
    };
  }

  protected convertResponseFromServer(res: HttpResponse<RestTicketEscalation>): HttpResponse<ITicketEscalation> {
    return res.clone({
      body: res.body ? this.convertDateFromServer(res.body) : null,
    });
  }

  protected convertResponseArrayFromServer(res: HttpResponse<RestTicketEscalation[]>): HttpResponse<ITicketEscalation[]> {
    return res.clone({
      body: res.body ? res.body.map(item => this.convertDateFromServer(item)) : null,
    });
  }
}
