import { Component, OnInit } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRoute } from '@angular/router';
import { Observable } from 'rxjs';
import { finalize, map } from 'rxjs/operators';

import { SearchQueryFormService, SearchQueryFormGroup } from './search-query-form.service';
import { ISearchQuery } from '../search-query.model';
import { SearchQueryService } from '../service/search-query.service';
import { IUserProfile } from 'app/entities/user-profile/user-profile.model';
import { UserProfileService } from 'app/entities/user-profile/service/user-profile.service';

@Component({
  selector: 'sys-search-query-update',
  templateUrl: './search-query-update.component.html',
})
export class SearchQueryUpdateComponent implements OnInit {
  isSaving = false;
  searchQuery: ISearchQuery | null = null;

  userProfilesSharedCollection: IUserProfile[] = [];

  editForm: SearchQueryFormGroup = this.searchQueryFormService.createSearchQueryFormGroup();

  constructor(
    protected searchQueryService: SearchQueryService,
    protected searchQueryFormService: SearchQueryFormService,
    protected userProfileService: UserProfileService,
    protected activatedRoute: ActivatedRoute
  ) {}

  compareUserProfile = (o1: IUserProfile | null, o2: IUserProfile | null): boolean => this.userProfileService.compareUserProfile(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ searchQuery }) => {
      this.searchQuery = searchQuery;
      if (searchQuery) {
        this.updateForm(searchQuery);
      }

      this.loadRelationshipsOptions();
    });
  }

  previousState(): void {
    window.history.back();
  }

  save(): void {
    this.isSaving = true;
    const searchQuery = this.searchQueryFormService.getSearchQuery(this.editForm);
    if (searchQuery.id !== null) {
      this.subscribeToSaveResponse(this.searchQueryService.update(searchQuery));
    } else {
      this.subscribeToSaveResponse(this.searchQueryService.create(searchQuery));
    }
  }

  protected subscribeToSaveResponse(result: Observable<HttpResponse<ISearchQuery>>): void {
    result.pipe(finalize(() => this.onSaveFinalize())).subscribe({
      next: () => this.onSaveSuccess(),
      error: () => this.onSaveError(),
    });
  }

  protected onSaveSuccess(): void {
    this.previousState();
  }

  protected onSaveError(): void {
    // Api for inheritance.
  }

  protected onSaveFinalize(): void {
    this.isSaving = false;
  }

  protected updateForm(searchQuery: ISearchQuery): void {
    this.searchQuery = searchQuery;
    this.searchQueryFormService.resetForm(this.editForm, searchQuery);

    this.userProfilesSharedCollection = this.userProfileService.addUserProfileToCollectionIfMissing<IUserProfile>(
      this.userProfilesSharedCollection,
      searchQuery.user
    );
  }

  protected loadRelationshipsOptions(): void {
    this.userProfileService
      .query()
      .pipe(map((res: HttpResponse<IUserProfile[]>) => res.body ?? []))
      .pipe(
        map((userProfiles: IUserProfile[]) =>
          this.userProfileService.addUserProfileToCollectionIfMissing<IUserProfile>(userProfiles, this.searchQuery?.user)
        )
      )
      .subscribe((userProfiles: IUserProfile[]) => (this.userProfilesSharedCollection = userProfiles));
  }
}
