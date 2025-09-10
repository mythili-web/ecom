import { Component, OnInit } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRoute } from '@angular/router';
import { Observable } from 'rxjs';
import { finalize, map } from 'rxjs/operators';

import { ReturnOrderItemFormService, ReturnOrderItemFormGroup } from './return-order-item-form.service';
import { IReturnOrderItem } from '../return-order-item.model';
import { ReturnOrderItemService } from '../service/return-order-item.service';
import { IOrderItem } from 'app/entities/order-item/order-item.model';
import { OrderItemService } from 'app/entities/order-item/service/order-item.service';
import { IReturnOrder } from 'app/entities/return-order/return-order.model';
import { ReturnOrderService } from 'app/entities/return-order/service/return-order.service';
import { ItemCondition } from 'app/entities/enumerations/item-condition.model';

@Component({
  selector: 'sys-return-order-item-update',
  templateUrl: './return-order-item-update.component.html',
})
export class ReturnOrderItemUpdateComponent implements OnInit {
  isSaving = false;
  returnOrderItem: IReturnOrderItem | null = null;
  itemConditionValues = Object.keys(ItemCondition);

  orderItemsSharedCollection: IOrderItem[] = [];
  returnOrdersSharedCollection: IReturnOrder[] = [];

  editForm: ReturnOrderItemFormGroup = this.returnOrderItemFormService.createReturnOrderItemFormGroup();

  constructor(
    protected returnOrderItemService: ReturnOrderItemService,
    protected returnOrderItemFormService: ReturnOrderItemFormService,
    protected orderItemService: OrderItemService,
    protected returnOrderService: ReturnOrderService,
    protected activatedRoute: ActivatedRoute
  ) {}

  compareOrderItem = (o1: IOrderItem | null, o2: IOrderItem | null): boolean => this.orderItemService.compareOrderItem(o1, o2);

  compareReturnOrder = (o1: IReturnOrder | null, o2: IReturnOrder | null): boolean => this.returnOrderService.compareReturnOrder(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ returnOrderItem }) => {
      this.returnOrderItem = returnOrderItem;
      if (returnOrderItem) {
        this.updateForm(returnOrderItem);
      }

      this.loadRelationshipsOptions();
    });
  }

  previousState(): void {
    window.history.back();
  }

  save(): void {
    this.isSaving = true;
    const returnOrderItem = this.returnOrderItemFormService.getReturnOrderItem(this.editForm);
    if (returnOrderItem.id !== null) {
      this.subscribeToSaveResponse(this.returnOrderItemService.update(returnOrderItem));
    } else {
      this.subscribeToSaveResponse(this.returnOrderItemService.create(returnOrderItem));
    }
  }

  protected subscribeToSaveResponse(result: Observable<HttpResponse<IReturnOrderItem>>): void {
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

  protected updateForm(returnOrderItem: IReturnOrderItem): void {
    this.returnOrderItem = returnOrderItem;
    this.returnOrderItemFormService.resetForm(this.editForm, returnOrderItem);

    this.orderItemsSharedCollection = this.orderItemService.addOrderItemToCollectionIfMissing<IOrderItem>(
      this.orderItemsSharedCollection,
      returnOrderItem.orderItem
    );
    this.returnOrdersSharedCollection = this.returnOrderService.addReturnOrderToCollectionIfMissing<IReturnOrder>(
      this.returnOrdersSharedCollection,
      returnOrderItem.returnOrder
    );
  }

  protected loadRelationshipsOptions(): void {
    this.orderItemService
      .query()
      .pipe(map((res: HttpResponse<IOrderItem[]>) => res.body ?? []))
      .pipe(
        map((orderItems: IOrderItem[]) =>
          this.orderItemService.addOrderItemToCollectionIfMissing<IOrderItem>(orderItems, this.returnOrderItem?.orderItem)
        )
      )
      .subscribe((orderItems: IOrderItem[]) => (this.orderItemsSharedCollection = orderItems));

    this.returnOrderService
      .query()
      .pipe(map((res: HttpResponse<IReturnOrder[]>) => res.body ?? []))
      .pipe(
        map((returnOrders: IReturnOrder[]) =>
          this.returnOrderService.addReturnOrderToCollectionIfMissing<IReturnOrder>(returnOrders, this.returnOrderItem?.returnOrder)
        )
      )
      .subscribe((returnOrders: IReturnOrder[]) => (this.returnOrdersSharedCollection = returnOrders));
  }
}
