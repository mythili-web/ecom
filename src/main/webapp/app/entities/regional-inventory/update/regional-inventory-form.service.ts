import { Injectable } from '@angular/core';
import { FormGroup, FormControl, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';
import { DATE_TIME_FORMAT } from 'app/config/input.constants';
import { IRegionalInventory, NewRegionalInventory } from '../regional-inventory.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IRegionalInventory for edit and NewRegionalInventoryFormGroupInput for create.
 */
type RegionalInventoryFormGroupInput = IRegionalInventory | PartialWithRequiredKeyOf<NewRegionalInventory>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends IRegionalInventory | NewRegionalInventory> = Omit<T, 'lastRestockedAt' | 'lastSoldAt'> & {
  lastRestockedAt?: string | null;
  lastSoldAt?: string | null;
};

type RegionalInventoryFormRawValue = FormValueOf<IRegionalInventory>;

type NewRegionalInventoryFormRawValue = FormValueOf<NewRegionalInventory>;

type RegionalInventoryFormDefaults = Pick<NewRegionalInventory, 'id' | 'lastRestockedAt' | 'lastSoldAt' | 'isActive'>;

type RegionalInventoryFormGroupContent = {
  id: FormControl<RegionalInventoryFormRawValue['id'] | NewRegionalInventory['id']>;
  sku: FormControl<RegionalInventoryFormRawValue['sku']>;
  quantity: FormControl<RegionalInventoryFormRawValue['quantity']>;
  reservedQuantity: FormControl<RegionalInventoryFormRawValue['reservedQuantity']>;
  availableQuantity: FormControl<RegionalInventoryFormRawValue['availableQuantity']>;
  inTransitQuantity: FormControl<RegionalInventoryFormRawValue['inTransitQuantity']>;
  reorderLevel: FormControl<RegionalInventoryFormRawValue['reorderLevel']>;
  maxStockLevel: FormControl<RegionalInventoryFormRawValue['maxStockLevel']>;
  safetyStock: FormControl<RegionalInventoryFormRawValue['safetyStock']>;
  leadTime: FormControl<RegionalInventoryFormRawValue['leadTime']>;
  lastRestockedAt: FormControl<RegionalInventoryFormRawValue['lastRestockedAt']>;
  lastSoldAt: FormControl<RegionalInventoryFormRawValue['lastSoldAt']>;
  warehouseCode: FormControl<RegionalInventoryFormRawValue['warehouseCode']>;
  binLocation: FormControl<RegionalInventoryFormRawValue['binLocation']>;
  batchNumber: FormControl<RegionalInventoryFormRawValue['batchNumber']>;
  expiryDate: FormControl<RegionalInventoryFormRawValue['expiryDate']>;
  costPrice: FormControl<RegionalInventoryFormRawValue['costPrice']>;
  supplierLeadTime: FormControl<RegionalInventoryFormRawValue['supplierLeadTime']>;
  isActive: FormControl<RegionalInventoryFormRawValue['isActive']>;
  variant: FormControl<RegionalInventoryFormRawValue['variant']>;
  product: FormControl<RegionalInventoryFormRawValue['product']>;
  state: FormControl<RegionalInventoryFormRawValue['state']>;
  city: FormControl<RegionalInventoryFormRawValue['city']>;
};

export type RegionalInventoryFormGroup = FormGroup<RegionalInventoryFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class RegionalInventoryFormService {
  createRegionalInventoryFormGroup(regionalInventory: RegionalInventoryFormGroupInput = { id: null }): RegionalInventoryFormGroup {
    const regionalInventoryRawValue = this.convertRegionalInventoryToRegionalInventoryRawValue({
      ...this.getFormDefaults(),
      ...regionalInventory,
    });
    return new FormGroup<RegionalInventoryFormGroupContent>({
      id: new FormControl(
        { value: regionalInventoryRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        }
      ),
      sku: new FormControl(regionalInventoryRawValue.sku, {
        validators: [Validators.required, Validators.maxLength(50)],
      }),
      quantity: new FormControl(regionalInventoryRawValue.quantity, {
        validators: [Validators.required, Validators.min(0)],
      }),
      reservedQuantity: new FormControl(regionalInventoryRawValue.reservedQuantity, {
        validators: [Validators.min(0)],
      }),
      availableQuantity: new FormControl(regionalInventoryRawValue.availableQuantity, {
        validators: [Validators.min(0)],
      }),
      inTransitQuantity: new FormControl(regionalInventoryRawValue.inTransitQuantity, {
        validators: [Validators.min(0)],
      }),
      reorderLevel: new FormControl(regionalInventoryRawValue.reorderLevel, {
        validators: [Validators.min(0)],
      }),
      maxStockLevel: new FormControl(regionalInventoryRawValue.maxStockLevel),
      safetyStock: new FormControl(regionalInventoryRawValue.safetyStock, {
        validators: [Validators.min(0)],
      }),
      leadTime: new FormControl(regionalInventoryRawValue.leadTime),
      lastRestockedAt: new FormControl(regionalInventoryRawValue.lastRestockedAt),
      lastSoldAt: new FormControl(regionalInventoryRawValue.lastSoldAt),
      warehouseCode: new FormControl(regionalInventoryRawValue.warehouseCode, {
        validators: [Validators.maxLength(20)],
      }),
      binLocation: new FormControl(regionalInventoryRawValue.binLocation, {
        validators: [Validators.maxLength(50)],
      }),
      batchNumber: new FormControl(regionalInventoryRawValue.batchNumber, {
        validators: [Validators.maxLength(50)],
      }),
      expiryDate: new FormControl(regionalInventoryRawValue.expiryDate),
      costPrice: new FormControl(regionalInventoryRawValue.costPrice, {
        validators: [Validators.min(0)],
      }),
      supplierLeadTime: new FormControl(regionalInventoryRawValue.supplierLeadTime),
      isActive: new FormControl(regionalInventoryRawValue.isActive, {
        validators: [Validators.required],
      }),
      variant: new FormControl(regionalInventoryRawValue.variant),
      product: new FormControl(regionalInventoryRawValue.product),
      state: new FormControl(regionalInventoryRawValue.state),
      city: new FormControl(regionalInventoryRawValue.city),
    });
  }

  getRegionalInventory(form: RegionalInventoryFormGroup): IRegionalInventory | NewRegionalInventory {
    return this.convertRegionalInventoryRawValueToRegionalInventory(
      form.getRawValue() as RegionalInventoryFormRawValue | NewRegionalInventoryFormRawValue
    );
  }

  resetForm(form: RegionalInventoryFormGroup, regionalInventory: RegionalInventoryFormGroupInput): void {
    const regionalInventoryRawValue = this.convertRegionalInventoryToRegionalInventoryRawValue({
      ...this.getFormDefaults(),
      ...regionalInventory,
    });
    form.reset(
      {
        ...regionalInventoryRawValue,
        id: { value: regionalInventoryRawValue.id, disabled: true },
      } as any /* cast to workaround https://github.com/angular/angular/issues/46458 */
    );
  }

  private getFormDefaults(): RegionalInventoryFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      lastRestockedAt: currentTime,
      lastSoldAt: currentTime,
      isActive: false,
    };
  }

  private convertRegionalInventoryRawValueToRegionalInventory(
    rawRegionalInventory: RegionalInventoryFormRawValue | NewRegionalInventoryFormRawValue
  ): IRegionalInventory | NewRegionalInventory {
    return {
      ...rawRegionalInventory,
      lastRestockedAt: dayjs(rawRegionalInventory.lastRestockedAt, DATE_TIME_FORMAT),
      lastSoldAt: dayjs(rawRegionalInventory.lastSoldAt, DATE_TIME_FORMAT),
    };
  }

  private convertRegionalInventoryToRegionalInventoryRawValue(
    regionalInventory: IRegionalInventory | (Partial<NewRegionalInventory> & RegionalInventoryFormDefaults)
  ): RegionalInventoryFormRawValue | PartialWithRequiredKeyOf<NewRegionalInventoryFormRawValue> {
    return {
      ...regionalInventory,
      lastRestockedAt: regionalInventory.lastRestockedAt ? regionalInventory.lastRestockedAt.format(DATE_TIME_FORMAT) : undefined,
      lastSoldAt: regionalInventory.lastSoldAt ? regionalInventory.lastSoldAt.format(DATE_TIME_FORMAT) : undefined,
    };
  }
}
