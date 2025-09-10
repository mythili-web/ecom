import { Component, OnInit } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRoute } from '@angular/router';
import { Observable } from 'rxjs';
import { finalize, map } from 'rxjs/operators';

import { DeliveryAttemptFormService, DeliveryAttemptFormGroup } from './delivery-attempt-form.service';
import { IDeliveryAttempt } from '../delivery-attempt.model';
import { DeliveryAttemptService } from '../service/delivery-attempt.service';
import { AlertError } from 'app/shared/alert/alert-error.model';
import { EventManager, EventWithContent } from 'app/core/util/event-manager.service';
import { DataUtils, FileLoadError } from 'app/core/util/data-util.service';
import { IUserProfile } from 'app/entities/user-profile/user-profile.model';
import { UserProfileService } from 'app/entities/user-profile/service/user-profile.service';
import { IPincode } from 'app/entities/pincode/pincode.model';
import { PincodeService } from 'app/entities/pincode/service/pincode.service';
import { IUser } from 'app/entities/user/user.model';
import { UserService } from 'app/entities/user/user.service';
import { IOrder } from 'app/entities/order/order.model';
import { OrderService } from 'app/entities/order/service/order.service';
import { IShipment } from 'app/entities/shipment/shipment.model';
import { ShipmentService } from 'app/entities/shipment/service/shipment.service';
import { DeliveryAttemptStatus } from 'app/entities/enumerations/delivery-attempt-status.model';
import { DeliveryFailureReason } from 'app/entities/enumerations/delivery-failure-reason.model';
import { DeliveryProofType } from 'app/entities/enumerations/delivery-proof-type.model';
import { BuildingType } from 'app/entities/enumerations/building-type.model';
import { NotificationChannel } from 'app/entities/enumerations/notification-channel.model';
import { PackageCondition } from 'app/entities/enumerations/package-condition.model';
import { WeatherCondition } from 'app/entities/enumerations/weather-condition.model';
import { TrafficCondition } from 'app/entities/enumerations/traffic-condition.model';
import { EscalationLevel } from 'app/entities/enumerations/escalation-level.model';

@Component({
  selector: 'sys-delivery-attempt-update',
  templateUrl: './delivery-attempt-update.component.html',
})
export class DeliveryAttemptUpdateComponent implements OnInit {
  isSaving = false;
  deliveryAttempt: IDeliveryAttempt | null = null;
  deliveryAttemptStatusValues = Object.keys(DeliveryAttemptStatus);
  deliveryFailureReasonValues = Object.keys(DeliveryFailureReason);
  deliveryProofTypeValues = Object.keys(DeliveryProofType);
  buildingTypeValues = Object.keys(BuildingType);
  notificationChannelValues = Object.keys(NotificationChannel);
  packageConditionValues = Object.keys(PackageCondition);
  weatherConditionValues = Object.keys(WeatherCondition);
  trafficConditionValues = Object.keys(TrafficCondition);
  escalationLevelValues = Object.keys(EscalationLevel);

  userProfilesSharedCollection: IUserProfile[] = [];
  pincodesSharedCollection: IPincode[] = [];
  usersSharedCollection: IUser[] = [];
  ordersSharedCollection: IOrder[] = [];
  shipmentsSharedCollection: IShipment[] = [];

  editForm: DeliveryAttemptFormGroup = this.deliveryAttemptFormService.createDeliveryAttemptFormGroup();

  constructor(
    protected dataUtils: DataUtils,
    protected eventManager: EventManager,
    protected deliveryAttemptService: DeliveryAttemptService,
    protected deliveryAttemptFormService: DeliveryAttemptFormService,
    protected userProfileService: UserProfileService,
    protected pincodeService: PincodeService,
    protected userService: UserService,
    protected orderService: OrderService,
    protected shipmentService: ShipmentService,
    protected activatedRoute: ActivatedRoute
  ) {}

  compareUserProfile = (o1: IUserProfile | null, o2: IUserProfile | null): boolean => this.userProfileService.compareUserProfile(o1, o2);

  comparePincode = (o1: IPincode | null, o2: IPincode | null): boolean => this.pincodeService.comparePincode(o1, o2);

  compareUser = (o1: IUser | null, o2: IUser | null): boolean => this.userService.compareUser(o1, o2);

  compareOrder = (o1: IOrder | null, o2: IOrder | null): boolean => this.orderService.compareOrder(o1, o2);

  compareShipment = (o1: IShipment | null, o2: IShipment | null): boolean => this.shipmentService.compareShipment(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ deliveryAttempt }) => {
      this.deliveryAttempt = deliveryAttempt;
      if (deliveryAttempt) {
        this.updateForm(deliveryAttempt);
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
    const deliveryAttempt = this.deliveryAttemptFormService.getDeliveryAttempt(this.editForm);
    if (deliveryAttempt.id !== null) {
      this.subscribeToSaveResponse(this.deliveryAttemptService.update(deliveryAttempt));
    } else {
      this.subscribeToSaveResponse(this.deliveryAttemptService.create(deliveryAttempt));
    }
  }

  protected subscribeToSaveResponse(result: Observable<HttpResponse<IDeliveryAttempt>>): void {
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

  protected updateForm(deliveryAttempt: IDeliveryAttempt): void {
    this.deliveryAttempt = deliveryAttempt;
    this.deliveryAttemptFormService.resetForm(this.editForm, deliveryAttempt);

    this.userProfilesSharedCollection = this.userProfileService.addUserProfileToCollectionIfMissing<IUserProfile>(
      this.userProfilesSharedCollection,
      deliveryAttempt.deliveryAgent
    );
    this.pincodesSharedCollection = this.pincodeService.addPincodeToCollectionIfMissing<IPincode>(
      this.pincodesSharedCollection,
      deliveryAttempt.pincode
    );
    this.usersSharedCollection = this.userService.addUserToCollectionIfMissing<IUser>(
      this.usersSharedCollection,
      deliveryAttempt.createdBy,
      deliveryAttempt.modifiedBy
    );
    this.ordersSharedCollection = this.orderService.addOrderToCollectionIfMissing<IOrder>(
      this.ordersSharedCollection,
      deliveryAttempt.order
    );
    this.shipmentsSharedCollection = this.shipmentService.addShipmentToCollectionIfMissing<IShipment>(
      this.shipmentsSharedCollection,
      deliveryAttempt.shipment
    );
  }

  protected loadRelationshipsOptions(): void {
    this.userProfileService
      .query()
      .pipe(map((res: HttpResponse<IUserProfile[]>) => res.body ?? []))
      .pipe(
        map((userProfiles: IUserProfile[]) =>
          this.userProfileService.addUserProfileToCollectionIfMissing<IUserProfile>(userProfiles, this.deliveryAttempt?.deliveryAgent)
        )
      )
      .subscribe((userProfiles: IUserProfile[]) => (this.userProfilesSharedCollection = userProfiles));

    this.pincodeService
      .query()
      .pipe(map((res: HttpResponse<IPincode[]>) => res.body ?? []))
      .pipe(
        map((pincodes: IPincode[]) =>
          this.pincodeService.addPincodeToCollectionIfMissing<IPincode>(pincodes, this.deliveryAttempt?.pincode)
        )
      )
      .subscribe((pincodes: IPincode[]) => (this.pincodesSharedCollection = pincodes));

    this.userService
      .query()
      .pipe(map((res: HttpResponse<IUser[]>) => res.body ?? []))
      .pipe(
        map((users: IUser[]) =>
          this.userService.addUserToCollectionIfMissing<IUser>(users, this.deliveryAttempt?.createdBy, this.deliveryAttempt?.modifiedBy)
        )
      )
      .subscribe((users: IUser[]) => (this.usersSharedCollection = users));

    this.orderService
      .query()
      .pipe(map((res: HttpResponse<IOrder[]>) => res.body ?? []))
      .pipe(map((orders: IOrder[]) => this.orderService.addOrderToCollectionIfMissing<IOrder>(orders, this.deliveryAttempt?.order)))
      .subscribe((orders: IOrder[]) => (this.ordersSharedCollection = orders));

    this.shipmentService
      .query()
      .pipe(map((res: HttpResponse<IShipment[]>) => res.body ?? []))
      .pipe(
        map((shipments: IShipment[]) =>
          this.shipmentService.addShipmentToCollectionIfMissing<IShipment>(shipments, this.deliveryAttempt?.shipment)
        )
      )
      .subscribe((shipments: IShipment[]) => (this.shipmentsSharedCollection = shipments));
  }
}
