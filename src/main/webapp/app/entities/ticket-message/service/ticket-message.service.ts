import { Injectable } from '@angular/core';
import { HttpClient, HttpResponse } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import dayjs from 'dayjs/esm';

import { isPresent } from 'app/core/util/operators';
import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { SearchWithPagination } from 'app/core/request/request.model';
import { ITicketMessage, NewTicketMessage } from '../ticket-message.model';

export type PartialUpdateTicketMessage = Partial<ITicketMessage> & Pick<ITicketMessage, 'id'>;

type RestOf<T extends ITicketMessage | NewTicketMessage> = Omit<T, 'readDate' | 'editedDate' | 'createdDate'> & {
  readDate?: string | null;
  editedDate?: string | null;
  createdDate?: string | null;
};

export type RestTicketMessage = RestOf<ITicketMessage>;

export type NewRestTicketMessage = RestOf<NewTicketMessage>;

export type PartialUpdateRestTicketMessage = RestOf<PartialUpdateTicketMessage>;

export type EntityResponseType = HttpResponse<ITicketMessage>;
export type EntityArrayResponseType = HttpResponse<ITicketMessage[]>;

@Injectable({ providedIn: 'root' })
export class TicketMessageService {
  protected resourceUrl = this.applicationConfigService.getEndpointFor('api/ticket-messages');
  protected resourceSearchUrl = this.applicationConfigService.getEndpointFor('api/_search/ticket-messages');

  constructor(protected http: HttpClient, protected applicationConfigService: ApplicationConfigService) {}

  create(ticketMessage: NewTicketMessage): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(ticketMessage);
    return this.http
      .post<RestTicketMessage>(this.resourceUrl, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  update(ticketMessage: ITicketMessage): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(ticketMessage);
    return this.http
      .put<RestTicketMessage>(`${this.resourceUrl}/${this.getTicketMessageIdentifier(ticketMessage)}`, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  partialUpdate(ticketMessage: PartialUpdateTicketMessage): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(ticketMessage);
    return this.http
      .patch<RestTicketMessage>(`${this.resourceUrl}/${this.getTicketMessageIdentifier(ticketMessage)}`, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  find(id: number): Observable<EntityResponseType> {
    return this.http
      .get<RestTicketMessage>(`${this.resourceUrl}/${id}`, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  query(req?: any): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestTicketMessage[]>(this.resourceUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  delete(id: number): Observable<HttpResponse<{}>> {
    return this.http.delete(`${this.resourceUrl}/${id}`, { observe: 'response' });
  }

  search(req: SearchWithPagination): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestTicketMessage[]>(this.resourceSearchUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  getTicketMessageIdentifier(ticketMessage: Pick<ITicketMessage, 'id'>): number {
    return ticketMessage.id;
  }

  compareTicketMessage(o1: Pick<ITicketMessage, 'id'> | null, o2: Pick<ITicketMessage, 'id'> | null): boolean {
    return o1 && o2 ? this.getTicketMessageIdentifier(o1) === this.getTicketMessageIdentifier(o2) : o1 === o2;
  }

  addTicketMessageToCollectionIfMissing<Type extends Pick<ITicketMessage, 'id'>>(
    ticketMessageCollection: Type[],
    ...ticketMessagesToCheck: (Type | null | undefined)[]
  ): Type[] {
    const ticketMessages: Type[] = ticketMessagesToCheck.filter(isPresent);
    if (ticketMessages.length > 0) {
      const ticketMessageCollectionIdentifiers = ticketMessageCollection.map(
        ticketMessageItem => this.getTicketMessageIdentifier(ticketMessageItem)!
      );
      const ticketMessagesToAdd = ticketMessages.filter(ticketMessageItem => {
        const ticketMessageIdentifier = this.getTicketMessageIdentifier(ticketMessageItem);
        if (ticketMessageCollectionIdentifiers.includes(ticketMessageIdentifier)) {
          return false;
        }
        ticketMessageCollectionIdentifiers.push(ticketMessageIdentifier);
        return true;
      });
      return [...ticketMessagesToAdd, ...ticketMessageCollection];
    }
    return ticketMessageCollection;
  }

  protected convertDateFromClient<T extends ITicketMessage | NewTicketMessage | PartialUpdateTicketMessage>(ticketMessage: T): RestOf<T> {
    return {
      ...ticketMessage,
      readDate: ticketMessage.readDate?.toJSON() ?? null,
      editedDate: ticketMessage.editedDate?.toJSON() ?? null,
      createdDate: ticketMessage.createdDate?.toJSON() ?? null,
    };
  }

  protected convertDateFromServer(restTicketMessage: RestTicketMessage): ITicketMessage {
    return {
      ...restTicketMessage,
      readDate: restTicketMessage.readDate ? dayjs(restTicketMessage.readDate) : undefined,
      editedDate: restTicketMessage.editedDate ? dayjs(restTicketMessage.editedDate) : undefined,
      createdDate: restTicketMessage.createdDate ? dayjs(restTicketMessage.createdDate) : undefined,
    };
  }

  protected convertResponseFromServer(res: HttpResponse<RestTicketMessage>): HttpResponse<ITicketMessage> {
    return res.clone({
      body: res.body ? this.convertDateFromServer(res.body) : null,
    });
  }

  protected convertResponseArrayFromServer(res: HttpResponse<RestTicketMessage[]>): HttpResponse<ITicketMessage[]> {
    return res.clone({
      body: res.body ? res.body.map(item => this.convertDateFromServer(item)) : null,
    });
  }
}
