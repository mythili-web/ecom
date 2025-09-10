import { Component, OnInit } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRoute } from '@angular/router';
import { Observable } from 'rxjs';
import { finalize, map } from 'rxjs/operators';

import { GiftCardFormService, GiftCardFormGroup } from './gift-card-form.service';
import { IGiftCard } from '../gift-card.model';
import { GiftCardService } from '../service/gift-card.service';
import { IUserProfile } from 'app/entities/user-profile/user-profile.model';
import { UserProfileService } from 'app/entities/user-profile/service/user-profile.service';
import { GiftCardDeliveryMethod } from 'app/entities/enumerations/gift-card-delivery-method.model';

@Component({
  selector: 'sys-gift-card-update',
  templateUrl: './gift-card-update.component.html',
})
export class GiftCardUpdateComponent implements OnInit {
  isSaving = false;
  giftCard: IGiftCard | null = null;
  giftCardDeliveryMethodValues = Object.keys(GiftCardDeliveryMethod);

  userProfilesSharedCollection: IUserProfile[] = [];

  editForm: GiftCardFormGroup = this.giftCardFormService.createGiftCardFormGroup();

  constructor(
    protected giftCardService: GiftCardService,
    protected giftCardFormService: GiftCardFormService,
    protected userProfileService: UserProfileService,
    protected activatedRoute: ActivatedRoute
  ) {}

  compareUserProfile = (o1: IUserProfile | null, o2: IUserProfile | null): boolean => this.userProfileService.compareUserProfile(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ giftCard }) => {
      this.giftCard = giftCard;
      if (giftCard) {
        this.updateForm(giftCard);
      }

      this.loadRelationshipsOptions();
    });
  }

  previousState(): void {
    window.history.back();
  }

  save(): void {
    this.isSaving = true;
    const giftCard = this.giftCardFormService.getGiftCard(this.editForm);
    if (giftCard.id !== null) {
      this.subscribeToSaveResponse(this.giftCardService.update(giftCard));
    } else {
      this.subscribeToSaveResponse(this.giftCardService.create(giftCard));
    }
  }

  protected subscribeToSaveResponse(result: Observable<HttpResponse<IGiftCard>>): void {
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

  protected updateForm(giftCard: IGiftCard): void {
    this.giftCard = giftCard;
    this.giftCardFormService.resetForm(this.editForm, giftCard);

    this.userProfilesSharedCollection = this.userProfileService.addUserProfileToCollectionIfMissing<IUserProfile>(
      this.userProfilesSharedCollection,
      giftCard.purchaser
    );
  }

  protected loadRelationshipsOptions(): void {
    this.userProfileService
      .query()
      .pipe(map((res: HttpResponse<IUserProfile[]>) => res.body ?? []))
      .pipe(
        map((userProfiles: IUserProfile[]) =>
          this.userProfileService.addUserProfileToCollectionIfMissing<IUserProfile>(userProfiles, this.giftCard?.purchaser)
        )
      )
      .subscribe((userProfiles: IUserProfile[]) => (this.userProfilesSharedCollection = userProfiles));
  }
}
