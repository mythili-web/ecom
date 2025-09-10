import { Component, OnInit } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRoute } from '@angular/router';
import { Observable } from 'rxjs';
import { finalize, map } from 'rxjs/operators';

import { ShipmentFormService, ShipmentFormGroup } from './shipment-form.service';
import { IShipment } from '../shipment.model';
import { ShipmentService } from '../service/shipment.service';
import { AlertError } from 'app/shared/alert/alert-error.model';
import { EventManager, EventWithContent } from 'app/core/util/event-manager.service';
import { DataUtils, FileLoadError } from 'app/core/util/data-util.service';
import { IShippingMethod } from 'app/entities/shipping-method/shipping-method.model';
import { ShippingMethodService } from 'app/entities/shipping-method/service/shipping-method.service';
import { IOrder } from 'app/entities/order/order.model';
import { OrderService } from 'app/entities/order/service/order.service';
import { ShipmentStatus } from 'app/entities/enumerations/shipment-status.model';

@Component({
  selector: 'sys-shipment-update',
  templateUrl: './shipment-update.component.html',
})
export class ShipmentUpdateComponent implements OnInit {
  isSaving = false;
  shipment: IShipment | null = null;
  shipmentStatusValues = Object.keys(ShipmentStatus);

  shippingMethodsSharedCollection: IShippingMethod[] = [];
  ordersSharedCollection: IOrder[] = [];

  editForm: ShipmentFormGroup = this.shipmentFormService.createShipmentFormGroup();

  constructor(
    protected dataUtils: DataUtils,
    protected eventManager: EventManager,
    protected shipmentService: ShipmentService,
    protected shipmentFormService: ShipmentFormService,
    protected shippingMethodService: ShippingMethodService,
    protected orderService: OrderService,
    protected activatedRoute: ActivatedRoute
  ) {}

  compareShippingMethod = (o1: IShippingMethod | null, o2: IShippingMethod | null): boolean =>
    this.shippingMethodService.compareShippingMethod(o1, o2);

  compareOrder = (o1: IOrder | null, o2: IOrder | null): boolean => this.orderService.compareOrder(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ shipment }) => {
      this.shipment = shipment;
      if (shipment) {
        this.updateForm(shipment);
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
    const shipment = this.shipmentFormService.getShipment(this.editForm);
    if (shipment.id !== null) {
      this.subscribeToSaveResponse(this.shipmentService.update(shipment));
    } else {
      this.subscribeToSaveResponse(this.shipmentService.create(shipment));
    }
  }

  protected subscribeToSaveResponse(result: Observable<HttpResponse<IShipment>>): void {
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

  protected updateForm(shipment: IShipment): void {
    this.shipment = shipment;
    this.shipmentFormService.resetForm(this.editForm, shipment);

    this.shippingMethodsSharedCollection = this.shippingMethodService.addShippingMethodToCollectionIfMissing<IShippingMethod>(
      this.shippingMethodsSharedCollection,
      shipment.shippingMethod
    );
    this.ordersSharedCollection = this.orderService.addOrderToCollectionIfMissing<IOrder>(this.ordersSharedCollection, shipment.order);
  }

  protected loadRelationshipsOptions(): void {
    this.shippingMethodService
      .query()
      .pipe(map((res: HttpResponse<IShippingMethod[]>) => res.body ?? []))
      .pipe(
        map((shippingMethods: IShippingMethod[]) =>
          this.shippingMethodService.addShippingMethodToCollectionIfMissing<IShippingMethod>(shippingMethods, this.shipment?.shippingMethod)
        )
      )
      .subscribe((shippingMethods: IShippingMethod[]) => (this.shippingMethodsSharedCollection = shippingMethods));

    this.orderService
      .query()
      .pipe(map((res: HttpResponse<IOrder[]>) => res.body ?? []))
      .pipe(map((orders: IOrder[]) => this.orderService.addOrderToCollectionIfMissing<IOrder>(orders, this.shipment?.order)))
      .subscribe((orders: IOrder[]) => (this.ordersSharedCollection = orders));
  }
}
