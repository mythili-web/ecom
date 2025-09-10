import { Component, OnInit } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRoute } from '@angular/router';
import { Observable } from 'rxjs';
import { finalize, map } from 'rxjs/operators';

import { ShippingMethodFormService, ShippingMethodFormGroup } from './shipping-method-form.service';
import { IShippingMethod } from '../shipping-method.model';
import { ShippingMethodService } from '../service/shipping-method.service';
import { ICountry } from 'app/entities/country/country.model';
import { CountryService } from 'app/entities/country/service/country.service';
import { ServiceLevel } from 'app/entities/enumerations/service-level.model';

@Component({
  selector: 'sys-shipping-method-update',
  templateUrl: './shipping-method-update.component.html',
})
export class ShippingMethodUpdateComponent implements OnInit {
  isSaving = false;
  shippingMethod: IShippingMethod | null = null;
  serviceLevelValues = Object.keys(ServiceLevel);

  countriesSharedCollection: ICountry[] = [];

  editForm: ShippingMethodFormGroup = this.shippingMethodFormService.createShippingMethodFormGroup();

  constructor(
    protected shippingMethodService: ShippingMethodService,
    protected shippingMethodFormService: ShippingMethodFormService,
    protected countryService: CountryService,
    protected activatedRoute: ActivatedRoute
  ) {}

  compareCountry = (o1: ICountry | null, o2: ICountry | null): boolean => this.countryService.compareCountry(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ shippingMethod }) => {
      this.shippingMethod = shippingMethod;
      if (shippingMethod) {
        this.updateForm(shippingMethod);
      }

      this.loadRelationshipsOptions();
    });
  }

  previousState(): void {
    window.history.back();
  }

  save(): void {
    this.isSaving = true;
    const shippingMethod = this.shippingMethodFormService.getShippingMethod(this.editForm);
    if (shippingMethod.id !== null) {
      this.subscribeToSaveResponse(this.shippingMethodService.update(shippingMethod));
    } else {
      this.subscribeToSaveResponse(this.shippingMethodService.create(shippingMethod));
    }
  }

  protected subscribeToSaveResponse(result: Observable<HttpResponse<IShippingMethod>>): void {
    result.pipe(finalize(() => this.onSaveFinalize())).subscribe({
      next: () => this.onSaveSuccess(),
      error: () => this.onSaveError(),
    });
  }

  protected onSaveSuccess(): void {
    this.previousState();
  }

  protected onSaveError(): void {
    // Api for inheritance.
  }

  protected onSaveFinalize(): void {
    this.isSaving = false;
  }

  protected updateForm(shippingMethod: IShippingMethod): void {
    this.shippingMethod = shippingMethod;
    this.shippingMethodFormService.resetForm(this.editForm, shippingMethod);

    this.countriesSharedCollection = this.countryService.addCountryToCollectionIfMissing<ICountry>(
      this.countriesSharedCollection,
      shippingMethod.country
    );
  }

  protected loadRelationshipsOptions(): void {
    this.countryService
      .query()
      .pipe(map((res: HttpResponse<ICountry[]>) => res.body ?? []))
      .pipe(
        map((countries: ICountry[]) =>
          this.countryService.addCountryToCollectionIfMissing<ICountry>(countries, this.shippingMethod?.country)
        )
      )
      .subscribe((countries: ICountry[]) => (this.countriesSharedCollection = countries));
  }
}
