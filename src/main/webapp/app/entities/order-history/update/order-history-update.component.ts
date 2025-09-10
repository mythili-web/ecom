import { Component, OnInit } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRoute } from '@angular/router';
import { Observable } from 'rxjs';
import { finalize, map } from 'rxjs/operators';

import { OrderHistoryFormService, OrderHistoryFormGroup } from './order-history-form.service';
import { IOrderHistory } from '../order-history.model';
import { OrderHistoryService } from '../service/order-history.service';
import { AlertError } from 'app/shared/alert/alert-error.model';
import { EventManager, EventWithContent } from 'app/core/util/event-manager.service';
import { DataUtils, FileLoadError } from 'app/core/util/data-util.service';
import { IUser } from 'app/entities/user/user.model';
import { UserService } from 'app/entities/user/user.service';
import { IOrder } from 'app/entities/order/order.model';
import { OrderService } from 'app/entities/order/service/order.service';
import { OrderEventType } from 'app/entities/enumerations/order-event-type.model';
import { OrderStatus } from 'app/entities/enumerations/order-status.model';
import { EventSource } from 'app/entities/enumerations/event-source.model';

@Component({
  selector: 'sys-order-history-update',
  templateUrl: './order-history-update.component.html',
})
export class OrderHistoryUpdateComponent implements OnInit {
  isSaving = false;
  orderHistory: IOrderHistory | null = null;
  orderEventTypeValues = Object.keys(OrderEventType);
  orderStatusValues = Object.keys(OrderStatus);
  eventSourceValues = Object.keys(EventSource);

  usersSharedCollection: IUser[] = [];
  ordersSharedCollection: IOrder[] = [];

  editForm: OrderHistoryFormGroup = this.orderHistoryFormService.createOrderHistoryFormGroup();

  constructor(
    protected dataUtils: DataUtils,
    protected eventManager: EventManager,
    protected orderHistoryService: OrderHistoryService,
    protected orderHistoryFormService: OrderHistoryFormService,
    protected userService: UserService,
    protected orderService: OrderService,
    protected activatedRoute: ActivatedRoute
  ) {}

  compareUser = (o1: IUser | null, o2: IUser | null): boolean => this.userService.compareUser(o1, o2);

  compareOrder = (o1: IOrder | null, o2: IOrder | null): boolean => this.orderService.compareOrder(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ orderHistory }) => {
      this.orderHistory = orderHistory;
      if (orderHistory) {
        this.updateForm(orderHistory);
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
    const orderHistory = this.orderHistoryFormService.getOrderHistory(this.editForm);
    if (orderHistory.id !== null) {
      this.subscribeToSaveResponse(this.orderHistoryService.update(orderHistory));
    } else {
      this.subscribeToSaveResponse(this.orderHistoryService.create(orderHistory));
    }
  }

  protected subscribeToSaveResponse(result: Observable<HttpResponse<IOrderHistory>>): void {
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

  protected updateForm(orderHistory: IOrderHistory): void {
    this.orderHistory = orderHistory;
    this.orderHistoryFormService.resetForm(this.editForm, orderHistory);

    this.usersSharedCollection = this.userService.addUserToCollectionIfMissing<IUser>(
      this.usersSharedCollection,
      orderHistory.eventBy,
      orderHistory.reversedBy
    );
    this.ordersSharedCollection = this.orderService.addOrderToCollectionIfMissing<IOrder>(this.ordersSharedCollection, orderHistory.order);
  }

  protected loadRelationshipsOptions(): void {
    this.userService
      .query()
      .pipe(map((res: HttpResponse<IUser[]>) => res.body ?? []))
      .pipe(
        map((users: IUser[]) =>
          this.userService.addUserToCollectionIfMissing<IUser>(users, this.orderHistory?.eventBy, this.orderHistory?.reversedBy)
        )
      )
      .subscribe((users: IUser[]) => (this.usersSharedCollection = users));

    this.orderService
      .query()
      .pipe(map((res: HttpResponse<IOrder[]>) => res.body ?? []))
      .pipe(map((orders: IOrder[]) => this.orderService.addOrderToCollectionIfMissing<IOrder>(orders, this.orderHistory?.order)))
      .subscribe((orders: IOrder[]) => (this.ordersSharedCollection = orders));
  }
}
