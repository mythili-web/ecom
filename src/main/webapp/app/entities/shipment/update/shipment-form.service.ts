import { Injectable } from '@angular/core';
import { FormGroup, FormControl, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';
import { DATE_TIME_FORMAT } from 'app/config/input.constants';
import { IShipment, NewShipment } from '../shipment.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IShipment for edit and NewShipmentFormGroupInput for create.
 */
type ShipmentFormGroupInput = IShipment | PartialWithRequiredKeyOf<NewShipment>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends IShipment | NewShipment> = Omit<T, 'shippedDate' | 'createdAt' | 'updatedAt'> & {
  shippedDate?: string | null;
  createdAt?: string | null;
  updatedAt?: string | null;
};

type ShipmentFormRawValue = FormValueOf<IShipment>;

type NewShipmentFormRawValue = FormValueOf<NewShipment>;

type ShipmentFormDefaults = Pick<NewShipment, 'id' | 'shippedDate' | 'returnToSender' | 'createdAt' | 'updatedAt'>;

type ShipmentFormGroupContent = {
  id: FormControl<ShipmentFormRawValue['id'] | NewShipment['id']>;
  trackingNumber: FormControl<ShipmentFormRawValue['trackingNumber']>;
  carrier: FormControl<ShipmentFormRawValue['carrier']>;
  carrierService: FormControl<ShipmentFormRawValue['carrierService']>;
  status: FormControl<ShipmentFormRawValue['status']>;
  shippedDate: FormControl<ShipmentFormRawValue['shippedDate']>;
  estimatedDeliveryDate: FormControl<ShipmentFormRawValue['estimatedDeliveryDate']>;
  actualDeliveryDate: FormControl<ShipmentFormRawValue['actualDeliveryDate']>;
  weight: FormControl<ShipmentFormRawValue['weight']>;
  dimensions: FormControl<ShipmentFormRawValue['dimensions']>;
  packageCount: FormControl<ShipmentFormRawValue['packageCount']>;
  shippingCost: FormControl<ShipmentFormRawValue['shippingCost']>;
  insuranceValue: FormControl<ShipmentFormRawValue['insuranceValue']>;
  codAmount: FormControl<ShipmentFormRawValue['codAmount']>;
  deliveryInstructions: FormControl<ShipmentFormRawValue['deliveryInstructions']>;
  pickupLocation: FormControl<ShipmentFormRawValue['pickupLocation']>;
  deliveryLocation: FormControl<ShipmentFormRawValue['deliveryLocation']>;
  deliveredTo: FormControl<ShipmentFormRawValue['deliveredTo']>;
  deliverySignature: FormControl<ShipmentFormRawValue['deliverySignature']>;
  failureReason: FormControl<ShipmentFormRawValue['failureReason']>;
  returnToSender: FormControl<ShipmentFormRawValue['returnToSender']>;
  notes: FormControl<ShipmentFormRawValue['notes']>;
  createdAt: FormControl<ShipmentFormRawValue['createdAt']>;
  updatedAt: FormControl<ShipmentFormRawValue['updatedAt']>;
  shippingMethod: FormControl<ShipmentFormRawValue['shippingMethod']>;
  order: FormControl<ShipmentFormRawValue['order']>;
};

export type ShipmentFormGroup = FormGroup<ShipmentFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class ShipmentFormService {
  createShipmentFormGroup(shipment: ShipmentFormGroupInput = { id: null }): ShipmentFormGroup {
    const shipmentRawValue = this.convertShipmentToShipmentRawValue({
      ...this.getFormDefaults(),
      ...shipment,
    });
    return new FormGroup<ShipmentFormGroupContent>({
      id: new FormControl(
        { value: shipmentRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        }
      ),
      trackingNumber: new FormControl(shipmentRawValue.trackingNumber, {
        validators: [Validators.maxLength(100)],
      }),
      carrier: new FormControl(shipmentRawValue.carrier, {
        validators: [Validators.maxLength(100)],
      }),
      carrierService: new FormControl(shipmentRawValue.carrierService, {
        validators: [Validators.maxLength(100)],
      }),
      status: new FormControl(shipmentRawValue.status, {
        validators: [Validators.required],
      }),
      shippedDate: new FormControl(shipmentRawValue.shippedDate),
      estimatedDeliveryDate: new FormControl(shipmentRawValue.estimatedDeliveryDate),
      actualDeliveryDate: new FormControl(shipmentRawValue.actualDeliveryDate),
      weight: new FormControl(shipmentRawValue.weight, {
        validators: [Validators.min(0)],
      }),
      dimensions: new FormControl(shipmentRawValue.dimensions, {
        validators: [Validators.maxLength(100)],
      }),
      packageCount: new FormControl(shipmentRawValue.packageCount, {
        validators: [Validators.min(1)],
      }),
      shippingCost: new FormControl(shipmentRawValue.shippingCost, {
        validators: [Validators.min(0)],
      }),
      insuranceValue: new FormControl(shipmentRawValue.insuranceValue, {
        validators: [Validators.min(0)],
      }),
      codAmount: new FormControl(shipmentRawValue.codAmount, {
        validators: [Validators.min(0)],
      }),
      deliveryInstructions: new FormControl(shipmentRawValue.deliveryInstructions, {
        validators: [Validators.maxLength(500)],
      }),
      pickupLocation: new FormControl(shipmentRawValue.pickupLocation, {
        validators: [Validators.maxLength(500)],
      }),
      deliveryLocation: new FormControl(shipmentRawValue.deliveryLocation, {
        validators: [Validators.maxLength(500)],
      }),
      deliveredTo: new FormControl(shipmentRawValue.deliveredTo, {
        validators: [Validators.maxLength(200)],
      }),
      deliverySignature: new FormControl(shipmentRawValue.deliverySignature),
      failureReason: new FormControl(shipmentRawValue.failureReason, {
        validators: [Validators.maxLength(500)],
      }),
      returnToSender: new FormControl(shipmentRawValue.returnToSender),
      notes: new FormControl(shipmentRawValue.notes),
      createdAt: new FormControl(shipmentRawValue.createdAt),
      updatedAt: new FormControl(shipmentRawValue.updatedAt),
      shippingMethod: new FormControl(shipmentRawValue.shippingMethod),
      order: new FormControl(shipmentRawValue.order),
    });
  }

  getShipment(form: ShipmentFormGroup): IShipment | NewShipment {
    return this.convertShipmentRawValueToShipment(form.getRawValue() as ShipmentFormRawValue | NewShipmentFormRawValue);
  }

  resetForm(form: ShipmentFormGroup, shipment: ShipmentFormGroupInput): void {
    const shipmentRawValue = this.convertShipmentToShipmentRawValue({ ...this.getFormDefaults(), ...shipment });
    form.reset(
      {
        ...shipmentRawValue,
        id: { value: shipmentRawValue.id, disabled: true },
      } as any /* cast to workaround https://github.com/angular/angular/issues/46458 */
    );
  }

  private getFormDefaults(): ShipmentFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      shippedDate: currentTime,
      returnToSender: false,
      createdAt: currentTime,
      updatedAt: currentTime,
    };
  }

  private convertShipmentRawValueToShipment(rawShipment: ShipmentFormRawValue | NewShipmentFormRawValue): IShipment | NewShipment {
    return {
      ...rawShipment,
      shippedDate: dayjs(rawShipment.shippedDate, DATE_TIME_FORMAT),
      createdAt: dayjs(rawShipment.createdAt, DATE_TIME_FORMAT),
      updatedAt: dayjs(rawShipment.updatedAt, DATE_TIME_FORMAT),
    };
  }

  private convertShipmentToShipmentRawValue(
    shipment: IShipment | (Partial<NewShipment> & ShipmentFormDefaults)
  ): ShipmentFormRawValue | PartialWithRequiredKeyOf<NewShipmentFormRawValue> {
    return {
      ...shipment,
      shippedDate: shipment.shippedDate ? shipment.shippedDate.format(DATE_TIME_FORMAT) : undefined,
      createdAt: shipment.createdAt ? shipment.createdAt.format(DATE_TIME_FORMAT) : undefined,
      updatedAt: shipment.updatedAt ? shipment.updatedAt.format(DATE_TIME_FORMAT) : undefined,
    };
  }
}
