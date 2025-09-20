import { Injectable } from '@angular/core';
import { FormGroup, FormControl, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';
import { DATE_TIME_FORMAT } from 'app/config/input.constants';
import { IStockMovement, NewStockMovement } from '../stock-movement.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IStockMovement for edit and NewStockMovementFormGroupInput for create.
 */
type StockMovementFormGroupInput = IStockMovement | PartialWithRequiredKeyOf<NewStockMovement>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends IStockMovement | NewStockMovement> = Omit<T, 'movementDate' | 'createdDate' | 'modifiedDate'> & {
  movementDate?: string | null;
  createdDate?: string | null;
  modifiedDate?: string | null;
};

type StockMovementFormRawValue = FormValueOf<IStockMovement>;

type NewStockMovementFormRawValue = FormValueOf<NewStockMovement>;

type StockMovementFormDefaults = Pick<NewStockMovement, 'id' | 'movementDate' | 'createdDate' | 'modifiedDate'>;

type StockMovementFormGroupContent = {
  id: FormControl<StockMovementFormRawValue['id'] | NewStockMovement['id']>;
  movementType: FormControl<StockMovementFormRawValue['movementType']>;
  quantity: FormControl<StockMovementFormRawValue['quantity']>;
  previousStock: FormControl<StockMovementFormRawValue['previousStock']>;
  currentStock: FormControl<StockMovementFormRawValue['currentStock']>;
  reason: FormControl<StockMovementFormRawValue['reason']>;
  referenceNumber: FormControl<StockMovementFormRawValue['referenceNumber']>;
  movementDate: FormControl<StockMovementFormRawValue['movementDate']>;
  notes: FormControl<StockMovementFormRawValue['notes']>;
  createdDate: FormControl<StockMovementFormRawValue['createdDate']>;
  modifiedDate: FormControl<StockMovementFormRawValue['modifiedDate']>;
  createdBy: FormControl<StockMovementFormRawValue['createdBy']>;
  modifiedBy: FormControl<StockMovementFormRawValue['modifiedBy']>;
  regionalInventory: FormControl<StockMovementFormRawValue['regionalInventory']>;
};

export type StockMovementFormGroup = FormGroup<StockMovementFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class StockMovementFormService {
  createStockMovementFormGroup(stockMovement: StockMovementFormGroupInput = { id: null }): StockMovementFormGroup {
    const stockMovementRawValue = this.convertStockMovementToStockMovementRawValue({
      ...this.getFormDefaults(),
      ...stockMovement,
    });
    return new FormGroup<StockMovementFormGroupContent>({
      id: new FormControl(
        { value: stockMovementRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        }
      ),
      movementType: new FormControl(stockMovementRawValue.movementType, {
        validators: [Validators.required],
      }),
      quantity: new FormControl(stockMovementRawValue.quantity, {
        validators: [Validators.required],
      }),
      previousStock: new FormControl(stockMovementRawValue.previousStock),
      currentStock: new FormControl(stockMovementRawValue.currentStock),
      reason: new FormControl(stockMovementRawValue.reason, {
        validators: [Validators.maxLength(200)],
      }),
      referenceNumber: new FormControl(stockMovementRawValue.referenceNumber, {
        validators: [Validators.maxLength(100)],
      }),
      movementDate: new FormControl(stockMovementRawValue.movementDate, {
        validators: [Validators.required],
      }),
      notes: new FormControl(stockMovementRawValue.notes, {
        validators: [Validators.maxLength(500)],
      }),
      createdDate: new FormControl(stockMovementRawValue.createdDate, {
        validators: [Validators.required],
      }),
      modifiedDate: new FormControl(stockMovementRawValue.modifiedDate),
      createdBy: new FormControl(stockMovementRawValue.createdBy, {
        validators: [Validators.required],
      }),
      modifiedBy: new FormControl(stockMovementRawValue.modifiedBy),
      regionalInventory: new FormControl(stockMovementRawValue.regionalInventory),
    });
  }

  getStockMovement(form: StockMovementFormGroup): IStockMovement | NewStockMovement {
    return this.convertStockMovementRawValueToStockMovement(form.getRawValue() as StockMovementFormRawValue | NewStockMovementFormRawValue);
  }

  resetForm(form: StockMovementFormGroup, stockMovement: StockMovementFormGroupInput): void {
    const stockMovementRawValue = this.convertStockMovementToStockMovementRawValue({ ...this.getFormDefaults(), ...stockMovement });
    form.reset(
      {
        ...stockMovementRawValue,
        id: { value: stockMovementRawValue.id, disabled: true },
      } as any /* cast to workaround https://github.com/angular/angular/issues/46458 */
    );
  }

  private getFormDefaults(): StockMovementFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      movementDate: currentTime,
      createdDate: currentTime,
      modifiedDate: currentTime,
    };
  }

  private convertStockMovementRawValueToStockMovement(
    rawStockMovement: StockMovementFormRawValue | NewStockMovementFormRawValue
  ): IStockMovement | NewStockMovement {
    return {
      ...rawStockMovement,
      movementDate: dayjs(rawStockMovement.movementDate, DATE_TIME_FORMAT),
      createdDate: dayjs(rawStockMovement.createdDate, DATE_TIME_FORMAT),
      modifiedDate: dayjs(rawStockMovement.modifiedDate, DATE_TIME_FORMAT),
    };
  }

  private convertStockMovementToStockMovementRawValue(
    stockMovement: IStockMovement | (Partial<NewStockMovement> & StockMovementFormDefaults)
  ): StockMovementFormRawValue | PartialWithRequiredKeyOf<NewStockMovementFormRawValue> {
    return {
      ...stockMovement,
      movementDate: stockMovement.movementDate ? stockMovement.movementDate.format(DATE_TIME_FORMAT) : undefined,
      createdDate: stockMovement.createdDate ? stockMovement.createdDate.format(DATE_TIME_FORMAT) : undefined,
      modifiedDate: stockMovement.modifiedDate ? stockMovement.modifiedDate.format(DATE_TIME_FORMAT) : undefined,
    };
  }
}
