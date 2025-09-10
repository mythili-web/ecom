import { Component, OnInit } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRoute } from '@angular/router';
import { Observable } from 'rxjs';
import { finalize, map } from 'rxjs/operators';

import { ReturnOrderFormService, ReturnOrderFormGroup } from './return-order-form.service';
import { IReturnOrder } from '../return-order.model';
import { ReturnOrderService } from '../service/return-order.service';
import { AlertError } from 'app/shared/alert/alert-error.model';
import { EventManager, EventWithContent } from 'app/core/util/event-manager.service';
import { DataUtils, FileLoadError } from 'app/core/util/data-util.service';
import { IUser } from 'app/entities/user/user.model';
import { UserService } from 'app/entities/user/user.service';
import { IOrder } from 'app/entities/order/order.model';
import { OrderService } from 'app/entities/order/service/order.service';
import { IUserProfile } from 'app/entities/user-profile/user-profile.model';
import { UserProfileService } from 'app/entities/user-profile/service/user-profile.service';
import { ReturnReason } from 'app/entities/enumerations/return-reason.model';
import { ReturnStatus } from 'app/entities/enumerations/return-status.model';
import { RefundMethod } from 'app/entities/enumerations/refund-method.model';

@Component({
  selector: 'sys-return-order-update',
  templateUrl: './return-order-update.component.html',
})
export class ReturnOrderUpdateComponent implements OnInit {
  isSaving = false;
  returnOrder: IReturnOrder | null = null;
  returnReasonValues = Object.keys(ReturnReason);
  returnStatusValues = Object.keys(ReturnStatus);
  refundMethodValues = Object.keys(RefundMethod);

  usersSharedCollection: IUser[] = [];
  ordersSharedCollection: IOrder[] = [];
  userProfilesSharedCollection: IUserProfile[] = [];

  editForm: ReturnOrderFormGroup = this.returnOrderFormService.createReturnOrderFormGroup();

  constructor(
    protected dataUtils: DataUtils,
    protected eventManager: EventManager,
    protected returnOrderService: ReturnOrderService,
    protected returnOrderFormService: ReturnOrderFormService,
    protected userService: UserService,
    protected orderService: OrderService,
    protected userProfileService: UserProfileService,
    protected activatedRoute: ActivatedRoute
  ) {}

  compareUser = (o1: IUser | null, o2: IUser | null): boolean => this.userService.compareUser(o1, o2);

  compareOrder = (o1: IOrder | null, o2: IOrder | null): boolean => this.orderService.compareOrder(o1, o2);

  compareUserProfile = (o1: IUserProfile | null, o2: IUserProfile | null): boolean => this.userProfileService.compareUserProfile(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ returnOrder }) => {
      this.returnOrder = returnOrder;
      if (returnOrder) {
        this.updateForm(returnOrder);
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
    const returnOrder = this.returnOrderFormService.getReturnOrder(this.editForm);
    if (returnOrder.id !== null) {
      this.subscribeToSaveResponse(this.returnOrderService.update(returnOrder));
    } else {
      this.subscribeToSaveResponse(this.returnOrderService.create(returnOrder));
    }
  }

  protected subscribeToSaveResponse(result: Observable<HttpResponse<IReturnOrder>>): void {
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

  protected updateForm(returnOrder: IReturnOrder): void {
    this.returnOrder = returnOrder;
    this.returnOrderFormService.resetForm(this.editForm, returnOrder);

    this.usersSharedCollection = this.userService.addUserToCollectionIfMissing<IUser>(
      this.usersSharedCollection,
      returnOrder.createdBy,
      returnOrder.modifiedBy
    );
    this.ordersSharedCollection = this.orderService.addOrderToCollectionIfMissing<IOrder>(this.ordersSharedCollection, returnOrder.order);
    this.userProfilesSharedCollection = this.userProfileService.addUserProfileToCollectionIfMissing<IUserProfile>(
      this.userProfilesSharedCollection,
      returnOrder.processedByUser
    );
  }

  protected loadRelationshipsOptions(): void {
    this.userService
      .query()
      .pipe(map((res: HttpResponse<IUser[]>) => res.body ?? []))
      .pipe(
        map((users: IUser[]) =>
          this.userService.addUserToCollectionIfMissing<IUser>(users, this.returnOrder?.createdBy, this.returnOrder?.modifiedBy)
        )
      )
      .subscribe((users: IUser[]) => (this.usersSharedCollection = users));

    this.orderService
      .query()
      .pipe(map((res: HttpResponse<IOrder[]>) => res.body ?? []))
      .pipe(map((orders: IOrder[]) => this.orderService.addOrderToCollectionIfMissing<IOrder>(orders, this.returnOrder?.order)))
      .subscribe((orders: IOrder[]) => (this.ordersSharedCollection = orders));

    this.userProfileService
      .query()
      .pipe(map((res: HttpResponse<IUserProfile[]>) => res.body ?? []))
      .pipe(
        map((userProfiles: IUserProfile[]) =>
          this.userProfileService.addUserProfileToCollectionIfMissing<IUserProfile>(userProfiles, this.returnOrder?.processedByUser)
        )
      )
      .subscribe((userProfiles: IUserProfile[]) => (this.userProfilesSharedCollection = userProfiles));
  }
}
