import { Component, OnInit } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRoute } from '@angular/router';
import { Observable } from 'rxjs';
import { finalize, map } from 'rxjs/operators';

import { GiftCardTransactionFormService, GiftCardTransactionFormGroup } from './gift-card-transaction-form.service';
import { IGiftCardTransaction } from '../gift-card-transaction.model';
import { GiftCardTransactionService } from '../service/gift-card-transaction.service';
import { IOrder } from 'app/entities/order/order.model';
import { OrderService } from 'app/entities/order/service/order.service';
import { IUserProfile } from 'app/entities/user-profile/user-profile.model';
import { UserProfileService } from 'app/entities/user-profile/service/user-profile.service';
import { IUser } from 'app/entities/user/user.model';
import { UserService } from 'app/entities/user/user.service';
import { IGiftCard } from 'app/entities/gift-card/gift-card.model';
import { GiftCardService } from 'app/entities/gift-card/service/gift-card.service';
import { GiftCardTransactionType } from 'app/entities/enumerations/gift-card-transaction-type.model';

@Component({
  selector: 'sys-gift-card-transaction-update',
  templateUrl: './gift-card-transaction-update.component.html',
})
export class GiftCardTransactionUpdateComponent implements OnInit {
  isSaving = false;
  giftCardTransaction: IGiftCardTransaction | null = null;
  giftCardTransactionTypeValues = Object.keys(GiftCardTransactionType);

  ordersSharedCollection: IOrder[] = [];
  userProfilesSharedCollection: IUserProfile[] = [];
  usersSharedCollection: IUser[] = [];
  giftCardsSharedCollection: IGiftCard[] = [];

  editForm: GiftCardTransactionFormGroup = this.giftCardTransactionFormService.createGiftCardTransactionFormGroup();

  constructor(
    protected giftCardTransactionService: GiftCardTransactionService,
    protected giftCardTransactionFormService: GiftCardTransactionFormService,
    protected orderService: OrderService,
    protected userProfileService: UserProfileService,
    protected userService: UserService,
    protected giftCardService: GiftCardService,
    protected activatedRoute: ActivatedRoute
  ) {}

  compareOrder = (o1: IOrder | null, o2: IOrder | null): boolean => this.orderService.compareOrder(o1, o2);

  compareUserProfile = (o1: IUserProfile | null, o2: IUserProfile | null): boolean => this.userProfileService.compareUserProfile(o1, o2);

  compareUser = (o1: IUser | null, o2: IUser | null): boolean => this.userService.compareUser(o1, o2);

  compareGiftCard = (o1: IGiftCard | null, o2: IGiftCard | null): boolean => this.giftCardService.compareGiftCard(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ giftCardTransaction }) => {
      this.giftCardTransaction = giftCardTransaction;
      if (giftCardTransaction) {
        this.updateForm(giftCardTransaction);
      }

      this.loadRelationshipsOptions();
    });
  }

  previousState(): void {
    window.history.back();
  }

  save(): void {
    this.isSaving = true;
    const giftCardTransaction = this.giftCardTransactionFormService.getGiftCardTransaction(this.editForm);
    if (giftCardTransaction.id !== null) {
      this.subscribeToSaveResponse(this.giftCardTransactionService.update(giftCardTransaction));
    } else {
      this.subscribeToSaveResponse(this.giftCardTransactionService.create(giftCardTransaction));
    }
  }

  protected subscribeToSaveResponse(result: Observable<HttpResponse<IGiftCardTransaction>>): void {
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

  protected updateForm(giftCardTransaction: IGiftCardTransaction): void {
    this.giftCardTransaction = giftCardTransaction;
    this.giftCardTransactionFormService.resetForm(this.editForm, giftCardTransaction);

    this.ordersSharedCollection = this.orderService.addOrderToCollectionIfMissing<IOrder>(
      this.ordersSharedCollection,
      giftCardTransaction.order
    );
    this.userProfilesSharedCollection = this.userProfileService.addUserProfileToCollectionIfMissing<IUserProfile>(
      this.userProfilesSharedCollection,
      giftCardTransaction.user
    );
    this.usersSharedCollection = this.userService.addUserToCollectionIfMissing<IUser>(
      this.usersSharedCollection,
      giftCardTransaction.reversedBy
    );
    this.giftCardsSharedCollection = this.giftCardService.addGiftCardToCollectionIfMissing<IGiftCard>(
      this.giftCardsSharedCollection,
      giftCardTransaction.giftCard
    );
  }

  protected loadRelationshipsOptions(): void {
    this.orderService
      .query()
      .pipe(map((res: HttpResponse<IOrder[]>) => res.body ?? []))
      .pipe(map((orders: IOrder[]) => this.orderService.addOrderToCollectionIfMissing<IOrder>(orders, this.giftCardTransaction?.order)))
      .subscribe((orders: IOrder[]) => (this.ordersSharedCollection = orders));

    this.userProfileService
      .query()
      .pipe(map((res: HttpResponse<IUserProfile[]>) => res.body ?? []))
      .pipe(
        map((userProfiles: IUserProfile[]) =>
          this.userProfileService.addUserProfileToCollectionIfMissing<IUserProfile>(userProfiles, this.giftCardTransaction?.user)
        )
      )
      .subscribe((userProfiles: IUserProfile[]) => (this.userProfilesSharedCollection = userProfiles));

    this.userService
      .query()
      .pipe(map((res: HttpResponse<IUser[]>) => res.body ?? []))
      .pipe(map((users: IUser[]) => this.userService.addUserToCollectionIfMissing<IUser>(users, this.giftCardTransaction?.reversedBy)))
      .subscribe((users: IUser[]) => (this.usersSharedCollection = users));

    this.giftCardService
      .query()
      .pipe(map((res: HttpResponse<IGiftCard[]>) => res.body ?? []))
      .pipe(
        map((giftCards: IGiftCard[]) =>
          this.giftCardService.addGiftCardToCollectionIfMissing<IGiftCard>(giftCards, this.giftCardTransaction?.giftCard)
        )
      )
      .subscribe((giftCards: IGiftCard[]) => (this.giftCardsSharedCollection = giftCards));
  }
}
