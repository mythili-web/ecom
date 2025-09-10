import { Injectable } from '@angular/core';
import { FormGroup, FormControl, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';
import { DATE_TIME_FORMAT } from 'app/config/input.constants';
import { ISearchQuery, NewSearchQuery } from '../search-query.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts ISearchQuery for edit and NewSearchQueryFormGroupInput for create.
 */
type SearchQueryFormGroupInput = ISearchQuery | PartialWithRequiredKeyOf<NewSearchQuery>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends ISearchQuery | NewSearchQuery> = Omit<T, 'searchDate'> & {
  searchDate?: string | null;
};

type SearchQueryFormRawValue = FormValueOf<ISearchQuery>;

type NewSearchQueryFormRawValue = FormValueOf<NewSearchQuery>;

type SearchQueryFormDefaults = Pick<NewSearchQuery, 'id' | 'searchDate'>;

type SearchQueryFormGroupContent = {
  id: FormControl<SearchQueryFormRawValue['id'] | NewSearchQuery['id']>;
  query: FormControl<SearchQueryFormRawValue['query']>;
  results: FormControl<SearchQueryFormRawValue['results']>;
  clickthrough: FormControl<SearchQueryFormRawValue['clickthrough']>;
  searchDate: FormControl<SearchQueryFormRawValue['searchDate']>;
  sessionId: FormControl<SearchQueryFormRawValue['sessionId']>;
  filters: FormControl<SearchQueryFormRawValue['filters']>;
  sortBy: FormControl<SearchQueryFormRawValue['sortBy']>;
  pageNumber: FormControl<SearchQueryFormRawValue['pageNumber']>;
  ipAddress: FormControl<SearchQueryFormRawValue['ipAddress']>;
  userAgent: FormControl<SearchQueryFormRawValue['userAgent']>;
  user: FormControl<SearchQueryFormRawValue['user']>;
};

export type SearchQueryFormGroup = FormGroup<SearchQueryFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class SearchQueryFormService {
  createSearchQueryFormGroup(searchQuery: SearchQueryFormGroupInput = { id: null }): SearchQueryFormGroup {
    const searchQueryRawValue = this.convertSearchQueryToSearchQueryRawValue({
      ...this.getFormDefaults(),
      ...searchQuery,
    });
    return new FormGroup<SearchQueryFormGroupContent>({
      id: new FormControl(
        { value: searchQueryRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        }
      ),
      query: new FormControl(searchQueryRawValue.query, {
        validators: [Validators.required, Validators.maxLength(500)],
      }),
      results: new FormControl(searchQueryRawValue.results, {
        validators: [Validators.min(0)],
      }),
      clickthrough: new FormControl(searchQueryRawValue.clickthrough, {
        validators: [Validators.min(0)],
      }),
      searchDate: new FormControl(searchQueryRawValue.searchDate, {
        validators: [Validators.required],
      }),
      sessionId: new FormControl(searchQueryRawValue.sessionId, {
        validators: [Validators.maxLength(100)],
      }),
      filters: new FormControl(searchQueryRawValue.filters),
      sortBy: new FormControl(searchQueryRawValue.sortBy, {
        validators: [Validators.maxLength(50)],
      }),
      pageNumber: new FormControl(searchQueryRawValue.pageNumber, {
        validators: [Validators.min(1)],
      }),
      ipAddress: new FormControl(searchQueryRawValue.ipAddress, {
        validators: [Validators.maxLength(45)],
      }),
      userAgent: new FormControl(searchQueryRawValue.userAgent, {
        validators: [Validators.maxLength(500)],
      }),
      user: new FormControl(searchQueryRawValue.user),
    });
  }

  getSearchQuery(form: SearchQueryFormGroup): ISearchQuery | NewSearchQuery {
    return this.convertSearchQueryRawValueToSearchQuery(form.getRawValue() as SearchQueryFormRawValue | NewSearchQueryFormRawValue);
  }

  resetForm(form: SearchQueryFormGroup, searchQuery: SearchQueryFormGroupInput): void {
    const searchQueryRawValue = this.convertSearchQueryToSearchQueryRawValue({ ...this.getFormDefaults(), ...searchQuery });
    form.reset(
      {
        ...searchQueryRawValue,
        id: { value: searchQueryRawValue.id, disabled: true },
      } as any /* cast to workaround https://github.com/angular/angular/issues/46458 */
    );
  }

  private getFormDefaults(): SearchQueryFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      searchDate: currentTime,
    };
  }

  private convertSearchQueryRawValueToSearchQuery(
    rawSearchQuery: SearchQueryFormRawValue | NewSearchQueryFormRawValue
  ): ISearchQuery | NewSearchQuery {
    return {
      ...rawSearchQuery,
      searchDate: dayjs(rawSearchQuery.searchDate, DATE_TIME_FORMAT),
    };
  }

  private convertSearchQueryToSearchQueryRawValue(
    searchQuery: ISearchQuery | (Partial<NewSearchQuery> & SearchQueryFormDefaults)
  ): SearchQueryFormRawValue | PartialWithRequiredKeyOf<NewSearchQueryFormRawValue> {
    return {
      ...searchQuery,
      searchDate: searchQuery.searchDate ? searchQuery.searchDate.format(DATE_TIME_FORMAT) : undefined,
    };
  }
}
