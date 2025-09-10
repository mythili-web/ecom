import { Component, OnInit } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRoute } from '@angular/router';
import { Observable } from 'rxjs';
import { finalize, map } from 'rxjs/operators';

import { OrderAdjustmentHistoryFormService, OrderAdjustmentHistoryFormGroup } from './order-adjustment-history-form.service';
import { IOrderAdjustmentHistory } from '../order-adjustment-history.model';
import { OrderAdjustmentHistoryService } from '../service/order-adjustment-history.service';
import { IUser } from 'app/entities/user/user.model';
import { UserService } from 'app/entities/user/user.service';
import { IOrderAdjustment } from 'app/entities/order-adjustment/order-adjustment.model';
import { OrderAdjustmentService } from 'app/entities/order-adjustment/service/order-adjustment.service';

@Component({
  selector: 'sys-order-adjustment-history-update',
  templateUrl: './order-adjustment-history-update.component.html',
})
export class OrderAdjustmentHistoryUpdateComponent implements OnInit {
  isSaving = false;
  orderAdjustmentHistory: IOrderAdjustmentHistory | null = null;

  usersSharedCollection: IUser[] = [];
  orderAdjustmentsSharedCollection: IOrderAdjustment[] = [];

  editForm: OrderAdjustmentHistoryFormGroup = this.orderAdjustmentHistoryFormService.createOrderAdjustmentHistoryFormGroup();

  constructor(
    protected orderAdjustmentHistoryService: OrderAdjustmentHistoryService,
    protected orderAdjustmentHistoryFormService: OrderAdjustmentHistoryFormService,
    protected userService: UserService,
    protected orderAdjustmentService: OrderAdjustmentService,
    protected activatedRoute: ActivatedRoute
  ) {}

  compareUser = (o1: IUser | null, o2: IUser | null): boolean => this.userService.compareUser(o1, o2);

  compareOrderAdjustment = (o1: IOrderAdjustment | null, o2: IOrderAdjustment | null): boolean =>
    this.orderAdjustmentService.compareOrderAdjustment(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ orderAdjustmentHistory }) => {
      this.orderAdjustmentHistory = orderAdjustmentHistory;
      if (orderAdjustmentHistory) {
        this.updateForm(orderAdjustmentHistory);
      }

      this.loadRelationshipsOptions();
    });
  }

  previousState(): void {
    window.history.back();
  }

  save(): void {
    this.isSaving = true;
    const orderAdjustmentHistory = this.orderAdjustmentHistoryFormService.getOrderAdjustmentHistory(this.editForm);
    if (orderAdjustmentHistory.id !== null) {
      this.subscribeToSaveResponse(this.orderAdjustmentHistoryService.update(orderAdjustmentHistory));
    } else {
      this.subscribeToSaveResponse(this.orderAdjustmentHistoryService.create(orderAdjustmentHistory));
    }
  }

  protected subscribeToSaveResponse(result: Observable<HttpResponse<IOrderAdjustmentHistory>>): void {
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

  protected updateForm(orderAdjustmentHistory: IOrderAdjustmentHistory): void {
    this.orderAdjustmentHistory = orderAdjustmentHistory;
    this.orderAdjustmentHistoryFormService.resetForm(this.editForm, orderAdjustmentHistory);

    this.usersSharedCollection = this.userService.addUserToCollectionIfMissing<IUser>(
      this.usersSharedCollection,
      orderAdjustmentHistory.appliedBy,
      orderAdjustmentHistory.reversedBy,
      orderAdjustmentHistory.createdBy,
      orderAdjustmentHistory.modifiedBy
    );
    this.orderAdjustmentsSharedCollection = this.orderAdjustmentService.addOrderAdjustmentToCollectionIfMissing<IOrderAdjustment>(
      this.orderAdjustmentsSharedCollection,
      orderAdjustmentHistory.orderAdjustment
    );
  }

  protected loadRelationshipsOptions(): void {
    this.userService
      .query()
      .pipe(map((res: HttpResponse<IUser[]>) => res.body ?? []))
      .pipe(
        map((users: IUser[]) =>
          this.userService.addUserToCollectionIfMissing<IUser>(
            users,
            this.orderAdjustmentHistory?.appliedBy,
            this.orderAdjustmentHistory?.reversedBy,
            this.orderAdjustmentHistory?.createdBy,
            this.orderAdjustmentHistory?.modifiedBy
          )
        )
      )
      .subscribe((users: IUser[]) => (this.usersSharedCollection = users));

    this.orderAdjustmentService
      .query()
      .pipe(map((res: HttpResponse<IOrderAdjustment[]>) => res.body ?? []))
      .pipe(
        map((orderAdjustments: IOrderAdjustment[]) =>
          this.orderAdjustmentService.addOrderAdjustmentToCollectionIfMissing<IOrderAdjustment>(
            orderAdjustments,
            this.orderAdjustmentHistory?.orderAdjustment
          )
        )
      )
      .subscribe((orderAdjustments: IOrderAdjustment[]) => (this.orderAdjustmentsSharedCollection = orderAdjustments));
  }
}
