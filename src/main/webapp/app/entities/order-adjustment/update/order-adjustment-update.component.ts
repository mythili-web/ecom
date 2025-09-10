import { Component, OnInit } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRoute } from '@angular/router';
import { Observable } from 'rxjs';
import { finalize, map } from 'rxjs/operators';

import { OrderAdjustmentFormService, OrderAdjustmentFormGroup } from './order-adjustment-form.service';
import { IOrderAdjustment } from '../order-adjustment.model';
import { OrderAdjustmentService } from '../service/order-adjustment.service';
import { IUser } from 'app/entities/user/user.model';
import { UserService } from 'app/entities/user/user.service';
import { IOrder } from 'app/entities/order/order.model';
import { OrderService } from 'app/entities/order/service/order.service';
import { AdjustmentType } from 'app/entities/enumerations/adjustment-type.model';
import { AdjustmentScope } from 'app/entities/enumerations/adjustment-scope.model';

@Component({
  selector: 'sys-order-adjustment-update',
  templateUrl: './order-adjustment-update.component.html',
})
export class OrderAdjustmentUpdateComponent implements OnInit {
  isSaving = false;
  orderAdjustment: IOrderAdjustment | null = null;
  adjustmentTypeValues = Object.keys(AdjustmentType);
  adjustmentScopeValues = Object.keys(AdjustmentScope);

  usersSharedCollection: IUser[] = [];
  ordersSharedCollection: IOrder[] = [];

  editForm: OrderAdjustmentFormGroup = this.orderAdjustmentFormService.createOrderAdjustmentFormGroup();

  constructor(
    protected orderAdjustmentService: OrderAdjustmentService,
    protected orderAdjustmentFormService: OrderAdjustmentFormService,
    protected userService: UserService,
    protected orderService: OrderService,
    protected activatedRoute: ActivatedRoute
  ) {}

  compareUser = (o1: IUser | null, o2: IUser | null): boolean => this.userService.compareUser(o1, o2);

  compareOrder = (o1: IOrder | null, o2: IOrder | null): boolean => this.orderService.compareOrder(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ orderAdjustment }) => {
      this.orderAdjustment = orderAdjustment;
      if (orderAdjustment) {
        this.updateForm(orderAdjustment);
      }

      this.loadRelationshipsOptions();
    });
  }

  previousState(): void {
    window.history.back();
  }

  save(): void {
    this.isSaving = true;
    const orderAdjustment = this.orderAdjustmentFormService.getOrderAdjustment(this.editForm);
    if (orderAdjustment.id !== null) {
      this.subscribeToSaveResponse(this.orderAdjustmentService.update(orderAdjustment));
    } else {
      this.subscribeToSaveResponse(this.orderAdjustmentService.create(orderAdjustment));
    }
  }

  protected subscribeToSaveResponse(result: Observable<HttpResponse<IOrderAdjustment>>): void {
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

  protected updateForm(orderAdjustment: IOrderAdjustment): void {
    this.orderAdjustment = orderAdjustment;
    this.orderAdjustmentFormService.resetForm(this.editForm, orderAdjustment);

    this.usersSharedCollection = this.userService.addUserToCollectionIfMissing<IUser>(
      this.usersSharedCollection,
      orderAdjustment.createdBy,
      orderAdjustment.approvedBy
    );
    this.ordersSharedCollection = this.orderService.addOrderToCollectionIfMissing<IOrder>(
      this.ordersSharedCollection,
      orderAdjustment.order
    );
  }

  protected loadRelationshipsOptions(): void {
    this.userService
      .query()
      .pipe(map((res: HttpResponse<IUser[]>) => res.body ?? []))
      .pipe(
        map((users: IUser[]) =>
          this.userService.addUserToCollectionIfMissing<IUser>(users, this.orderAdjustment?.createdBy, this.orderAdjustment?.approvedBy)
        )
      )
      .subscribe((users: IUser[]) => (this.usersSharedCollection = users));

    this.orderService
      .query()
      .pipe(map((res: HttpResponse<IOrder[]>) => res.body ?? []))
      .pipe(map((orders: IOrder[]) => this.orderService.addOrderToCollectionIfMissing<IOrder>(orders, this.orderAdjustment?.order)))
      .subscribe((orders: IOrder[]) => (this.ordersSharedCollection = orders));
  }
}
