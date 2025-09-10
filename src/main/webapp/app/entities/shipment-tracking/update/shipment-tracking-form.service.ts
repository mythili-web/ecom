import { Injectable } from '@angular/core';
import { FormGroup, FormControl, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';
import { DATE_TIME_FORMAT } from 'app/config/input.constants';
import { IShipmentTracking, NewShipmentTracking } from '../shipment-tracking.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IShipmentTracking for edit and NewShipmentTrackingFormGroupInput for create.
 */
type ShipmentTrackingFormGroupInput = IShipmentTracking | PartialWithRequiredKeyOf<NewShipmentTracking>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends IShipmentTracking | NewShipmentTracking> = Omit<T, 'timestamp' | 'nextExpectedUpdate'> & {
  timestamp?: string | null;
  nextExpectedUpdate?: string | null;
};

type ShipmentTrackingFormRawValue = FormValueOf<IShipmentTracking>;

type NewShipmentTrackingFormRawValue = FormValueOf<NewShipmentTracking>;

type ShipmentTrackingFormDefaults = Pick<NewShipmentTracking, 'id' | 'timestamp' | 'isPublic' | 'nextExpectedUpdate' | 'deliveryException'>;

type ShipmentTrackingFormGroupContent = {
  id: FormControl<ShipmentTrackingFormRawValue['id'] | NewShipmentTracking['id']>;
  status: FormControl<ShipmentTrackingFormRawValue['status']>;
  location: FormControl<ShipmentTrackingFormRawValue['location']>;
  timestamp: FormControl<ShipmentTrackingFormRawValue['timestamp']>;
  description: FormControl<ShipmentTrackingFormRawValue['description']>;
  isPublic: FormControl<ShipmentTrackingFormRawValue['isPublic']>;
  carrierCode: FormControl<ShipmentTrackingFormRawValue['carrierCode']>;
  facilityName: FormControl<ShipmentTrackingFormRawValue['facilityName']>;
  nextExpectedUpdate: FormControl<ShipmentTrackingFormRawValue['nextExpectedUpdate']>;
  deliveryException: FormControl<ShipmentTrackingFormRawValue['deliveryException']>;
  exceptionReason: FormControl<ShipmentTrackingFormRawValue['exceptionReason']>;
  city: FormControl<ShipmentTrackingFormRawValue['city']>;
  state: FormControl<ShipmentTrackingFormRawValue['state']>;
  country: FormControl<ShipmentTrackingFormRawValue['country']>;
  shipment: FormControl<ShipmentTrackingFormRawValue['shipment']>;
};

export type ShipmentTrackingFormGroup = FormGroup<ShipmentTrackingFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class ShipmentTrackingFormService {
  createShipmentTrackingFormGroup(shipmentTracking: ShipmentTrackingFormGroupInput = { id: null }): ShipmentTrackingFormGroup {
    const shipmentTrackingRawValue = this.convertShipmentTrackingToShipmentTrackingRawValue({
      ...this.getFormDefaults(),
      ...shipmentTracking,
    });
    return new FormGroup<ShipmentTrackingFormGroupContent>({
      id: new FormControl(
        { value: shipmentTrackingRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        }
      ),
      status: new FormControl(shipmentTrackingRawValue.status, {
        validators: [Validators.required],
      }),
      location: new FormControl(shipmentTrackingRawValue.location, {
        validators: [Validators.maxLength(200)],
      }),
      timestamp: new FormControl(shipmentTrackingRawValue.timestamp, {
        validators: [Validators.required],
      }),
      description: new FormControl(shipmentTrackingRawValue.description, {
        validators: [Validators.maxLength(500)],
      }),
      isPublic: new FormControl(shipmentTrackingRawValue.isPublic),
      carrierCode: new FormControl(shipmentTrackingRawValue.carrierCode, {
        validators: [Validators.maxLength(50)],
      }),
      facilityName: new FormControl(shipmentTrackingRawValue.facilityName, {
        validators: [Validators.maxLength(200)],
      }),
      nextExpectedUpdate: new FormControl(shipmentTrackingRawValue.nextExpectedUpdate),
      deliveryException: new FormControl(shipmentTrackingRawValue.deliveryException),
      exceptionReason: new FormControl(shipmentTrackingRawValue.exceptionReason, {
        validators: [Validators.maxLength(500)],
      }),
      city: new FormControl(shipmentTrackingRawValue.city),
      state: new FormControl(shipmentTrackingRawValue.state),
      country: new FormControl(shipmentTrackingRawValue.country),
      shipment: new FormControl(shipmentTrackingRawValue.shipment),
    });
  }

  getShipmentTracking(form: ShipmentTrackingFormGroup): IShipmentTracking | NewShipmentTracking {
    return this.convertShipmentTrackingRawValueToShipmentTracking(
      form.getRawValue() as ShipmentTrackingFormRawValue | NewShipmentTrackingFormRawValue
    );
  }

  resetForm(form: ShipmentTrackingFormGroup, shipmentTracking: ShipmentTrackingFormGroupInput): void {
    const shipmentTrackingRawValue = this.convertShipmentTrackingToShipmentTrackingRawValue({
      ...this.getFormDefaults(),
      ...shipmentTracking,
    });
    form.reset(
      {
        ...shipmentTrackingRawValue,
        id: { value: shipmentTrackingRawValue.id, disabled: true },
      } as any /* cast to workaround https://github.com/angular/angular/issues/46458 */
    );
  }

  private getFormDefaults(): ShipmentTrackingFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      timestamp: currentTime,
      isPublic: false,
      nextExpectedUpdate: currentTime,
      deliveryException: false,
    };
  }

  private convertShipmentTrackingRawValueToShipmentTracking(
    rawShipmentTracking: ShipmentTrackingFormRawValue | NewShipmentTrackingFormRawValue
  ): IShipmentTracking | NewShipmentTracking {
    return {
      ...rawShipmentTracking,
      timestamp: dayjs(rawShipmentTracking.timestamp, DATE_TIME_FORMAT),
      nextExpectedUpdate: dayjs(rawShipmentTracking.nextExpectedUpdate, DATE_TIME_FORMAT),
    };
  }

  private convertShipmentTrackingToShipmentTrackingRawValue(
    shipmentTracking: IShipmentTracking | (Partial<NewShipmentTracking> & ShipmentTrackingFormDefaults)
  ): ShipmentTrackingFormRawValue | PartialWithRequiredKeyOf<NewShipmentTrackingFormRawValue> {
    return {
      ...shipmentTracking,
      timestamp: shipmentTracking.timestamp ? shipmentTracking.timestamp.format(DATE_TIME_FORMAT) : undefined,
      nextExpectedUpdate: shipmentTracking.nextExpectedUpdate ? shipmentTracking.nextExpectedUpdate.format(DATE_TIME_FORMAT) : undefined,
    };
  }
}
