import { TestBed } from '@angular/core/testing';

import { sampleWithRequiredData, sampleWithNewData } from '../shipment.test-samples';

import { ShipmentFormService } from './shipment-form.service';

describe('Shipment Form Service', () => {
  let service: ShipmentFormService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(ShipmentFormService);
  });

  describe('Service methods', () => {
    describe('createShipmentFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createShipmentFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            trackingNumber: expect.any(Object),
            carrier: expect.any(Object),
            carrierService: expect.any(Object),
            status: expect.any(Object),
            shippedDate: expect.any(Object),
            estimatedDeliveryDate: expect.any(Object),
            actualDeliveryDate: expect.any(Object),
            weight: expect.any(Object),
            dimensions: expect.any(Object),
            packageCount: expect.any(Object),
            shippingCost: expect.any(Object),
            insuranceValue: expect.any(Object),
            codAmount: expect.any(Object),
            deliveryInstructions: expect.any(Object),
            pickupLocation: expect.any(Object),
            deliveryLocation: expect.any(Object),
            deliveredTo: expect.any(Object),
            deliverySignature: expect.any(Object),
            failureReason: expect.any(Object),
            returnToSender: expect.any(Object),
            notes: expect.any(Object),
            createdAt: expect.any(Object),
            updatedAt: expect.any(Object),
            shippingMethod: expect.any(Object),
            order: expect.any(Object),
          })
        );
      });

      it('passing IShipment should create a new form with FormGroup', () => {
        const formGroup = service.createShipmentFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            trackingNumber: expect.any(Object),
            carrier: expect.any(Object),
            carrierService: expect.any(Object),
            status: expect.any(Object),
            shippedDate: expect.any(Object),
            estimatedDeliveryDate: expect.any(Object),
            actualDeliveryDate: expect.any(Object),
            weight: expect.any(Object),
            dimensions: expect.any(Object),
            packageCount: expect.any(Object),
            shippingCost: expect.any(Object),
            insuranceValue: expect.any(Object),
            codAmount: expect.any(Object),
            deliveryInstructions: expect.any(Object),
            pickupLocation: expect.any(Object),
            deliveryLocation: expect.any(Object),
            deliveredTo: expect.any(Object),
            deliverySignature: expect.any(Object),
            failureReason: expect.any(Object),
            returnToSender: expect.any(Object),
            notes: expect.any(Object),
            createdAt: expect.any(Object),
            updatedAt: expect.any(Object),
            shippingMethod: expect.any(Object),
            order: expect.any(Object),
          })
        );
      });
    });

    describe('getShipment', () => {
      it('should return NewShipment for default Shipment initial value', () => {
        // eslint-disable-next-line @typescript-eslint/no-unused-vars
        const formGroup = service.createShipmentFormGroup(sampleWithNewData);

        const shipment = service.getShipment(formGroup) as any;

        expect(shipment).toMatchObject(sampleWithNewData);
      });

      it('should return NewShipment for empty Shipment initial value', () => {
        const formGroup = service.createShipmentFormGroup();

        const shipment = service.getShipment(formGroup) as any;

        expect(shipment).toMatchObject({});
      });

      it('should return IShipment', () => {
        const formGroup = service.createShipmentFormGroup(sampleWithRequiredData);

        const shipment = service.getShipment(formGroup) as any;

        expect(shipment).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing IShipment should not enable id FormControl', () => {
        const formGroup = service.createShipmentFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewShipment should disable id FormControl', () => {
        const formGroup = service.createShipmentFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
