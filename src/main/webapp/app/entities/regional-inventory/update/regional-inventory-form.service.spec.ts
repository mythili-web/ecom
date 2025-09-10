import { TestBed } from '@angular/core/testing';

import { sampleWithRequiredData, sampleWithNewData } from '../regional-inventory.test-samples';

import { RegionalInventoryFormService } from './regional-inventory-form.service';

describe('RegionalInventory Form Service', () => {
  let service: RegionalInventoryFormService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(RegionalInventoryFormService);
  });

  describe('Service methods', () => {
    describe('createRegionalInventoryFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createRegionalInventoryFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            sku: expect.any(Object),
            quantity: expect.any(Object),
            reservedQuantity: expect.any(Object),
            availableQuantity: expect.any(Object),
            inTransitQuantity: expect.any(Object),
            reorderLevel: expect.any(Object),
            maxStockLevel: expect.any(Object),
            safetyStock: expect.any(Object),
            leadTime: expect.any(Object),
            lastRestockedAt: expect.any(Object),
            lastSoldAt: expect.any(Object),
            warehouseCode: expect.any(Object),
            binLocation: expect.any(Object),
            batchNumber: expect.any(Object),
            expiryDate: expect.any(Object),
            costPrice: expect.any(Object),
            supplierLeadTime: expect.any(Object),
            isActive: expect.any(Object),
            variant: expect.any(Object),
            product: expect.any(Object),
            state: expect.any(Object),
            city: expect.any(Object),
          })
        );
      });

      it('passing IRegionalInventory should create a new form with FormGroup', () => {
        const formGroup = service.createRegionalInventoryFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            sku: expect.any(Object),
            quantity: expect.any(Object),
            reservedQuantity: expect.any(Object),
            availableQuantity: expect.any(Object),
            inTransitQuantity: expect.any(Object),
            reorderLevel: expect.any(Object),
            maxStockLevel: expect.any(Object),
            safetyStock: expect.any(Object),
            leadTime: expect.any(Object),
            lastRestockedAt: expect.any(Object),
            lastSoldAt: expect.any(Object),
            warehouseCode: expect.any(Object),
            binLocation: expect.any(Object),
            batchNumber: expect.any(Object),
            expiryDate: expect.any(Object),
            costPrice: expect.any(Object),
            supplierLeadTime: expect.any(Object),
            isActive: expect.any(Object),
            variant: expect.any(Object),
            product: expect.any(Object),
            state: expect.any(Object),
            city: expect.any(Object),
          })
        );
      });
    });

    describe('getRegionalInventory', () => {
      it('should return NewRegionalInventory for default RegionalInventory initial value', () => {
        // eslint-disable-next-line @typescript-eslint/no-unused-vars
        const formGroup = service.createRegionalInventoryFormGroup(sampleWithNewData);

        const regionalInventory = service.getRegionalInventory(formGroup) as any;

        expect(regionalInventory).toMatchObject(sampleWithNewData);
      });

      it('should return NewRegionalInventory for empty RegionalInventory initial value', () => {
        const formGroup = service.createRegionalInventoryFormGroup();

        const regionalInventory = service.getRegionalInventory(formGroup) as any;

        expect(regionalInventory).toMatchObject({});
      });

      it('should return IRegionalInventory', () => {
        const formGroup = service.createRegionalInventoryFormGroup(sampleWithRequiredData);

        const regionalInventory = service.getRegionalInventory(formGroup) as any;

        expect(regionalInventory).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing IRegionalInventory should not enable id FormControl', () => {
        const formGroup = service.createRegionalInventoryFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewRegionalInventory should disable id FormControl', () => {
        const formGroup = service.createRegionalInventoryFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
