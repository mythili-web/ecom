import { Injectable } from '@angular/core';
import { HttpClient, HttpResponse } from '@angular/common/http';
import { Observable } from 'rxjs';

import { isPresent } from 'app/core/util/operators';
import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { Search } from 'app/core/request/request.model';
import { INotificationTemplate, NewNotificationTemplate } from '../notification-template.model';

export type PartialUpdateNotificationTemplate = Partial<INotificationTemplate> & Pick<INotificationTemplate, 'id'>;

export type EntityResponseType = HttpResponse<INotificationTemplate>;
export type EntityArrayResponseType = HttpResponse<INotificationTemplate[]>;

@Injectable({ providedIn: 'root' })
export class NotificationTemplateService {
  protected resourceUrl = this.applicationConfigService.getEndpointFor('api/notification-templates');
  protected resourceSearchUrl = this.applicationConfigService.getEndpointFor('api/_search/notification-templates');

  constructor(protected http: HttpClient, protected applicationConfigService: ApplicationConfigService) {}

  create(notificationTemplate: NewNotificationTemplate): Observable<EntityResponseType> {
    return this.http.post<INotificationTemplate>(this.resourceUrl, notificationTemplate, { observe: 'response' });
  }

  update(notificationTemplate: INotificationTemplate): Observable<EntityResponseType> {
    return this.http.put<INotificationTemplate>(
      `${this.resourceUrl}/${this.getNotificationTemplateIdentifier(notificationTemplate)}`,
      notificationTemplate,
      { observe: 'response' }
    );
  }

  partialUpdate(notificationTemplate: PartialUpdateNotificationTemplate): Observable<EntityResponseType> {
    return this.http.patch<INotificationTemplate>(
      `${this.resourceUrl}/${this.getNotificationTemplateIdentifier(notificationTemplate)}`,
      notificationTemplate,
      { observe: 'response' }
    );
  }

  find(id: number): Observable<EntityResponseType> {
    return this.http.get<INotificationTemplate>(`${this.resourceUrl}/${id}`, { observe: 'response' });
  }

  query(req?: any): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http.get<INotificationTemplate[]>(this.resourceUrl, { params: options, observe: 'response' });
  }

  delete(id: number): Observable<HttpResponse<{}>> {
    return this.http.delete(`${this.resourceUrl}/${id}`, { observe: 'response' });
  }

  search(req: Search): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http.get<INotificationTemplate[]>(this.resourceSearchUrl, { params: options, observe: 'response' });
  }

  getNotificationTemplateIdentifier(notificationTemplate: Pick<INotificationTemplate, 'id'>): number {
    return notificationTemplate.id;
  }

  compareNotificationTemplate(o1: Pick<INotificationTemplate, 'id'> | null, o2: Pick<INotificationTemplate, 'id'> | null): boolean {
    return o1 && o2 ? this.getNotificationTemplateIdentifier(o1) === this.getNotificationTemplateIdentifier(o2) : o1 === o2;
  }

  addNotificationTemplateToCollectionIfMissing<Type extends Pick<INotificationTemplate, 'id'>>(
    notificationTemplateCollection: Type[],
    ...notificationTemplatesToCheck: (Type | null | undefined)[]
  ): Type[] {
    const notificationTemplates: Type[] = notificationTemplatesToCheck.filter(isPresent);
    if (notificationTemplates.length > 0) {
      const notificationTemplateCollectionIdentifiers = notificationTemplateCollection.map(
        notificationTemplateItem => this.getNotificationTemplateIdentifier(notificationTemplateItem)!
      );
      const notificationTemplatesToAdd = notificationTemplates.filter(notificationTemplateItem => {
        const notificationTemplateIdentifier = this.getNotificationTemplateIdentifier(notificationTemplateItem);
        if (notificationTemplateCollectionIdentifiers.includes(notificationTemplateIdentifier)) {
          return false;
        }
        notificationTemplateCollectionIdentifiers.push(notificationTemplateIdentifier);
        return true;
      });
      return [...notificationTemplatesToAdd, ...notificationTemplateCollection];
    }
    return notificationTemplateCollection;
  }
}
