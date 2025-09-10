import { Injectable } from '@angular/core';
import { FormGroup, FormControl, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';
import { DATE_TIME_FORMAT } from 'app/config/input.constants';
import { IDeliveryAttempt, NewDeliveryAttempt } from '../delivery-attempt.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IDeliveryAttempt for edit and NewDeliveryAttemptFormGroupInput for create.
 */
type DeliveryAttemptFormGroupInput = IDeliveryAttempt | PartialWithRequiredKeyOf<NewDeliveryAttempt>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends IDeliveryAttempt | NewDeliveryAttempt> = Omit<
  T,
  'attemptStartTime' | 'attemptEndTime' | 'createdAt' | 'updatedAt'
> & {
  attemptStartTime?: string | null;
  attemptEndTime?: string | null;
  createdAt?: string | null;
  updatedAt?: string | null;
};

type DeliveryAttemptFormRawValue = FormValueOf<IDeliveryAttempt>;

type NewDeliveryAttemptFormRawValue = FormValueOf<NewDeliveryAttempt>;

type DeliveryAttemptFormDefaults = Pick<
  NewDeliveryAttempt,
  | 'id'
  | 'customerAvailable'
  | 'alternatePersonReceived'
  | 'otpVerified'
  | 'idVerificationDone'
  | 'isRescheduled'
  | 'customerRequestedReschedule'
  | 'maxAttemptsReached'
  | 'addressAccessible'
  | 'hasElevator'
  | 'securityAvailable'
  | 'customerNotified'
  | 'communicationBarrier'
  | 'packageTampered'
  | 'weightVerified'
  | 'holidayOrEvent'
  | 'supervisorVerified'
  | 'followUpRequired'
  | 'managerNotified'
  | 'internetConnectivity'
  | 'dataSync'
  | 'attemptStartTime'
  | 'attemptEndTime'
  | 'createdAt'
  | 'updatedAt'
  | 'locationTracked'
  | 'complianceChecked'
>;

type DeliveryAttemptFormGroupContent = {
  id: FormControl<DeliveryAttemptFormRawValue['id'] | NewDeliveryAttempt['id']>;
  attemptNumber: FormControl<DeliveryAttemptFormRawValue['attemptNumber']>;
  attemptDate: FormControl<DeliveryAttemptFormRawValue['attemptDate']>;
  attemptTime: FormControl<DeliveryAttemptFormRawValue['attemptTime']>;
  status: FormControl<DeliveryAttemptFormRawValue['status']>;
  agentPhone: FormControl<DeliveryAttemptFormRawValue['agentPhone']>;
  vehicleNumber: FormControl<DeliveryAttemptFormRawValue['vehicleNumber']>;
  attemptLocation: FormControl<DeliveryAttemptFormRawValue['attemptLocation']>;
  gpsCoordinates: FormControl<DeliveryAttemptFormRawValue['gpsCoordinates']>;
  failureReason: FormControl<DeliveryAttemptFormRawValue['failureReason']>;
  failureDescription: FormControl<DeliveryAttemptFormRawValue['failureDescription']>;
  customerAvailable: FormControl<DeliveryAttemptFormRawValue['customerAvailable']>;
  customerContactAttempts: FormControl<DeliveryAttemptFormRawValue['customerContactAttempts']>;
  alternatePersonReceived: FormControl<DeliveryAttemptFormRawValue['alternatePersonReceived']>;
  alternatePersonName: FormControl<DeliveryAttemptFormRawValue['alternatePersonName']>;
  alternatePersonRelation: FormControl<DeliveryAttemptFormRawValue['alternatePersonRelation']>;
  alternatePersonId: FormControl<DeliveryAttemptFormRawValue['alternatePersonId']>;
  deliveryProofType: FormControl<DeliveryAttemptFormRawValue['deliveryProofType']>;
  signatureImage: FormControl<DeliveryAttemptFormRawValue['signatureImage']>;
  deliveryPhoto: FormControl<DeliveryAttemptFormRawValue['deliveryPhoto']>;
  otpVerified: FormControl<DeliveryAttemptFormRawValue['otpVerified']>;
  idVerificationDone: FormControl<DeliveryAttemptFormRawValue['idVerificationDone']>;
  verificationDetails: FormControl<DeliveryAttemptFormRawValue['verificationDetails']>;
  isRescheduled: FormControl<DeliveryAttemptFormRawValue['isRescheduled']>;
  nextAttemptDate: FormControl<DeliveryAttemptFormRawValue['nextAttemptDate']>;
  nextAttemptTimeSlot: FormControl<DeliveryAttemptFormRawValue['nextAttemptTimeSlot']>;
  rescheduleReason: FormControl<DeliveryAttemptFormRawValue['rescheduleReason']>;
  customerRequestedReschedule: FormControl<DeliveryAttemptFormRawValue['customerRequestedReschedule']>;
  maxAttemptsReached: FormControl<DeliveryAttemptFormRawValue['maxAttemptsReached']>;
  addressAccessible: FormControl<DeliveryAttemptFormRawValue['addressAccessible']>;
  buildingType: FormControl<DeliveryAttemptFormRawValue['buildingType']>;
  floorNumber: FormControl<DeliveryAttemptFormRawValue['floorNumber']>;
  hasElevator: FormControl<DeliveryAttemptFormRawValue['hasElevator']>;
  securityAvailable: FormControl<DeliveryAttemptFormRawValue['securityAvailable']>;
  accessInstructions: FormControl<DeliveryAttemptFormRawValue['accessInstructions']>;
  landmarkNearby: FormControl<DeliveryAttemptFormRawValue['landmarkNearby']>;
  customerNotified: FormControl<DeliveryAttemptFormRawValue['customerNotified']>;
  notificationMethod: FormControl<DeliveryAttemptFormRawValue['notificationMethod']>;
  customerResponse: FormControl<DeliveryAttemptFormRawValue['customerResponse']>;
  languageUsed: FormControl<DeliveryAttemptFormRawValue['languageUsed']>;
  communicationBarrier: FormControl<DeliveryAttemptFormRawValue['communicationBarrier']>;
  packageCondition: FormControl<DeliveryAttemptFormRawValue['packageCondition']>;
  packageTampered: FormControl<DeliveryAttemptFormRawValue['packageTampered']>;
  tamperingDetails: FormControl<DeliveryAttemptFormRawValue['tamperingDetails']>;
  weightVerified: FormControl<DeliveryAttemptFormRawValue['weightVerified']>;
  actualWeight: FormControl<DeliveryAttemptFormRawValue['actualWeight']>;
  expectedWeight: FormControl<DeliveryAttemptFormRawValue['expectedWeight']>;
  weatherCondition: FormControl<DeliveryAttemptFormRawValue['weatherCondition']>;
  trafficCondition: FormControl<DeliveryAttemptFormRawValue['trafficCondition']>;
  holidayOrEvent: FormControl<DeliveryAttemptFormRawValue['holidayOrEvent']>;
  areaRestrictions: FormControl<DeliveryAttemptFormRawValue['areaRestrictions']>;
  externalFactors: FormControl<DeliveryAttemptFormRawValue['externalFactors']>;
  attemptDuration: FormControl<DeliveryAttemptFormRawValue['attemptDuration']>;
  travelTimeToLocation: FormControl<DeliveryAttemptFormRawValue['travelTimeToLocation']>;
  waitingTime: FormControl<DeliveryAttemptFormRawValue['waitingTime']>;
  returnJourneyTime: FormControl<DeliveryAttemptFormRawValue['returnJourneyTime']>;
  fuelCost: FormControl<DeliveryAttemptFormRawValue['fuelCost']>;
  attemptCost: FormControl<DeliveryAttemptFormRawValue['attemptCost']>;
  supervisorVerified: FormControl<DeliveryAttemptFormRawValue['supervisorVerified']>;
  supervisorComments: FormControl<DeliveryAttemptFormRawValue['supervisorComments']>;
  customerSatisfactionRating: FormControl<DeliveryAttemptFormRawValue['customerSatisfactionRating']>;
  agentPerformanceRating: FormControl<DeliveryAttemptFormRawValue['agentPerformanceRating']>;
  qualityScore: FormControl<DeliveryAttemptFormRawValue['qualityScore']>;
  followUpRequired: FormControl<DeliveryAttemptFormRawValue['followUpRequired']>;
  followUpDate: FormControl<DeliveryAttemptFormRawValue['followUpDate']>;
  followUpAssignedTo: FormControl<DeliveryAttemptFormRawValue['followUpAssignedTo']>;
  escalationLevel: FormControl<DeliveryAttemptFormRawValue['escalationLevel']>;
  managerNotified: FormControl<DeliveryAttemptFormRawValue['managerNotified']>;
  appVersion: FormControl<DeliveryAttemptFormRawValue['appVersion']>;
  deviceInfo: FormControl<DeliveryAttemptFormRawValue['deviceInfo']>;
  internetConnectivity: FormControl<DeliveryAttemptFormRawValue['internetConnectivity']>;
  gpsAccuracy: FormControl<DeliveryAttemptFormRawValue['gpsAccuracy']>;
  batteryLevel: FormControl<DeliveryAttemptFormRawValue['batteryLevel']>;
  dataSync: FormControl<DeliveryAttemptFormRawValue['dataSync']>;
  attemptStartTime: FormControl<DeliveryAttemptFormRawValue['attemptStartTime']>;
  attemptEndTime: FormControl<DeliveryAttemptFormRawValue['attemptEndTime']>;
  createdAt: FormControl<DeliveryAttemptFormRawValue['createdAt']>;
  updatedAt: FormControl<DeliveryAttemptFormRawValue['updatedAt']>;
  ipAddress: FormControl<DeliveryAttemptFormRawValue['ipAddress']>;
  locationTracked: FormControl<DeliveryAttemptFormRawValue['locationTracked']>;
  complianceChecked: FormControl<DeliveryAttemptFormRawValue['complianceChecked']>;
  agentNotes: FormControl<DeliveryAttemptFormRawValue['agentNotes']>;
  customerComments: FormControl<DeliveryAttemptFormRawValue['customerComments']>;
  internalNotes: FormControl<DeliveryAttemptFormRawValue['internalNotes']>;
  attachments: FormControl<DeliveryAttemptFormRawValue['attachments']>;
  audioRecording: FormControl<DeliveryAttemptFormRawValue['audioRecording']>;
  videoRecording: FormControl<DeliveryAttemptFormRawValue['videoRecording']>;
  deliveryAgent: FormControl<DeliveryAttemptFormRawValue['deliveryAgent']>;
  pincode: FormControl<DeliveryAttemptFormRawValue['pincode']>;
  createdBy: FormControl<DeliveryAttemptFormRawValue['createdBy']>;
  modifiedBy: FormControl<DeliveryAttemptFormRawValue['modifiedBy']>;
  order: FormControl<DeliveryAttemptFormRawValue['order']>;
  shipment: FormControl<DeliveryAttemptFormRawValue['shipment']>;
};

export type DeliveryAttemptFormGroup = FormGroup<DeliveryAttemptFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class DeliveryAttemptFormService {
  createDeliveryAttemptFormGroup(deliveryAttempt: DeliveryAttemptFormGroupInput = { id: null }): DeliveryAttemptFormGroup {
    const deliveryAttemptRawValue = this.convertDeliveryAttemptToDeliveryAttemptRawValue({
      ...this.getFormDefaults(),
      ...deliveryAttempt,
    });
    return new FormGroup<DeliveryAttemptFormGroupContent>({
      id: new FormControl(
        { value: deliveryAttemptRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        }
      ),
      attemptNumber: new FormControl(deliveryAttemptRawValue.attemptNumber, {
        validators: [Validators.required, Validators.min(1)],
      }),
      attemptDate: new FormControl(deliveryAttemptRawValue.attemptDate, {
        validators: [Validators.required],
      }),
      attemptTime: new FormControl(deliveryAttemptRawValue.attemptTime, {
        validators: [Validators.maxLength(10)],
      }),
      status: new FormControl(deliveryAttemptRawValue.status, {
        validators: [Validators.required],
      }),
      agentPhone: new FormControl(deliveryAttemptRawValue.agentPhone, {
        validators: [Validators.maxLength(20)],
      }),
      vehicleNumber: new FormControl(deliveryAttemptRawValue.vehicleNumber, {
        validators: [Validators.maxLength(20)],
      }),
      attemptLocation: new FormControl(deliveryAttemptRawValue.attemptLocation, {
        validators: [Validators.maxLength(500)],
      }),
      gpsCoordinates: new FormControl(deliveryAttemptRawValue.gpsCoordinates, {
        validators: [Validators.maxLength(100)],
      }),
      failureReason: new FormControl(deliveryAttemptRawValue.failureReason),
      failureDescription: new FormControl(deliveryAttemptRawValue.failureDescription, {
        validators: [Validators.maxLength(1000)],
      }),
      customerAvailable: new FormControl(deliveryAttemptRawValue.customerAvailable),
      customerContactAttempts: new FormControl(deliveryAttemptRawValue.customerContactAttempts, {
        validators: [Validators.min(0)],
      }),
      alternatePersonReceived: new FormControl(deliveryAttemptRawValue.alternatePersonReceived),
      alternatePersonName: new FormControl(deliveryAttemptRawValue.alternatePersonName, {
        validators: [Validators.maxLength(200)],
      }),
      alternatePersonRelation: new FormControl(deliveryAttemptRawValue.alternatePersonRelation, {
        validators: [Validators.maxLength(100)],
      }),
      alternatePersonId: new FormControl(deliveryAttemptRawValue.alternatePersonId, {
        validators: [Validators.maxLength(50)],
      }),
      deliveryProofType: new FormControl(deliveryAttemptRawValue.deliveryProofType),
      signatureImage: new FormControl(deliveryAttemptRawValue.signatureImage),
      deliveryPhoto: new FormControl(deliveryAttemptRawValue.deliveryPhoto),
      otpVerified: new FormControl(deliveryAttemptRawValue.otpVerified),
      idVerificationDone: new FormControl(deliveryAttemptRawValue.idVerificationDone),
      verificationDetails: new FormControl(deliveryAttemptRawValue.verificationDetails, {
        validators: [Validators.maxLength(500)],
      }),
      isRescheduled: new FormControl(deliveryAttemptRawValue.isRescheduled),
      nextAttemptDate: new FormControl(deliveryAttemptRawValue.nextAttemptDate),
      nextAttemptTimeSlot: new FormControl(deliveryAttemptRawValue.nextAttemptTimeSlot, {
        validators: [Validators.maxLength(50)],
      }),
      rescheduleReason: new FormControl(deliveryAttemptRawValue.rescheduleReason, {
        validators: [Validators.maxLength(500)],
      }),
      customerRequestedReschedule: new FormControl(deliveryAttemptRawValue.customerRequestedReschedule),
      maxAttemptsReached: new FormControl(deliveryAttemptRawValue.maxAttemptsReached),
      addressAccessible: new FormControl(deliveryAttemptRawValue.addressAccessible),
      buildingType: new FormControl(deliveryAttemptRawValue.buildingType),
      floorNumber: new FormControl(deliveryAttemptRawValue.floorNumber, {
        validators: [Validators.maxLength(10)],
      }),
      hasElevator: new FormControl(deliveryAttemptRawValue.hasElevator),
      securityAvailable: new FormControl(deliveryAttemptRawValue.securityAvailable),
      accessInstructions: new FormControl(deliveryAttemptRawValue.accessInstructions, {
        validators: [Validators.maxLength(1000)],
      }),
      landmarkNearby: new FormControl(deliveryAttemptRawValue.landmarkNearby, {
        validators: [Validators.maxLength(200)],
      }),
      customerNotified: new FormControl(deliveryAttemptRawValue.customerNotified),
      notificationMethod: new FormControl(deliveryAttemptRawValue.notificationMethod),
      customerResponse: new FormControl(deliveryAttemptRawValue.customerResponse, {
        validators: [Validators.maxLength(500)],
      }),
      languageUsed: new FormControl(deliveryAttemptRawValue.languageUsed, {
        validators: [Validators.maxLength(20)],
      }),
      communicationBarrier: new FormControl(deliveryAttemptRawValue.communicationBarrier),
      packageCondition: new FormControl(deliveryAttemptRawValue.packageCondition, {
        validators: [Validators.required],
      }),
      packageTampered: new FormControl(deliveryAttemptRawValue.packageTampered),
      tamperingDetails: new FormControl(deliveryAttemptRawValue.tamperingDetails, {
        validators: [Validators.maxLength(500)],
      }),
      weightVerified: new FormControl(deliveryAttemptRawValue.weightVerified),
      actualWeight: new FormControl(deliveryAttemptRawValue.actualWeight),
      expectedWeight: new FormControl(deliveryAttemptRawValue.expectedWeight),
      weatherCondition: new FormControl(deliveryAttemptRawValue.weatherCondition),
      trafficCondition: new FormControl(deliveryAttemptRawValue.trafficCondition),
      holidayOrEvent: new FormControl(deliveryAttemptRawValue.holidayOrEvent),
      areaRestrictions: new FormControl(deliveryAttemptRawValue.areaRestrictions, {
        validators: [Validators.maxLength(500)],
      }),
      externalFactors: new FormControl(deliveryAttemptRawValue.externalFactors, {
        validators: [Validators.maxLength(1000)],
      }),
      attemptDuration: new FormControl(deliveryAttemptRawValue.attemptDuration),
      travelTimeToLocation: new FormControl(deliveryAttemptRawValue.travelTimeToLocation),
      waitingTime: new FormControl(deliveryAttemptRawValue.waitingTime),
      returnJourneyTime: new FormControl(deliveryAttemptRawValue.returnJourneyTime),
      fuelCost: new FormControl(deliveryAttemptRawValue.fuelCost, {
        validators: [Validators.min(0)],
      }),
      attemptCost: new FormControl(deliveryAttemptRawValue.attemptCost, {
        validators: [Validators.min(0)],
      }),
      supervisorVerified: new FormControl(deliveryAttemptRawValue.supervisorVerified),
      supervisorComments: new FormControl(deliveryAttemptRawValue.supervisorComments, {
        validators: [Validators.maxLength(500)],
      }),
      customerSatisfactionRating: new FormControl(deliveryAttemptRawValue.customerSatisfactionRating, {
        validators: [Validators.min(1), Validators.max(5)],
      }),
      agentPerformanceRating: new FormControl(deliveryAttemptRawValue.agentPerformanceRating, {
        validators: [Validators.min(1), Validators.max(5)],
      }),
      qualityScore: new FormControl(deliveryAttemptRawValue.qualityScore, {
        validators: [Validators.min(0), Validators.max(100)],
      }),
      followUpRequired: new FormControl(deliveryAttemptRawValue.followUpRequired),
      followUpDate: new FormControl(deliveryAttemptRawValue.followUpDate),
      followUpAssignedTo: new FormControl(deliveryAttemptRawValue.followUpAssignedTo, {
        validators: [Validators.maxLength(200)],
      }),
      escalationLevel: new FormControl(deliveryAttemptRawValue.escalationLevel),
      managerNotified: new FormControl(deliveryAttemptRawValue.managerNotified),
      appVersion: new FormControl(deliveryAttemptRawValue.appVersion, {
        validators: [Validators.maxLength(50)],
      }),
      deviceInfo: new FormControl(deliveryAttemptRawValue.deviceInfo, {
        validators: [Validators.maxLength(200)],
      }),
      internetConnectivity: new FormControl(deliveryAttemptRawValue.internetConnectivity),
      gpsAccuracy: new FormControl(deliveryAttemptRawValue.gpsAccuracy),
      batteryLevel: new FormControl(deliveryAttemptRawValue.batteryLevel, {
        validators: [Validators.min(0), Validators.max(100)],
      }),
      dataSync: new FormControl(deliveryAttemptRawValue.dataSync),
      attemptStartTime: new FormControl(deliveryAttemptRawValue.attemptStartTime, {
        validators: [Validators.required],
      }),
      attemptEndTime: new FormControl(deliveryAttemptRawValue.attemptEndTime),
      createdAt: new FormControl(deliveryAttemptRawValue.createdAt, {
        validators: [Validators.required],
      }),
      updatedAt: new FormControl(deliveryAttemptRawValue.updatedAt),
      ipAddress: new FormControl(deliveryAttemptRawValue.ipAddress, {
        validators: [Validators.maxLength(45)],
      }),
      locationTracked: new FormControl(deliveryAttemptRawValue.locationTracked),
      complianceChecked: new FormControl(deliveryAttemptRawValue.complianceChecked),
      agentNotes: new FormControl(deliveryAttemptRawValue.agentNotes),
      customerComments: new FormControl(deliveryAttemptRawValue.customerComments),
      internalNotes: new FormControl(deliveryAttemptRawValue.internalNotes),
      attachments: new FormControl(deliveryAttemptRawValue.attachments),
      audioRecording: new FormControl(deliveryAttemptRawValue.audioRecording),
      videoRecording: new FormControl(deliveryAttemptRawValue.videoRecording),
      deliveryAgent: new FormControl(deliveryAttemptRawValue.deliveryAgent),
      pincode: new FormControl(deliveryAttemptRawValue.pincode),
      createdBy: new FormControl(deliveryAttemptRawValue.createdBy, {
        validators: [Validators.required],
      }),
      modifiedBy: new FormControl(deliveryAttemptRawValue.modifiedBy),
      order: new FormControl(deliveryAttemptRawValue.order),
      shipment: new FormControl(deliveryAttemptRawValue.shipment),
    });
  }

  getDeliveryAttempt(form: DeliveryAttemptFormGroup): IDeliveryAttempt | NewDeliveryAttempt {
    return this.convertDeliveryAttemptRawValueToDeliveryAttempt(
      form.getRawValue() as DeliveryAttemptFormRawValue | NewDeliveryAttemptFormRawValue
    );
  }

  resetForm(form: DeliveryAttemptFormGroup, deliveryAttempt: DeliveryAttemptFormGroupInput): void {
    const deliveryAttemptRawValue = this.convertDeliveryAttemptToDeliveryAttemptRawValue({ ...this.getFormDefaults(), ...deliveryAttempt });
    form.reset(
      {
        ...deliveryAttemptRawValue,
        id: { value: deliveryAttemptRawValue.id, disabled: true },
      } as any /* cast to workaround https://github.com/angular/angular/issues/46458 */
    );
  }

  private getFormDefaults(): DeliveryAttemptFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      customerAvailable: false,
      alternatePersonReceived: false,
      otpVerified: false,
      idVerificationDone: false,
      isRescheduled: false,
      customerRequestedReschedule: false,
      maxAttemptsReached: false,
      addressAccessible: false,
      hasElevator: false,
      securityAvailable: false,
      customerNotified: false,
      communicationBarrier: false,
      packageTampered: false,
      weightVerified: false,
      holidayOrEvent: false,
      supervisorVerified: false,
      followUpRequired: false,
      managerNotified: false,
      internetConnectivity: false,
      dataSync: false,
      attemptStartTime: currentTime,
      attemptEndTime: currentTime,
      createdAt: currentTime,
      updatedAt: currentTime,
      locationTracked: false,
      complianceChecked: false,
    };
  }

  private convertDeliveryAttemptRawValueToDeliveryAttempt(
    rawDeliveryAttempt: DeliveryAttemptFormRawValue | NewDeliveryAttemptFormRawValue
  ): IDeliveryAttempt | NewDeliveryAttempt {
    return {
      ...rawDeliveryAttempt,
      attemptStartTime: dayjs(rawDeliveryAttempt.attemptStartTime, DATE_TIME_FORMAT),
      attemptEndTime: dayjs(rawDeliveryAttempt.attemptEndTime, DATE_TIME_FORMAT),
      createdAt: dayjs(rawDeliveryAttempt.createdAt, DATE_TIME_FORMAT),
      updatedAt: dayjs(rawDeliveryAttempt.updatedAt, DATE_TIME_FORMAT),
    };
  }

  private convertDeliveryAttemptToDeliveryAttemptRawValue(
    deliveryAttempt: IDeliveryAttempt | (Partial<NewDeliveryAttempt> & DeliveryAttemptFormDefaults)
  ): DeliveryAttemptFormRawValue | PartialWithRequiredKeyOf<NewDeliveryAttemptFormRawValue> {
    return {
      ...deliveryAttempt,
      attemptStartTime: deliveryAttempt.attemptStartTime ? deliveryAttempt.attemptStartTime.format(DATE_TIME_FORMAT) : undefined,
      attemptEndTime: deliveryAttempt.attemptEndTime ? deliveryAttempt.attemptEndTime.format(DATE_TIME_FORMAT) : undefined,
      createdAt: deliveryAttempt.createdAt ? deliveryAttempt.createdAt.format(DATE_TIME_FORMAT) : undefined,
      updatedAt: deliveryAttempt.updatedAt ? deliveryAttempt.updatedAt.format(DATE_TIME_FORMAT) : undefined,
    };
  }
}
