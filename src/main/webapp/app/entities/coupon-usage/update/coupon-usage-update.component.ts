import { Component, OnInit } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRoute } from '@angular/router';
import { Observable } from 'rxjs';
import { finalize, map } from 'rxjs/operators';

import { CouponUsageFormService, CouponUsageFormGroup } from './coupon-usage-form.service';
import { ICouponUsage } from '../coupon-usage.model';
import { CouponUsageService } from '../service/coupon-usage.service';
import { IUserProfile } from 'app/entities/user-profile/user-profile.model';
import { UserProfileService } from 'app/entities/user-profile/service/user-profile.service';
import { IOrder } from 'app/entities/order/order.model';
import { OrderService } from 'app/entities/order/service/order.service';
import { ICoupon } from 'app/entities/coupon/coupon.model';
import { CouponService } from 'app/entities/coupon/service/coupon.service';

@Component({
  selector: 'sys-coupon-usage-update',
  templateUrl: './coupon-usage-update.component.html',
})
export class CouponUsageUpdateComponent implements OnInit {
  isSaving = false;
  couponUsage: ICouponUsage | null = null;

  userProfilesSharedCollection: IUserProfile[] = [];
  ordersSharedCollection: IOrder[] = [];
  couponsSharedCollection: ICoupon[] = [];

  editForm: CouponUsageFormGroup = this.couponUsageFormService.createCouponUsageFormGroup();

  constructor(
    protected couponUsageService: CouponUsageService,
    protected couponUsageFormService: CouponUsageFormService,
    protected userProfileService: UserProfileService,
    protected orderService: OrderService,
    protected couponService: CouponService,
    protected activatedRoute: ActivatedRoute
  ) {}

  compareUserProfile = (o1: IUserProfile | null, o2: IUserProfile | null): boolean => this.userProfileService.compareUserProfile(o1, o2);

  compareOrder = (o1: IOrder | null, o2: IOrder | null): boolean => this.orderService.compareOrder(o1, o2);

  compareCoupon = (o1: ICoupon | null, o2: ICoupon | null): boolean => this.couponService.compareCoupon(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ couponUsage }) => {
      this.couponUsage = couponUsage;
      if (couponUsage) {
        this.updateForm(couponUsage);
      }

      this.loadRelationshipsOptions();
    });
  }

  previousState(): void {
    window.history.back();
  }

  save(): void {
    this.isSaving = true;
    const couponUsage = this.couponUsageFormService.getCouponUsage(this.editForm);
    if (couponUsage.id !== null) {
      this.subscribeToSaveResponse(this.couponUsageService.update(couponUsage));
    } else {
      this.subscribeToSaveResponse(this.couponUsageService.create(couponUsage));
    }
  }

  protected subscribeToSaveResponse(result: Observable<HttpResponse<ICouponUsage>>): void {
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

  protected updateForm(couponUsage: ICouponUsage): void {
    this.couponUsage = couponUsage;
    this.couponUsageFormService.resetForm(this.editForm, couponUsage);

    this.userProfilesSharedCollection = this.userProfileService.addUserProfileToCollectionIfMissing<IUserProfile>(
      this.userProfilesSharedCollection,
      couponUsage.user
    );
    this.ordersSharedCollection = this.orderService.addOrderToCollectionIfMissing<IOrder>(this.ordersSharedCollection, couponUsage.order);
    this.couponsSharedCollection = this.couponService.addCouponToCollectionIfMissing<ICoupon>(
      this.couponsSharedCollection,
      couponUsage.coupon
    );
  }

  protected loadRelationshipsOptions(): void {
    this.userProfileService
      .query()
      .pipe(map((res: HttpResponse<IUserProfile[]>) => res.body ?? []))
      .pipe(
        map((userProfiles: IUserProfile[]) =>
          this.userProfileService.addUserProfileToCollectionIfMissing<IUserProfile>(userProfiles, this.couponUsage?.user)
        )
      )
      .subscribe((userProfiles: IUserProfile[]) => (this.userProfilesSharedCollection = userProfiles));

    this.orderService
      .query()
      .pipe(map((res: HttpResponse<IOrder[]>) => res.body ?? []))
      .pipe(map((orders: IOrder[]) => this.orderService.addOrderToCollectionIfMissing<IOrder>(orders, this.couponUsage?.order)))
      .subscribe((orders: IOrder[]) => (this.ordersSharedCollection = orders));

    this.couponService
      .query()
      .pipe(map((res: HttpResponse<ICoupon[]>) => res.body ?? []))
      .pipe(map((coupons: ICoupon[]) => this.couponService.addCouponToCollectionIfMissing<ICoupon>(coupons, this.couponUsage?.coupon)))
      .subscribe((coupons: ICoupon[]) => (this.couponsSharedCollection = coupons));
  }
}
