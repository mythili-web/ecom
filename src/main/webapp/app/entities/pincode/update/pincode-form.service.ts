import { Injectable } from '@angular/core';
import { FormGroup, FormControl, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';
import { DATE_TIME_FORMAT } from 'app/config/input.constants';
import { IPincode, NewPincode } from '../pincode.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IPincode for edit and NewPincodeFormGroupInput for create.
 */
type PincodeFormGroupInput = IPincode | PartialWithRequiredKeyOf<NewPincode>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends IPincode | NewPincode> = Omit<T, 'createdDate' | 'modifiedDate'> & {
  createdDate?: string | null;
  modifiedDate?: string | null;
};

type PincodeFormRawValue = FormValueOf<IPincode>;

type NewPincodeFormRawValue = FormValueOf<NewPincode>;

type PincodeFormDefaults = Pick<
  NewPincode,
  | 'id'
  | 'isActive'
  | 'deliveryAvailable'
  | 'expressDeliveryAvailable'
  | 'sameDayDeliveryAvailable'
  | 'codAvailable'
  | 'isUrban'
  | 'holidayDelivery'
  | 'weekendDelivery'
  | 'highRiskArea'
  | 'verificationRequired'
  | 'createdDate'
  | 'modifiedDate'
>;

type PincodeFormGroupContent = {
  id: FormControl<PincodeFormRawValue['id'] | NewPincode['id']>;
  code: FormControl<PincodeFormRawValue['code']>;
  area: FormControl<PincodeFormRawValue['area']>;
  district: FormControl<PincodeFormRawValue['district']>;
  isActive: FormControl<PincodeFormRawValue['isActive']>;
  deliveryAvailable: FormControl<PincodeFormRawValue['deliveryAvailable']>;
  expressDeliveryAvailable: FormControl<PincodeFormRawValue['expressDeliveryAvailable']>;
  sameDayDeliveryAvailable: FormControl<PincodeFormRawValue['sameDayDeliveryAvailable']>;
  codAvailable: FormControl<PincodeFormRawValue['codAvailable']>;
  standardDeliveryDays: FormControl<PincodeFormRawValue['standardDeliveryDays']>;
  expressDeliveryDays: FormControl<PincodeFormRawValue['expressDeliveryDays']>;
  sameDayDeliveryCutoff: FormControl<PincodeFormRawValue['sameDayDeliveryCutoff']>;
  isUrban: FormControl<PincodeFormRawValue['isUrban']>;
  serviceLevel: FormControl<PincodeFormRawValue['serviceLevel']>;
  lastMilePartner: FormControl<PincodeFormRawValue['lastMilePartner']>;
  hubDistance: FormControl<PincodeFormRawValue['hubDistance']>;
  standardDeliveryCharge: FormControl<PincodeFormRawValue['standardDeliveryCharge']>;
  expressDeliveryCharge: FormControl<PincodeFormRawValue['expressDeliveryCharge']>;
  sameDayDeliveryCharge: FormControl<PincodeFormRawValue['sameDayDeliveryCharge']>;
  freeDeliveryThreshold: FormControl<PincodeFormRawValue['freeDeliveryThreshold']>;
  codCharge: FormControl<PincodeFormRawValue['codCharge']>;
  latitude: FormControl<PincodeFormRawValue['latitude']>;
  longitude: FormControl<PincodeFormRawValue['longitude']>;
  deliveryRestrictions: FormControl<PincodeFormRawValue['deliveryRestrictions']>;
  specialInstructions: FormControl<PincodeFormRawValue['specialInstructions']>;
  blacklistedCategories: FormControl<PincodeFormRawValue['blacklistedCategories']>;
  holidayDelivery: FormControl<PincodeFormRawValue['holidayDelivery']>;
  weekendDelivery: FormControl<PincodeFormRawValue['weekendDelivery']>;
  deliveryTimeSlots: FormControl<PincodeFormRawValue['deliveryTimeSlots']>;
  highRiskArea: FormControl<PincodeFormRawValue['highRiskArea']>;
  securityDeposit: FormControl<PincodeFormRawValue['securityDeposit']>;
  verificationRequired: FormControl<PincodeFormRawValue['verificationRequired']>;
  averageDeliveryRating: FormControl<PincodeFormRawValue['averageDeliveryRating']>;
  deliveryAttempts: FormControl<PincodeFormRawValue['deliveryAttempts']>;
  successfulDeliveries: FormControl<PincodeFormRawValue['successfulDeliveries']>;
  rtoRate: FormControl<PincodeFormRawValue['rtoRate']>;
  customerComplaintRate: FormControl<PincodeFormRawValue['customerComplaintRate']>;
  createdDate: FormControl<PincodeFormRawValue['createdDate']>;
  modifiedDate: FormControl<PincodeFormRawValue['modifiedDate']>;
  createdBy: FormControl<PincodeFormRawValue['createdBy']>;
  modifiedBy: FormControl<PincodeFormRawValue['modifiedBy']>;
  city: FormControl<PincodeFormRawValue['city']>;
};

export type PincodeFormGroup = FormGroup<PincodeFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class PincodeFormService {
  createPincodeFormGroup(pincode: PincodeFormGroupInput = { id: null }): PincodeFormGroup {
    const pincodeRawValue = this.convertPincodeToPincodeRawValue({
      ...this.getFormDefaults(),
      ...pincode,
    });
    return new FormGroup<PincodeFormGroupContent>({
      id: new FormControl(
        { value: pincodeRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        }
      ),
      code: new FormControl(pincodeRawValue.code, {
        validators: [Validators.required, Validators.maxLength(20)],
      }),
      area: new FormControl(pincodeRawValue.area, {
        validators: [Validators.maxLength(200)],
      }),
      district: new FormControl(pincodeRawValue.district, {
        validators: [Validators.maxLength(100)],
      }),
      isActive: new FormControl(pincodeRawValue.isActive, {
        validators: [Validators.required],
      }),
      deliveryAvailable: new FormControl(pincodeRawValue.deliveryAvailable, {
        validators: [Validators.required],
      }),
      expressDeliveryAvailable: new FormControl(pincodeRawValue.expressDeliveryAvailable),
      sameDayDeliveryAvailable: new FormControl(pincodeRawValue.sameDayDeliveryAvailable),
      codAvailable: new FormControl(pincodeRawValue.codAvailable, {
        validators: [Validators.required],
      }),
      standardDeliveryDays: new FormControl(pincodeRawValue.standardDeliveryDays, {
        validators: [Validators.min(1), Validators.max(30)],
      }),
      expressDeliveryDays: new FormControl(pincodeRawValue.expressDeliveryDays, {
        validators: [Validators.min(1), Validators.max(7)],
      }),
      sameDayDeliveryCutoff: new FormControl(pincodeRawValue.sameDayDeliveryCutoff, {
        validators: [Validators.maxLength(10)],
      }),
      isUrban: new FormControl(pincodeRawValue.isUrban),
      serviceLevel: new FormControl(pincodeRawValue.serviceLevel, {
        validators: [Validators.required],
      }),
      lastMilePartner: new FormControl(pincodeRawValue.lastMilePartner, {
        validators: [Validators.maxLength(100)],
      }),
      hubDistance: new FormControl(pincodeRawValue.hubDistance, {
        validators: [Validators.min(0)],
      }),
      standardDeliveryCharge: new FormControl(pincodeRawValue.standardDeliveryCharge, {
        validators: [Validators.min(0)],
      }),
      expressDeliveryCharge: new FormControl(pincodeRawValue.expressDeliveryCharge, {
        validators: [Validators.min(0)],
      }),
      sameDayDeliveryCharge: new FormControl(pincodeRawValue.sameDayDeliveryCharge, {
        validators: [Validators.min(0)],
      }),
      freeDeliveryThreshold: new FormControl(pincodeRawValue.freeDeliveryThreshold, {
        validators: [Validators.min(0)],
      }),
      codCharge: new FormControl(pincodeRawValue.codCharge, {
        validators: [Validators.min(0)],
      }),
      latitude: new FormControl(pincodeRawValue.latitude),
      longitude: new FormControl(pincodeRawValue.longitude),
      deliveryRestrictions: new FormControl(pincodeRawValue.deliveryRestrictions, {
        validators: [Validators.maxLength(1000)],
      }),
      specialInstructions: new FormControl(pincodeRawValue.specialInstructions, {
        validators: [Validators.maxLength(1000)],
      }),
      blacklistedCategories: new FormControl(pincodeRawValue.blacklistedCategories),
      holidayDelivery: new FormControl(pincodeRawValue.holidayDelivery),
      weekendDelivery: new FormControl(pincodeRawValue.weekendDelivery),
      deliveryTimeSlots: new FormControl(pincodeRawValue.deliveryTimeSlots),
      highRiskArea: new FormControl(pincodeRawValue.highRiskArea),
      securityDeposit: new FormControl(pincodeRawValue.securityDeposit, {
        validators: [Validators.min(0)],
      }),
      verificationRequired: new FormControl(pincodeRawValue.verificationRequired),
      averageDeliveryRating: new FormControl(pincodeRawValue.averageDeliveryRating, {
        validators: [Validators.min(0), Validators.max(5)],
      }),
      deliveryAttempts: new FormControl(pincodeRawValue.deliveryAttempts, {
        validators: [Validators.min(0)],
      }),
      successfulDeliveries: new FormControl(pincodeRawValue.successfulDeliveries, {
        validators: [Validators.min(0)],
      }),
      rtoRate: new FormControl(pincodeRawValue.rtoRate, {
        validators: [Validators.min(0), Validators.max(100)],
      }),
      customerComplaintRate: new FormControl(pincodeRawValue.customerComplaintRate, {
        validators: [Validators.min(0), Validators.max(100)],
      }),
      createdDate: new FormControl(pincodeRawValue.createdDate, {
        validators: [Validators.required],
      }),
      modifiedDate: new FormControl(pincodeRawValue.modifiedDate),
      createdBy: new FormControl(pincodeRawValue.createdBy, {
        validators: [Validators.required],
      }),
      modifiedBy: new FormControl(pincodeRawValue.modifiedBy),
      city: new FormControl(pincodeRawValue.city),
    });
  }

  getPincode(form: PincodeFormGroup): IPincode | NewPincode {
    return this.convertPincodeRawValueToPincode(form.getRawValue() as PincodeFormRawValue | NewPincodeFormRawValue);
  }

  resetForm(form: PincodeFormGroup, pincode: PincodeFormGroupInput): void {
    const pincodeRawValue = this.convertPincodeToPincodeRawValue({ ...this.getFormDefaults(), ...pincode });
    form.reset(
      {
        ...pincodeRawValue,
        id: { value: pincodeRawValue.id, disabled: true },
      } as any /* cast to workaround https://github.com/angular/angular/issues/46458 */
    );
  }

  private getFormDefaults(): PincodeFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      isActive: false,
      deliveryAvailable: false,
      expressDeliveryAvailable: false,
      sameDayDeliveryAvailable: false,
      codAvailable: false,
      isUrban: false,
      holidayDelivery: false,
      weekendDelivery: false,
      highRiskArea: false,
      verificationRequired: false,
      createdDate: currentTime,
      modifiedDate: currentTime,
    };
  }

  private convertPincodeRawValueToPincode(rawPincode: PincodeFormRawValue | NewPincodeFormRawValue): IPincode | NewPincode {
    return {
      ...rawPincode,
      createdDate: dayjs(rawPincode.createdDate, DATE_TIME_FORMAT),
      modifiedDate: dayjs(rawPincode.modifiedDate, DATE_TIME_FORMAT),
    };
  }

  private convertPincodeToPincodeRawValue(
    pincode: IPincode | (Partial<NewPincode> & PincodeFormDefaults)
  ): PincodeFormRawValue | PartialWithRequiredKeyOf<NewPincodeFormRawValue> {
    return {
      ...pincode,
      createdDate: pincode.createdDate ? pincode.createdDate.format(DATE_TIME_FORMAT) : undefined,
      modifiedDate: pincode.modifiedDate ? pincode.modifiedDate.format(DATE_TIME_FORMAT) : undefined,
    };
  }
}
