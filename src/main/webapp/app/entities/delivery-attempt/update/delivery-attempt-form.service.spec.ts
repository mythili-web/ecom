import { TestBed } from '@angular/core/testing';

import { sampleWithRequiredData, sampleWithNewData } from '../delivery-attempt.test-samples';

import { DeliveryAttemptFormService } from './delivery-attempt-form.service';

describe('DeliveryAttempt Form Service', () => {
  let service: DeliveryAttemptFormService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(DeliveryAttemptFormService);
  });

  describe('Service methods', () => {
    describe('createDeliveryAttemptFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createDeliveryAttemptFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            attemptNumber: expect.any(Object),
            attemptDate: expect.any(Object),
            attemptTime: expect.any(Object),
            status: expect.any(Object),
            deliveryAgent: expect.any(Object),
            agentPhone: expect.any(Object),
            vehicleNumber: expect.any(Object),
            attemptLocation: expect.any(Object),
            gpsCoordinates: expect.any(Object),
            failureReason: expect.any(Object),
            failureDescription: expect.any(Object),
            customerAvailable: expect.any(Object),
            customerContactAttempts: expect.any(Object),
            alternatePersonReceived: expect.any(Object),
            alternatePersonName: expect.any(Object),
            alternatePersonRelation: expect.any(Object),
            alternatePersonId: expect.any(Object),
            deliveryProofType: expect.any(Object),
            signatureImage: expect.any(Object),
            deliveryPhoto: expect.any(Object),
            otpVerified: expect.any(Object),
            idVerificationDone: expect.any(Object),
            verificationDetails: expect.any(Object),
            isRescheduled: expect.any(Object),
            nextAttemptDate: expect.any(Object),
            nextAttemptTimeSlot: expect.any(Object),
            rescheduleReason: expect.any(Object),
            customerRequestedReschedule: expect.any(Object),
            maxAttemptsReached: expect.any(Object),
            addressAccessible: expect.any(Object),
            buildingType: expect.any(Object),
            floorNumber: expect.any(Object),
            hasElevator: expect.any(Object),
            securityAvailable: expect.any(Object),
            accessInstructions: expect.any(Object),
            landmarkNearby: expect.any(Object),
            customerNotified: expect.any(Object),
            notificationMethod: expect.any(Object),
            customerResponse: expect.any(Object),
            languageUsed: expect.any(Object),
            communicationBarrier: expect.any(Object),
            packageCondition: expect.any(Object),
            packageTampered: expect.any(Object),
            tamperingDetails: expect.any(Object),
            weightVerified: expect.any(Object),
            actualWeight: expect.any(Object),
            expectedWeight: expect.any(Object),
            weatherCondition: expect.any(Object),
            trafficCondition: expect.any(Object),
            holidayOrEvent: expect.any(Object),
            areaRestrictions: expect.any(Object),
            externalFactors: expect.any(Object),
            attemptDuration: expect.any(Object),
            travelTimeToLocation: expect.any(Object),
            waitingTime: expect.any(Object),
            returnJourneyTime: expect.any(Object),
            fuelCost: expect.any(Object),
            attemptCost: expect.any(Object),
            supervisorVerified: expect.any(Object),
            supervisorComments: expect.any(Object),
            customerSatisfactionRating: expect.any(Object),
            agentPerformanceRating: expect.any(Object),
            qualityScore: expect.any(Object),
            followUpRequired: expect.any(Object),
            followUpDate: expect.any(Object),
            followUpAssignedTo: expect.any(Object),
            escalationLevel: expect.any(Object),
            managerNotified: expect.any(Object),
            appVersion: expect.any(Object),
            deviceInfo: expect.any(Object),
            internetConnectivity: expect.any(Object),
            gpsAccuracy: expect.any(Object),
            batteryLevel: expect.any(Object),
            dataSync: expect.any(Object),
            attemptStartTime: expect.any(Object),
            attemptEndTime: expect.any(Object),
            createdAt: expect.any(Object),
            updatedAt: expect.any(Object),
            ipAddress: expect.any(Object),
            locationTracked: expect.any(Object),
            complianceChecked: expect.any(Object),
            agentNotes: expect.any(Object),
            customerComments: expect.any(Object),
            internalNotes: expect.any(Object),
            attachments: expect.any(Object),
            audioRecording: expect.any(Object),
            videoRecording: expect.any(Object),
            deliveryAgent: expect.any(Object),
            pincode: expect.any(Object),
            createdBy: expect.any(Object),
            modifiedBy: expect.any(Object),
            order: expect.any(Object),
            shipment: expect.any(Object),
          })
        );
      });

      it('passing IDeliveryAttempt should create a new form with FormGroup', () => {
        const formGroup = service.createDeliveryAttemptFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            attemptNumber: expect.any(Object),
            attemptDate: expect.any(Object),
            attemptTime: expect.any(Object),
            status: expect.any(Object),
            deliveryAgent: expect.any(Object),
            agentPhone: expect.any(Object),
            vehicleNumber: expect.any(Object),
            attemptLocation: expect.any(Object),
            gpsCoordinates: expect.any(Object),
            failureReason: expect.any(Object),
            failureDescription: expect.any(Object),
            customerAvailable: expect.any(Object),
            customerContactAttempts: expect.any(Object),
            alternatePersonReceived: expect.any(Object),
            alternatePersonName: expect.any(Object),
            alternatePersonRelation: expect.any(Object),
            alternatePersonId: expect.any(Object),
            deliveryProofType: expect.any(Object),
            signatureImage: expect.any(Object),
            deliveryPhoto: expect.any(Object),
            otpVerified: expect.any(Object),
            idVerificationDone: expect.any(Object),
            verificationDetails: expect.any(Object),
            isRescheduled: expect.any(Object),
            nextAttemptDate: expect.any(Object),
            nextAttemptTimeSlot: expect.any(Object),
            rescheduleReason: expect.any(Object),
            customerRequestedReschedule: expect.any(Object),
            maxAttemptsReached: expect.any(Object),
            addressAccessible: expect.any(Object),
            buildingType: expect.any(Object),
            floorNumber: expect.any(Object),
            hasElevator: expect.any(Object),
            securityAvailable: expect.any(Object),
            accessInstructions: expect.any(Object),
            landmarkNearby: expect.any(Object),
            customerNotified: expect.any(Object),
            notificationMethod: expect.any(Object),
            customerResponse: expect.any(Object),
            languageUsed: expect.any(Object),
            communicationBarrier: expect.any(Object),
            packageCondition: expect.any(Object),
            packageTampered: expect.any(Object),
            tamperingDetails: expect.any(Object),
            weightVerified: expect.any(Object),
            actualWeight: expect.any(Object),
            expectedWeight: expect.any(Object),
            weatherCondition: expect.any(Object),
            trafficCondition: expect.any(Object),
            holidayOrEvent: expect.any(Object),
            areaRestrictions: expect.any(Object),
            externalFactors: expect.any(Object),
            attemptDuration: expect.any(Object),
            travelTimeToLocation: expect.any(Object),
            waitingTime: expect.any(Object),
            returnJourneyTime: expect.any(Object),
            fuelCost: expect.any(Object),
            attemptCost: expect.any(Object),
            supervisorVerified: expect.any(Object),
            supervisorComments: expect.any(Object),
            customerSatisfactionRating: expect.any(Object),
            agentPerformanceRating: expect.any(Object),
            qualityScore: expect.any(Object),
            followUpRequired: expect.any(Object),
            followUpDate: expect.any(Object),
            followUpAssignedTo: expect.any(Object),
            escalationLevel: expect.any(Object),
            managerNotified: expect.any(Object),
            appVersion: expect.any(Object),
            deviceInfo: expect.any(Object),
            internetConnectivity: expect.any(Object),
            gpsAccuracy: expect.any(Object),
            batteryLevel: expect.any(Object),
            dataSync: expect.any(Object),
            attemptStartTime: expect.any(Object),
            attemptEndTime: expect.any(Object),
            createdAt: expect.any(Object),
            updatedAt: expect.any(Object),
            ipAddress: expect.any(Object),
            locationTracked: expect.any(Object),
            complianceChecked: expect.any(Object),
            agentNotes: expect.any(Object),
            customerComments: expect.any(Object),
            internalNotes: expect.any(Object),
            attachments: expect.any(Object),
            audioRecording: expect.any(Object),
            videoRecording: expect.any(Object),
            deliveryAgent: expect.any(Object),
            pincode: expect.any(Object),
            createdBy: expect.any(Object),
            modifiedBy: expect.any(Object),
            order: expect.any(Object),
            shipment: expect.any(Object),
          })
        );
      });
    });

    describe('getDeliveryAttempt', () => {
      it('should return NewDeliveryAttempt for default DeliveryAttempt initial value', () => {
        // eslint-disable-next-line @typescript-eslint/no-unused-vars
        const formGroup = service.createDeliveryAttemptFormGroup(sampleWithNewData);

        const deliveryAttempt = service.getDeliveryAttempt(formGroup) as any;

        expect(deliveryAttempt).toMatchObject(sampleWithNewData);
      });

      it('should return NewDeliveryAttempt for empty DeliveryAttempt initial value', () => {
        const formGroup = service.createDeliveryAttemptFormGroup();

        const deliveryAttempt = service.getDeliveryAttempt(formGroup) as any;

        expect(deliveryAttempt).toMatchObject({});
      });

      it('should return IDeliveryAttempt', () => {
        const formGroup = service.createDeliveryAttemptFormGroup(sampleWithRequiredData);

        const deliveryAttempt = service.getDeliveryAttempt(formGroup) as any;

        expect(deliveryAttempt).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing IDeliveryAttempt should not enable id FormControl', () => {
        const formGroup = service.createDeliveryAttemptFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewDeliveryAttempt should disable id FormControl', () => {
        const formGroup = service.createDeliveryAttemptFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
