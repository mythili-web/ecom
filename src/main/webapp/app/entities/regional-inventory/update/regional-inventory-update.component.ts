import { Component, OnInit } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRoute } from '@angular/router';
import { Observable } from 'rxjs';
import { finalize, map } from 'rxjs/operators';

import { RegionalInventoryFormService, RegionalInventoryFormGroup } from './regional-inventory-form.service';
import { IRegionalInventory } from '../regional-inventory.model';
import { RegionalInventoryService } from '../service/regional-inventory.service';
import { IProductVariant } from 'app/entities/product-variant/product-variant.model';
import { ProductVariantService } from 'app/entities/product-variant/service/product-variant.service';
import { IProduct } from 'app/entities/product/product.model';
import { ProductService } from 'app/entities/product/service/product.service';
import { IState } from 'app/entities/state/state.model';
import { StateService } from 'app/entities/state/service/state.service';
import { ICity } from 'app/entities/city/city.model';
import { CityService } from 'app/entities/city/service/city.service';

@Component({
  selector: 'sys-regional-inventory-update',
  templateUrl: './regional-inventory-update.component.html',
})
export class RegionalInventoryUpdateComponent implements OnInit {
  isSaving = false;
  regionalInventory: IRegionalInventory | null = null;

  productVariantsSharedCollection: IProductVariant[] = [];
  productsSharedCollection: IProduct[] = [];
  statesSharedCollection: IState[] = [];
  citiesSharedCollection: ICity[] = [];

  editForm: RegionalInventoryFormGroup = this.regionalInventoryFormService.createRegionalInventoryFormGroup();

  constructor(
    protected regionalInventoryService: RegionalInventoryService,
    protected regionalInventoryFormService: RegionalInventoryFormService,
    protected productVariantService: ProductVariantService,
    protected productService: ProductService,
    protected stateService: StateService,
    protected cityService: CityService,
    protected activatedRoute: ActivatedRoute
  ) {}

  compareProductVariant = (o1: IProductVariant | null, o2: IProductVariant | null): boolean =>
    this.productVariantService.compareProductVariant(o1, o2);

  compareProduct = (o1: IProduct | null, o2: IProduct | null): boolean => this.productService.compareProduct(o1, o2);

  compareState = (o1: IState | null, o2: IState | null): boolean => this.stateService.compareState(o1, o2);

  compareCity = (o1: ICity | null, o2: ICity | null): boolean => this.cityService.compareCity(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ regionalInventory }) => {
      this.regionalInventory = regionalInventory;
      if (regionalInventory) {
        this.updateForm(regionalInventory);
      }

      this.loadRelationshipsOptions();
    });
  }

  previousState(): void {
    window.history.back();
  }

  save(): void {
    this.isSaving = true;
    const regionalInventory = this.regionalInventoryFormService.getRegionalInventory(this.editForm);
    if (regionalInventory.id !== null) {
      this.subscribeToSaveResponse(this.regionalInventoryService.update(regionalInventory));
    } else {
      this.subscribeToSaveResponse(this.regionalInventoryService.create(regionalInventory));
    }
  }

  protected subscribeToSaveResponse(result: Observable<HttpResponse<IRegionalInventory>>): void {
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

  protected updateForm(regionalInventory: IRegionalInventory): void {
    this.regionalInventory = regionalInventory;
    this.regionalInventoryFormService.resetForm(this.editForm, regionalInventory);

    this.productVariantsSharedCollection = this.productVariantService.addProductVariantToCollectionIfMissing<IProductVariant>(
      this.productVariantsSharedCollection,
      regionalInventory.variant
    );
    this.productsSharedCollection = this.productService.addProductToCollectionIfMissing<IProduct>(
      this.productsSharedCollection,
      regionalInventory.product
    );
    this.statesSharedCollection = this.stateService.addStateToCollectionIfMissing<IState>(
      this.statesSharedCollection,
      regionalInventory.state
    );
    this.citiesSharedCollection = this.cityService.addCityToCollectionIfMissing<ICity>(this.citiesSharedCollection, regionalInventory.city);
  }

  protected loadRelationshipsOptions(): void {
    this.productVariantService
      .query()
      .pipe(map((res: HttpResponse<IProductVariant[]>) => res.body ?? []))
      .pipe(
        map((productVariants: IProductVariant[]) =>
          this.productVariantService.addProductVariantToCollectionIfMissing<IProductVariant>(
            productVariants,
            this.regionalInventory?.variant
          )
        )
      )
      .subscribe((productVariants: IProductVariant[]) => (this.productVariantsSharedCollection = productVariants));

    this.productService
      .query()
      .pipe(map((res: HttpResponse<IProduct[]>) => res.body ?? []))
      .pipe(
        map((products: IProduct[]) =>
          this.productService.addProductToCollectionIfMissing<IProduct>(products, this.regionalInventory?.product)
        )
      )
      .subscribe((products: IProduct[]) => (this.productsSharedCollection = products));

    this.stateService
      .query()
      .pipe(map((res: HttpResponse<IState[]>) => res.body ?? []))
      .pipe(map((states: IState[]) => this.stateService.addStateToCollectionIfMissing<IState>(states, this.regionalInventory?.state)))
      .subscribe((states: IState[]) => (this.statesSharedCollection = states));

    this.cityService
      .query()
      .pipe(map((res: HttpResponse<ICity[]>) => res.body ?? []))
      .pipe(map((cities: ICity[]) => this.cityService.addCityToCollectionIfMissing<ICity>(cities, this.regionalInventory?.city)))
      .subscribe((cities: ICity[]) => (this.citiesSharedCollection = cities));
  }
}
