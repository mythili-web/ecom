import { Component, OnInit } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRoute } from '@angular/router';
import { Observable } from 'rxjs';
import { finalize, map } from 'rxjs/operators';

import { ProductAvailabilityFormService, ProductAvailabilityFormGroup } from './product-availability-form.service';
import { IProductAvailability } from '../product-availability.model';
import { ProductAvailabilityService } from '../service/product-availability.service';
import { IProductVariant } from 'app/entities/product-variant/product-variant.model';
import { ProductVariantService } from 'app/entities/product-variant/service/product-variant.service';
import { IUser } from 'app/entities/user/user.model';
import { UserService } from 'app/entities/user/user.service';
import { IProduct } from 'app/entities/product/product.model';
import { ProductService } from 'app/entities/product/service/product.service';
import { ICountry } from 'app/entities/country/country.model';
import { CountryService } from 'app/entities/country/service/country.service';
import { IState } from 'app/entities/state/state.model';
import { StateService } from 'app/entities/state/service/state.service';
import { ICity } from 'app/entities/city/city.model';
import { CityService } from 'app/entities/city/service/city.service';

@Component({
  selector: 'sys-product-availability-update',
  templateUrl: './product-availability-update.component.html',
})
export class ProductAvailabilityUpdateComponent implements OnInit {
  isSaving = false;
  productAvailability: IProductAvailability | null = null;

  productVariantsSharedCollection: IProductVariant[] = [];
  usersSharedCollection: IUser[] = [];
  productsSharedCollection: IProduct[] = [];
  countriesSharedCollection: ICountry[] = [];
  statesSharedCollection: IState[] = [];
  citiesSharedCollection: ICity[] = [];

  editForm: ProductAvailabilityFormGroup = this.productAvailabilityFormService.createProductAvailabilityFormGroup();

  constructor(
    protected productAvailabilityService: ProductAvailabilityService,
    protected productAvailabilityFormService: ProductAvailabilityFormService,
    protected productVariantService: ProductVariantService,
    protected userService: UserService,
    protected productService: ProductService,
    protected countryService: CountryService,
    protected stateService: StateService,
    protected cityService: CityService,
    protected activatedRoute: ActivatedRoute
  ) {}

  compareProductVariant = (o1: IProductVariant | null, o2: IProductVariant | null): boolean =>
    this.productVariantService.compareProductVariant(o1, o2);

  compareUser = (o1: IUser | null, o2: IUser | null): boolean => this.userService.compareUser(o1, o2);

  compareProduct = (o1: IProduct | null, o2: IProduct | null): boolean => this.productService.compareProduct(o1, o2);

  compareCountry = (o1: ICountry | null, o2: ICountry | null): boolean => this.countryService.compareCountry(o1, o2);

  compareState = (o1: IState | null, o2: IState | null): boolean => this.stateService.compareState(o1, o2);

  compareCity = (o1: ICity | null, o2: ICity | null): boolean => this.cityService.compareCity(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ productAvailability }) => {
      this.productAvailability = productAvailability;
      if (productAvailability) {
        this.updateForm(productAvailability);
      }

      this.loadRelationshipsOptions();
    });
  }

  previousState(): void {
    window.history.back();
  }

  save(): void {
    this.isSaving = true;
    const productAvailability = this.productAvailabilityFormService.getProductAvailability(this.editForm);
    if (productAvailability.id !== null) {
      this.subscribeToSaveResponse(this.productAvailabilityService.update(productAvailability));
    } else {
      this.subscribeToSaveResponse(this.productAvailabilityService.create(productAvailability));
    }
  }

  protected subscribeToSaveResponse(result: Observable<HttpResponse<IProductAvailability>>): void {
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

  protected updateForm(productAvailability: IProductAvailability): void {
    this.productAvailability = productAvailability;
    this.productAvailabilityFormService.resetForm(this.editForm, productAvailability);

    this.productVariantsSharedCollection = this.productVariantService.addProductVariantToCollectionIfMissing<IProductVariant>(
      this.productVariantsSharedCollection,
      productAvailability.variant
    );
    this.usersSharedCollection = this.userService.addUserToCollectionIfMissing<IUser>(
      this.usersSharedCollection,
      productAvailability.createdBy,
      productAvailability.modifiedBy
    );
    this.productsSharedCollection = this.productService.addProductToCollectionIfMissing<IProduct>(
      this.productsSharedCollection,
      productAvailability.product
    );
    this.countriesSharedCollection = this.countryService.addCountryToCollectionIfMissing<ICountry>(
      this.countriesSharedCollection,
      productAvailability.country
    );
    this.statesSharedCollection = this.stateService.addStateToCollectionIfMissing<IState>(
      this.statesSharedCollection,
      productAvailability.state
    );
    this.citiesSharedCollection = this.cityService.addCityToCollectionIfMissing<ICity>(
      this.citiesSharedCollection,
      productAvailability.city
    );
  }

  protected loadRelationshipsOptions(): void {
    this.productVariantService
      .query()
      .pipe(map((res: HttpResponse<IProductVariant[]>) => res.body ?? []))
      .pipe(
        map((productVariants: IProductVariant[]) =>
          this.productVariantService.addProductVariantToCollectionIfMissing<IProductVariant>(
            productVariants,
            this.productAvailability?.variant
          )
        )
      )
      .subscribe((productVariants: IProductVariant[]) => (this.productVariantsSharedCollection = productVariants));

    this.userService
      .query()
      .pipe(map((res: HttpResponse<IUser[]>) => res.body ?? []))
      .pipe(
        map((users: IUser[]) =>
          this.userService.addUserToCollectionIfMissing<IUser>(
            users,
            this.productAvailability?.createdBy,
            this.productAvailability?.modifiedBy
          )
        )
      )
      .subscribe((users: IUser[]) => (this.usersSharedCollection = users));

    this.productService
      .query()
      .pipe(map((res: HttpResponse<IProduct[]>) => res.body ?? []))
      .pipe(
        map((products: IProduct[]) =>
          this.productService.addProductToCollectionIfMissing<IProduct>(products, this.productAvailability?.product)
        )
      )
      .subscribe((products: IProduct[]) => (this.productsSharedCollection = products));

    this.countryService
      .query()
      .pipe(map((res: HttpResponse<ICountry[]>) => res.body ?? []))
      .pipe(
        map((countries: ICountry[]) =>
          this.countryService.addCountryToCollectionIfMissing<ICountry>(countries, this.productAvailability?.country)
        )
      )
      .subscribe((countries: ICountry[]) => (this.countriesSharedCollection = countries));

    this.stateService
      .query()
      .pipe(map((res: HttpResponse<IState[]>) => res.body ?? []))
      .pipe(map((states: IState[]) => this.stateService.addStateToCollectionIfMissing<IState>(states, this.productAvailability?.state)))
      .subscribe((states: IState[]) => (this.statesSharedCollection = states));

    this.cityService
      .query()
      .pipe(map((res: HttpResponse<ICity[]>) => res.body ?? []))
      .pipe(map((cities: ICity[]) => this.cityService.addCityToCollectionIfMissing<ICity>(cities, this.productAvailability?.city)))
      .subscribe((cities: ICity[]) => (this.citiesSharedCollection = cities));
  }
}
