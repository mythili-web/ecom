import { Component, OnInit } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRoute } from '@angular/router';
import { Observable } from 'rxjs';
import { finalize, map } from 'rxjs/operators';

import { ReviewResponseFormService, ReviewResponseFormGroup } from './review-response-form.service';
import { IReviewResponse } from '../review-response.model';
import { ReviewResponseService } from '../service/review-response.service';
import { AlertError } from 'app/shared/alert/alert-error.model';
import { EventManager, EventWithContent } from 'app/core/util/event-manager.service';
import { DataUtils, FileLoadError } from 'app/core/util/data-util.service';
import { IUserProfile } from 'app/entities/user-profile/user-profile.model';
import { UserProfileService } from 'app/entities/user-profile/service/user-profile.service';
import { IReview } from 'app/entities/review/review.model';
import { ReviewService } from 'app/entities/review/service/review.service';
import { ResponderType } from 'app/entities/enumerations/responder-type.model';

@Component({
  selector: 'sys-review-response-update',
  templateUrl: './review-response-update.component.html',
})
export class ReviewResponseUpdateComponent implements OnInit {
  isSaving = false;
  reviewResponse: IReviewResponse | null = null;
  responderTypeValues = Object.keys(ResponderType);

  userProfilesSharedCollection: IUserProfile[] = [];
  reviewsSharedCollection: IReview[] = [];

  editForm: ReviewResponseFormGroup = this.reviewResponseFormService.createReviewResponseFormGroup();

  constructor(
    protected dataUtils: DataUtils,
    protected eventManager: EventManager,
    protected reviewResponseService: ReviewResponseService,
    protected reviewResponseFormService: ReviewResponseFormService,
    protected userProfileService: UserProfileService,
    protected reviewService: ReviewService,
    protected activatedRoute: ActivatedRoute
  ) {}

  compareUserProfile = (o1: IUserProfile | null, o2: IUserProfile | null): boolean => this.userProfileService.compareUserProfile(o1, o2);

  compareReview = (o1: IReview | null, o2: IReview | null): boolean => this.reviewService.compareReview(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ reviewResponse }) => {
      this.reviewResponse = reviewResponse;
      if (reviewResponse) {
        this.updateForm(reviewResponse);
      }

      this.loadRelationshipsOptions();
    });
  }

  byteSize(base64String: string): string {
    return this.dataUtils.byteSize(base64String);
  }

  openFile(base64String: string, contentType: string | null | undefined): void {
    this.dataUtils.openFile(base64String, contentType);
  }

  setFileData(event: Event, field: string, isImage: boolean): void {
    this.dataUtils.loadFileToForm(event, this.editForm, field, isImage).subscribe({
      error: (err: FileLoadError) =>
        this.eventManager.broadcast(new EventWithContent<AlertError>('ecomApp.error', { ...err, key: 'error.file.' + err.key })),
    });
  }

  previousState(): void {
    window.history.back();
  }

  save(): void {
    this.isSaving = true;
    const reviewResponse = this.reviewResponseFormService.getReviewResponse(this.editForm);
    if (reviewResponse.id !== null) {
      this.subscribeToSaveResponse(this.reviewResponseService.update(reviewResponse));
    } else {
      this.subscribeToSaveResponse(this.reviewResponseService.create(reviewResponse));
    }
  }

  protected subscribeToSaveResponse(result: Observable<HttpResponse<IReviewResponse>>): void {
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

  protected updateForm(reviewResponse: IReviewResponse): void {
    this.reviewResponse = reviewResponse;
    this.reviewResponseFormService.resetForm(this.editForm, reviewResponse);

    this.userProfilesSharedCollection = this.userProfileService.addUserProfileToCollectionIfMissing<IUserProfile>(
      this.userProfilesSharedCollection,
      reviewResponse.user
    );
    this.reviewsSharedCollection = this.reviewService.addReviewToCollectionIfMissing<IReview>(
      this.reviewsSharedCollection,
      reviewResponse.review
    );
  }

  protected loadRelationshipsOptions(): void {
    this.userProfileService
      .query()
      .pipe(map((res: HttpResponse<IUserProfile[]>) => res.body ?? []))
      .pipe(
        map((userProfiles: IUserProfile[]) =>
          this.userProfileService.addUserProfileToCollectionIfMissing<IUserProfile>(userProfiles, this.reviewResponse?.user)
        )
      )
      .subscribe((userProfiles: IUserProfile[]) => (this.userProfilesSharedCollection = userProfiles));

    this.reviewService
      .query()
      .pipe(map((res: HttpResponse<IReview[]>) => res.body ?? []))
      .pipe(map((reviews: IReview[]) => this.reviewService.addReviewToCollectionIfMissing<IReview>(reviews, this.reviewResponse?.review)))
      .subscribe((reviews: IReview[]) => (this.reviewsSharedCollection = reviews));
  }
}
