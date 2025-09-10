import { Component, OnInit } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRoute } from '@angular/router';
import { Observable } from 'rxjs';
import { finalize, map } from 'rxjs/operators';

import { WishlistFormService, WishlistFormGroup } from './wishlist-form.service';
import { IWishlist } from '../wishlist.model';
import { WishlistService } from '../service/wishlist.service';
import { IUserProfile } from 'app/entities/user-profile/user-profile.model';
import { UserProfileService } from 'app/entities/user-profile/service/user-profile.service';

@Component({
  selector: 'sys-wishlist-update',
  templateUrl: './wishlist-update.component.html',
})
export class WishlistUpdateComponent implements OnInit {
  isSaving = false;
  wishlist: IWishlist | null = null;

  userProfilesSharedCollection: IUserProfile[] = [];

  editForm: WishlistFormGroup = this.wishlistFormService.createWishlistFormGroup();

  constructor(
    protected wishlistService: WishlistService,
    protected wishlistFormService: WishlistFormService,
    protected userProfileService: UserProfileService,
    protected activatedRoute: ActivatedRoute
  ) {}

  compareUserProfile = (o1: IUserProfile | null, o2: IUserProfile | null): boolean => this.userProfileService.compareUserProfile(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ wishlist }) => {
      this.wishlist = wishlist;
      if (wishlist) {
        this.updateForm(wishlist);
      }

      this.loadRelationshipsOptions();
    });
  }

  previousState(): void {
    window.history.back();
  }

  save(): void {
    this.isSaving = true;
    const wishlist = this.wishlistFormService.getWishlist(this.editForm);
    if (wishlist.id !== null) {
      this.subscribeToSaveResponse(this.wishlistService.update(wishlist));
    } else {
      this.subscribeToSaveResponse(this.wishlistService.create(wishlist));
    }
  }

  protected subscribeToSaveResponse(result: Observable<HttpResponse<IWishlist>>): void {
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

  protected updateForm(wishlist: IWishlist): void {
    this.wishlist = wishlist;
    this.wishlistFormService.resetForm(this.editForm, wishlist);

    this.userProfilesSharedCollection = this.userProfileService.addUserProfileToCollectionIfMissing<IUserProfile>(
      this.userProfilesSharedCollection,
      wishlist.user
    );
  }

  protected loadRelationshipsOptions(): void {
    this.userProfileService
      .query()
      .pipe(map((res: HttpResponse<IUserProfile[]>) => res.body ?? []))
      .pipe(
        map((userProfiles: IUserProfile[]) =>
          this.userProfileService.addUserProfileToCollectionIfMissing<IUserProfile>(userProfiles, this.wishlist?.user)
        )
      )
      .subscribe((userProfiles: IUserProfile[]) => (this.userProfilesSharedCollection = userProfiles));
  }
}
