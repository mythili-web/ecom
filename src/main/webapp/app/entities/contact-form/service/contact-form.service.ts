import { Injectable } from '@angular/core';
import { HttpClient, HttpResponse } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import dayjs from 'dayjs/esm';

import { isPresent } from 'app/core/util/operators';
import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { SearchWithPagination } from 'app/core/request/request.model';
import { IContactForm, NewContactForm } from '../contact-form.model';

export type PartialUpdateContactForm = Partial<IContactForm> & Pick<IContactForm, 'id'>;

type RestOf<T extends IContactForm | NewContactForm> = Omit<T, 'submittedAt' | 'respondedAt' | 'createdDate' | 'modifiedDate'> & {
  submittedAt?: string | null;
  respondedAt?: string | null;
  createdDate?: string | null;
  modifiedDate?: string | null;
};

export type RestContactForm = RestOf<IContactForm>;

export type NewRestContactForm = RestOf<NewContactForm>;

export type PartialUpdateRestContactForm = RestOf<PartialUpdateContactForm>;

export type EntityResponseType = HttpResponse<IContactForm>;
export type EntityArrayResponseType = HttpResponse<IContactForm[]>;

@Injectable({ providedIn: 'root' })
export class ContactFormService {
  protected resourceUrl = this.applicationConfigService.getEndpointFor('api/contact-forms');
  protected resourceSearchUrl = this.applicationConfigService.getEndpointFor('api/_search/contact-forms');

  constructor(protected http: HttpClient, protected applicationConfigService: ApplicationConfigService) {}

  create(contactForm: NewContactForm): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(contactForm);
    return this.http
      .post<RestContactForm>(this.resourceUrl, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  update(contactForm: IContactForm): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(contactForm);
    return this.http
      .put<RestContactForm>(`${this.resourceUrl}/${this.getContactFormIdentifier(contactForm)}`, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  partialUpdate(contactForm: PartialUpdateContactForm): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(contactForm);
    return this.http
      .patch<RestContactForm>(`${this.resourceUrl}/${this.getContactFormIdentifier(contactForm)}`, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  find(id: number): Observable<EntityResponseType> {
    return this.http
      .get<RestContactForm>(`${this.resourceUrl}/${id}`, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  query(req?: any): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestContactForm[]>(this.resourceUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  delete(id: number): Observable<HttpResponse<{}>> {
    return this.http.delete(`${this.resourceUrl}/${id}`, { observe: 'response' });
  }

  search(req: SearchWithPagination): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestContactForm[]>(this.resourceSearchUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  getContactFormIdentifier(contactForm: Pick<IContactForm, 'id'>): number {
    return contactForm.id;
  }

  compareContactForm(o1: Pick<IContactForm, 'id'> | null, o2: Pick<IContactForm, 'id'> | null): boolean {
    return o1 && o2 ? this.getContactFormIdentifier(o1) === this.getContactFormIdentifier(o2) : o1 === o2;
  }

  addContactFormToCollectionIfMissing<Type extends Pick<IContactForm, 'id'>>(
    contactFormCollection: Type[],
    ...contactFormsToCheck: (Type | null | undefined)[]
  ): Type[] {
    const contactForms: Type[] = contactFormsToCheck.filter(isPresent);
    if (contactForms.length > 0) {
      const contactFormCollectionIdentifiers = contactFormCollection.map(
        contactFormItem => this.getContactFormIdentifier(contactFormItem)!
      );
      const contactFormsToAdd = contactForms.filter(contactFormItem => {
        const contactFormIdentifier = this.getContactFormIdentifier(contactFormItem);
        if (contactFormCollectionIdentifiers.includes(contactFormIdentifier)) {
          return false;
        }
        contactFormCollectionIdentifiers.push(contactFormIdentifier);
        return true;
      });
      return [...contactFormsToAdd, ...contactFormCollection];
    }
    return contactFormCollection;
  }

  protected convertDateFromClient<T extends IContactForm | NewContactForm | PartialUpdateContactForm>(contactForm: T): RestOf<T> {
    return {
      ...contactForm,
      submittedAt: contactForm.submittedAt?.toJSON() ?? null,
      respondedAt: contactForm.respondedAt?.toJSON() ?? null,
      createdDate: contactForm.createdDate?.toJSON() ?? null,
      modifiedDate: contactForm.modifiedDate?.toJSON() ?? null,
    };
  }

  protected convertDateFromServer(restContactForm: RestContactForm): IContactForm {
    return {
      ...restContactForm,
      submittedAt: restContactForm.submittedAt ? dayjs(restContactForm.submittedAt) : undefined,
      respondedAt: restContactForm.respondedAt ? dayjs(restContactForm.respondedAt) : undefined,
      createdDate: restContactForm.createdDate ? dayjs(restContactForm.createdDate) : undefined,
      modifiedDate: restContactForm.modifiedDate ? dayjs(restContactForm.modifiedDate) : undefined,
    };
  }

  protected convertResponseFromServer(res: HttpResponse<RestContactForm>): HttpResponse<IContactForm> {
    return res.clone({
      body: res.body ? this.convertDateFromServer(res.body) : null,
    });
  }

  protected convertResponseArrayFromServer(res: HttpResponse<RestContactForm[]>): HttpResponse<IContactForm[]> {
    return res.clone({
      body: res.body ? res.body.map(item => this.convertDateFromServer(item)) : null,
    });
  }
}
