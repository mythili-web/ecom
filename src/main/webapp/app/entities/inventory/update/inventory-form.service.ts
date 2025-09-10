import { Injectable } from '@angular/core';
import { FormGroup, FormControl, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';
import { DATE_TIME_FORMAT } from 'app/config/input.constants';
import { IInventory, NewInventory } from '../inventory.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IInventory for edit and NewInventoryFormGroupInput for create.
 */
type InventoryFormGroupInput = IInventory | PartialWithRequiredKeyOf<NewInventory>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends IInventory | NewInventory> = Omit<T, 'lastRestockedAt' | 'lastSoldAt' | 'createdDate' | 'modifiedDate'> & {
  lastRestockedAt?: string | null;
  lastSoldAt?: string | null;
  createdDate?: string | null;
  modifiedDate?: string | null;
};

type InventoryFormRawValue = FormValueOf<IInventory>;

type NewInventoryFormRawValue = FormValueOf<NewInventory>;

type InventoryFormDefaults = Pick<NewInventory, 'id' | 'lastRestockedAt' | 'lastSoldAt' | 'createdDate' | 'modifiedDate'>;

type InventoryFormGroupContent = {
  id: FormControl<InventoryFormRawValue['id'] | NewInventory['id']>;
  sku: FormControl<InventoryFormRawValue['sku']>;
  quantity: FormControl<InventoryFormRawValue['quantity']>;
  reservedQuantity: FormControl<InventoryFormRawValue['reservedQuantity']>;
  availableQuantity: FormControl<InventoryFormRawValue['availableQuantity']>;
  reorderLevel: FormControl<InventoryFormRawValue['reorderLevel']>;
  maxStockLevel: FormControl<InventoryFormRawValue['maxStockLevel']>;
  lastRestockedAt: FormControl<InventoryFormRawValue['lastRestockedAt']>;
  lastSoldAt: FormControl<InventoryFormRawValue['lastSoldAt']>;
  location: FormControl<InventoryFormRawValue['location']>;
  batchNumber: FormControl<InventoryFormRawValue['batchNumber']>;
  expiryDate: FormControl<InventoryFormRawValue['expiryDate']>;
  costPrice: FormControl<InventoryFormRawValue['costPrice']>;
  createdDate: FormControl<InventoryFormRawValue['createdDate']>;
  modifiedDate: FormControl<InventoryFormRawValue['modifiedDate']>;
  createdBy: FormControl<InventoryFormRawValue['createdBy']>;
  modifiedBy: FormControl<InventoryFormRawValue['modifiedBy']>;
  product: FormControl<InventoryFormRawValue['product']>;
};

export type InventoryFormGroup = FormGroup<InventoryFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class InventoryFormService {
  createInventoryFormGroup(inventory: InventoryFormGroupInput = { id: null }): InventoryFormGroup {
    const inventoryRawValue = this.convertInventoryToInventoryRawValue({
      ...this.getFormDefaults(),
      ...inventory,
    });
    return new FormGroup<InventoryFormGroupContent>({
      id: new FormControl(
        { value: inventoryRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        }
      ),
      sku: new FormControl(inventoryRawValue.sku, {
        validators: [Validators.required, Validators.maxLength(50)],
      }),
      quantity: new FormControl(inventoryRawValue.quantity, {
        validators: [Validators.required, Validators.min(0)],
      }),
      reservedQuantity: new FormControl(inventoryRawValue.reservedQuantity, {
        validators: [Validators.min(0)],
      }),
      availableQuantity: new FormControl(inventoryRawValue.availableQuantity, {
        validators: [Validators.min(0)],
      }),
      reorderLevel: new FormControl(inventoryRawValue.reorderLevel, {
        validators: [Validators.min(0)],
      }),
      maxStockLevel: new FormControl(inventoryRawValue.maxStockLevel),
      lastRestockedAt: new FormControl(inventoryRawValue.lastRestockedAt),
      lastSoldAt: new FormControl(inventoryRawValue.lastSoldAt),
      location: new FormControl(inventoryRawValue.location, {
        validators: [Validators.maxLength(100)],
      }),
      batchNumber: new FormControl(inventoryRawValue.batchNumber, {
        validators: [Validators.maxLength(50)],
      }),
      expiryDate: new FormControl(inventoryRawValue.expiryDate),
      costPrice: new FormControl(inventoryRawValue.costPrice, {
        validators: [Validators.min(0)],
      }),
      createdDate: new FormControl(inventoryRawValue.createdDate, {
        validators: [Validators.required],
      }),
      modifiedDate: new FormControl(inventoryRawValue.modifiedDate),
      createdBy: new FormControl(inventoryRawValue.createdBy, {
        validators: [Validators.required],
      }),
      modifiedBy: new FormControl(inventoryRawValue.modifiedBy),
      product: new FormControl(inventoryRawValue.product),
    });
  }

  getInventory(form: InventoryFormGroup): IInventory | NewInventory {
    return this.convertInventoryRawValueToInventory(form.getRawValue() as InventoryFormRawValue | NewInventoryFormRawValue);
  }

  resetForm(form: InventoryFormGroup, inventory: InventoryFormGroupInput): void {
    const inventoryRawValue = this.convertInventoryToInventoryRawValue({ ...this.getFormDefaults(), ...inventory });
    form.reset(
      {
        ...inventoryRawValue,
        id: { value: inventoryRawValue.id, disabled: true },
      } as any /* cast to workaround https://github.com/angular/angular/issues/46458 */
    );
  }

  private getFormDefaults(): InventoryFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      lastRestockedAt: currentTime,
      lastSoldAt: currentTime,
      createdDate: currentTime,
      modifiedDate: currentTime,
    };
  }

  private convertInventoryRawValueToInventory(rawInventory: InventoryFormRawValue | NewInventoryFormRawValue): IInventory | NewInventory {
    return {
      ...rawInventory,
      lastRestockedAt: dayjs(rawInventory.lastRestockedAt, DATE_TIME_FORMAT),
      lastSoldAt: dayjs(rawInventory.lastSoldAt, DATE_TIME_FORMAT),
      createdDate: dayjs(rawInventory.createdDate, DATE_TIME_FORMAT),
      modifiedDate: dayjs(rawInventory.modifiedDate, DATE_TIME_FORMAT),
    };
  }

  private convertInventoryToInventoryRawValue(
    inventory: IInventory | (Partial<NewInventory> & InventoryFormDefaults)
  ): InventoryFormRawValue | PartialWithRequiredKeyOf<NewInventoryFormRawValue> {
    return {
      ...inventory,
      lastRestockedAt: inventory.lastRestockedAt ? inventory.lastRestockedAt.format(DATE_TIME_FORMAT) : undefined,
      lastSoldAt: inventory.lastSoldAt ? inventory.lastSoldAt.format(DATE_TIME_FORMAT) : undefined,
      createdDate: inventory.createdDate ? inventory.createdDate.format(DATE_TIME_FORMAT) : undefined,
      modifiedDate: inventory.modifiedDate ? inventory.modifiedDate.format(DATE_TIME_FORMAT) : undefined,
    };
  }
}
