import { Component, OnInit } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRoute } from '@angular/router';
import { Observable } from 'rxjs';
import { finalize, map } from 'rxjs/operators';

import { KnowledgeBaseFormService, KnowledgeBaseFormGroup } from './knowledge-base-form.service';
import { IKnowledgeBase } from '../knowledge-base.model';
import { KnowledgeBaseService } from '../service/knowledge-base.service';
import { IUser } from 'app/entities/user/user.model';
import { UserService } from 'app/entities/user/user.service';
import { IUserProfile } from 'app/entities/user-profile/user-profile.model';
import { UserProfileService } from 'app/entities/user-profile/service/user-profile.service';
import { KBCategory } from 'app/entities/enumerations/kb-category.model';
import { KBDifficulty } from 'app/entities/enumerations/kb-difficulty.model';
import { ReviewStatus } from 'app/entities/enumerations/review-status.model';

@Component({
  selector: 'sys-knowledge-base-update',
  templateUrl: './knowledge-base-update.component.html',
})
export class KnowledgeBaseUpdateComponent implements OnInit {
  isSaving = false;
  knowledgeBase: IKnowledgeBase | null = null;
  kBCategoryValues = Object.keys(KBCategory);
  kBDifficultyValues = Object.keys(KBDifficulty);
  reviewStatusValues = Object.keys(ReviewStatus);

  usersSharedCollection: IUser[] = [];
  userProfilesSharedCollection: IUserProfile[] = [];

  editForm: KnowledgeBaseFormGroup = this.knowledgeBaseFormService.createKnowledgeBaseFormGroup();

  constructor(
    protected knowledgeBaseService: KnowledgeBaseService,
    protected knowledgeBaseFormService: KnowledgeBaseFormService,
    protected userService: UserService,
    protected userProfileService: UserProfileService,
    protected activatedRoute: ActivatedRoute
  ) {}

  compareUser = (o1: IUser | null, o2: IUser | null): boolean => this.userService.compareUser(o1, o2);

  compareUserProfile = (o1: IUserProfile | null, o2: IUserProfile | null): boolean => this.userProfileService.compareUserProfile(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ knowledgeBase }) => {
      this.knowledgeBase = knowledgeBase;
      if (knowledgeBase) {
        this.updateForm(knowledgeBase);
      }

      this.loadRelationshipsOptions();
    });
  }

  previousState(): void {
    window.history.back();
  }

  save(): void {
    this.isSaving = true;
    const knowledgeBase = this.knowledgeBaseFormService.getKnowledgeBase(this.editForm);
    if (knowledgeBase.id !== null) {
      this.subscribeToSaveResponse(this.knowledgeBaseService.update(knowledgeBase));
    } else {
      this.subscribeToSaveResponse(this.knowledgeBaseService.create(knowledgeBase));
    }
  }

  protected subscribeToSaveResponse(result: Observable<HttpResponse<IKnowledgeBase>>): void {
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

  protected updateForm(knowledgeBase: IKnowledgeBase): void {
    this.knowledgeBase = knowledgeBase;
    this.knowledgeBaseFormService.resetForm(this.editForm, knowledgeBase);

    this.usersSharedCollection = this.userService.addUserToCollectionIfMissing<IUser>(this.usersSharedCollection, knowledgeBase.createdBy);
    this.userProfilesSharedCollection = this.userProfileService.addUserProfileToCollectionIfMissing<IUserProfile>(
      this.userProfilesSharedCollection,
      knowledgeBase.author,
      knowledgeBase.reviewer
    );
  }

  protected loadRelationshipsOptions(): void {
    this.userService
      .query()
      .pipe(map((res: HttpResponse<IUser[]>) => res.body ?? []))
      .pipe(map((users: IUser[]) => this.userService.addUserToCollectionIfMissing<IUser>(users, this.knowledgeBase?.createdBy)))
      .subscribe((users: IUser[]) => (this.usersSharedCollection = users));

    this.userProfileService
      .query()
      .pipe(map((res: HttpResponse<IUserProfile[]>) => res.body ?? []))
      .pipe(
        map((userProfiles: IUserProfile[]) =>
          this.userProfileService.addUserProfileToCollectionIfMissing<IUserProfile>(
            userProfiles,
            this.knowledgeBase?.author,
            this.knowledgeBase?.reviewer
          )
        )
      )
      .subscribe((userProfiles: IUserProfile[]) => (this.userProfilesSharedCollection = userProfiles));
  }
}
