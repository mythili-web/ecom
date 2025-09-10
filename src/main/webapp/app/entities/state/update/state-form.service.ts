import { Injectable } from '@angular/core';
import { FormGroup, FormControl, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';
import { DATE_TIME_FORMAT } from 'app/config/input.constants';
import { IState, NewState } from '../state.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IState for edit and NewStateFormGroupInput for create.
 */
type StateFormGroupInput = IState | PartialWithRequiredKeyOf<NewState>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends IState | NewState> = Omit<T, 'createdDate' | 'modifiedDate'> & {
  createdDate?: string | null;
  modifiedDate?: string | null;
};

type StateFormRawValue = FormValueOf<IState>;

type NewStateFormRawValue = FormValueOf<NewState>;

type StateFormDefaults = Pick<NewState, 'id' | 'isActive' | 'createdDate' | 'modifiedDate'>;

type StateFormGroupContent = {
  id: FormControl<StateFormRawValue['id'] | NewState['id']>;
  name: FormControl<StateFormRawValue['name']>;
  code: FormControl<StateFormRawValue['code']>;
  isActive: FormControl<StateFormRawValue['isActive']>;
  createdDate: FormControl<StateFormRawValue['createdDate']>;
  modifiedDate: FormControl<StateFormRawValue['modifiedDate']>;
  createdBy: FormControl<StateFormRawValue['createdBy']>;
  modifiedBy: FormControl<StateFormRawValue['modifiedBy']>;
  country: FormControl<StateFormRawValue['country']>;
};

export type StateFormGroup = FormGroup<StateFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class StateFormService {
  createStateFormGroup(state: StateFormGroupInput = { id: null }): StateFormGroup {
    const stateRawValue = this.convertStateToStateRawValue({
      ...this.getFormDefaults(),
      ...state,
    });
    return new FormGroup<StateFormGroupContent>({
      id: new FormControl(
        { value: stateRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        }
      ),
      name: new FormControl(stateRawValue.name, {
        validators: [Validators.required, Validators.maxLength(100)],
      }),
      code: new FormControl(stateRawValue.code, {
        validators: [Validators.required, Validators.maxLength(10)],
      }),
      isActive: new FormControl(stateRawValue.isActive, {
        validators: [Validators.required],
      }),
      createdDate: new FormControl(stateRawValue.createdDate, {
        validators: [Validators.required],
      }),
      modifiedDate: new FormControl(stateRawValue.modifiedDate),
      createdBy: new FormControl(stateRawValue.createdBy, {
        validators: [Validators.required],
      }),
      modifiedBy: new FormControl(stateRawValue.modifiedBy),
      country: new FormControl(stateRawValue.country),
    });
  }

  getState(form: StateFormGroup): IState | NewState {
    return this.convertStateRawValueToState(form.getRawValue() as StateFormRawValue | NewStateFormRawValue);
  }

  resetForm(form: StateFormGroup, state: StateFormGroupInput): void {
    const stateRawValue = this.convertStateToStateRawValue({ ...this.getFormDefaults(), ...state });
    form.reset(
      {
        ...stateRawValue,
        id: { value: stateRawValue.id, disabled: true },
      } as any /* cast to workaround https://github.com/angular/angular/issues/46458 */
    );
  }

  private getFormDefaults(): StateFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      isActive: false,
      createdDate: currentTime,
      modifiedDate: currentTime,
    };
  }

  private convertStateRawValueToState(rawState: StateFormRawValue | NewStateFormRawValue): IState | NewState {
    return {
      ...rawState,
      createdDate: dayjs(rawState.createdDate, DATE_TIME_FORMAT),
      modifiedDate: dayjs(rawState.modifiedDate, DATE_TIME_FORMAT),
    };
  }

  private convertStateToStateRawValue(
    state: IState | (Partial<NewState> & StateFormDefaults)
  ): StateFormRawValue | PartialWithRequiredKeyOf<NewStateFormRawValue> {
    return {
      ...state,
      createdDate: state.createdDate ? state.createdDate.format(DATE_TIME_FORMAT) : undefined,
      modifiedDate: state.modifiedDate ? state.modifiedDate.format(DATE_TIME_FORMAT) : undefined,
    };
  }
}
