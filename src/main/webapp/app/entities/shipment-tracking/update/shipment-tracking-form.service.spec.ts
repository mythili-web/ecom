import { TestBed } from '@angular/core/testing';

import { sampleWithRequiredData, sampleWithNewData } from '../shipment-tracking.test-samples';

import { ShipmentTrackingFormService } from './shipment-tracking-form.service';

describe('ShipmentTracking Form Service', () => {
  let service: ShipmentTrackingFormService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(ShipmentTrackingFormService);
  });

  describe('Service methods', () => {
    describe('createShipmentTrackingFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createShipmentTrackingFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            status: expect.any(Object),
            location: expect.any(Object),
            timestamp: expect.any(Object),
            description: expect.any(Object),
            isPublic: expect.any(Object),
            carrierCode: expect.any(Object),
            facilityName: expect.any(Object),
            nextExpectedUpdate: expect.any(Object),
            deliveryException: expect.any(Object),
            exceptionReason: expect.any(Object),
            city: expect.any(Object),
            state: expect.any(Object),
            country: expect.any(Object),
            shipment: expect.any(Object),
          })
        );
      });

      it('passing IShipmentTracking should create a new form with FormGroup', () => {
        const formGroup = service.createShipmentTrackingFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            status: expect.any(Object),
            location: expect.any(Object),
            timestamp: expect.any(Object),
            description: expect.any(Object),
            isPublic: expect.any(Object),
            carrierCode: expect.any(Object),
            facilityName: expect.any(Object),
            nextExpectedUpdate: expect.any(Object),
            deliveryException: expect.any(Object),
            exceptionReason: expect.any(Object),
            city: expect.any(Object),
            state: expect.any(Object),
            country: expect.any(Object),
            shipment: expect.any(Object),
          })
        );
      });
    });

    describe('getShipmentTracking', () => {
      it('should return NewShipmentTracking for default ShipmentTracking initial value', () => {
        // eslint-disable-next-line @typescript-eslint/no-unused-vars
        const formGroup = service.createShipmentTrackingFormGroup(sampleWithNewData);

        const shipmentTracking = service.getShipmentTracking(formGroup) as any;

        expect(shipmentTracking).toMatchObject(sampleWithNewData);
      });

      it('should return NewShipmentTracking for empty ShipmentTracking initial value', () => {
        const formGroup = service.createShipmentTrackingFormGroup();

        const shipmentTracking = service.getShipmentTracking(formGroup) as any;

        expect(shipmentTracking).toMatchObject({});
      });

      it('should return IShipmentTracking', () => {
        const formGroup = service.createShipmentTrackingFormGroup(sampleWithRequiredData);

        const shipmentTracking = service.getShipmentTracking(formGroup) as any;

        expect(shipmentTracking).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing IShipmentTracking should not enable id FormControl', () => {
        const formGroup = service.createShipmentTrackingFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewShipmentTracking should disable id FormControl', () => {
        const formGroup = service.createShipmentTrackingFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
