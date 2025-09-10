import { Component, OnInit } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRoute } from '@angular/router';
import { Observable } from 'rxjs';
import { finalize, map } from 'rxjs/operators';

import { ProductPriceFormService, ProductPriceFormGroup } from './product-price-form.service';
import { IProductPrice } from '../product-price.model';
import { ProductPriceService } from '../service/product-price.service';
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
import { PriceType } from 'app/entities/enumerations/price-type.model';

@Component({
  selector: 'sys-product-price-update',
  templateUrl: './product-price-update.component.html',
})
export class ProductPriceUpdateComponent implements OnInit {
  isSaving = false;
  productPrice: IProductPrice | null = null;
  priceTypeValues = Object.keys(PriceType);

  productVariantsSharedCollection: IProductVariant[] = [];
  usersSharedCollection: IUser[] = [];
  productsSharedCollection: IProduct[] = [];
  countriesSharedCollection: ICountry[] = [];
  statesSharedCollection: IState[] = [];

  editForm: ProductPriceFormGroup = this.productPriceFormService.createProductPriceFormGroup();

  constructor(
    protected productPriceService: ProductPriceService,
    protected productPriceFormService: ProductPriceFormService,
    protected productVariantService: ProductVariantService,
    protected userService: UserService,
    protected productService: ProductService,
    protected countryService: CountryService,
    protected stateService: StateService,
    protected activatedRoute: ActivatedRoute
  ) {}

  compareProductVariant = (o1: IProductVariant | null, o2: IProductVariant | null): boolean =>
    this.productVariantService.compareProductVariant(o1, o2);

  compareUser = (o1: IUser | null, o2: IUser | null): boolean => this.userService.compareUser(o1, o2);

  compareProduct = (o1: IProduct | null, o2: IProduct | null): boolean => this.productService.compareProduct(o1, o2);

  compareCountry = (o1: ICountry | null, o2: ICountry | null): boolean => this.countryService.compareCountry(o1, o2);

  compareState = (o1: IState | null, o2: IState | null): boolean => this.stateService.compareState(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ productPrice }) => {
      this.productPrice = productPrice;
      if (productPrice) {
        this.updateForm(productPrice);
      }

      this.loadRelationshipsOptions();
    });
  }

  previousState(): void {
    window.history.back();
  }

  save(): void {
    this.isSaving = true;
    const productPrice = this.productPriceFormService.getProductPrice(this.editForm);
    if (productPrice.id !== null) {
      this.subscribeToSaveResponse(this.productPriceService.update(productPrice));
    } else {
      this.subscribeToSaveResponse(this.productPriceService.create(productPrice));
    }
  }

  protected subscribeToSaveResponse(result: Observable<HttpResponse<IProductPrice>>): void {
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

  protected updateForm(productPrice: IProductPrice): void {
    this.productPrice = productPrice;
    this.productPriceFormService.resetForm(this.editForm, productPrice);

    this.productVariantsSharedCollection = this.productVariantService.addProductVariantToCollectionIfMissing<IProductVariant>(
      this.productVariantsSharedCollection,
      productPrice.variant
    );
    this.usersSharedCollection = this.userService.addUserToCollectionIfMissing<IUser>(
      this.usersSharedCollection,
      productPrice.createdBy,
      productPrice.modifiedBy
    );
    this.productsSharedCollection = this.productService.addProductToCollectionIfMissing<IProduct>(
      this.productsSharedCollection,
      productPrice.product
    );
    this.countriesSharedCollection = this.countryService.addCountryToCollectionIfMissing<ICountry>(
      this.countriesSharedCollection,
      productPrice.country
    );
    this.statesSharedCollection = this.stateService.addStateToCollectionIfMissing<IState>(this.statesSharedCollection, productPrice.state);
  }

  protected loadRelationshipsOptions(): void {
    this.productVariantService
      .query()
      .pipe(map((res: HttpResponse<IProductVariant[]>) => res.body ?? []))
      .pipe(
        map((productVariants: IProductVariant[]) =>
          this.productVariantService.addProductVariantToCollectionIfMissing<IProductVariant>(productVariants, this.productPrice?.variant)
        )
      )
      .subscribe((productVariants: IProductVariant[]) => (this.productVariantsSharedCollection = productVariants));

    this.userService
      .query()
      .pipe(map((res: HttpResponse<IUser[]>) => res.body ?? []))
      .pipe(
        map((users: IUser[]) =>
          this.userService.addUserToCollectionIfMissing<IUser>(users, this.productPrice?.createdBy, this.productPrice?.modifiedBy)
        )
      )
      .subscribe((users: IUser[]) => (this.usersSharedCollection = users));

    this.productService
      .query()
      .pipe(map((res: HttpResponse<IProduct[]>) => res.body ?? []))
      .pipe(
        map((products: IProduct[]) => this.productService.addProductToCollectionIfMissing<IProduct>(products, this.productPrice?.product))
      )
      .subscribe((products: IProduct[]) => (this.productsSharedCollection = products));

    this.countryService
      .query()
      .pipe(map((res: HttpResponse<ICountry[]>) => res.body ?? []))
      .pipe(
        map((countries: ICountry[]) => this.countryService.addCountryToCollectionIfMissing<ICountry>(countries, this.productPrice?.country))
      )
      .subscribe((countries: ICountry[]) => (this.countriesSharedCollection = countries));

    this.stateService
      .query()
      .pipe(map((res: HttpResponse<IState[]>) => res.body ?? []))
      .pipe(map((states: IState[]) => this.stateService.addStateToCollectionIfMissing<IState>(states, this.productPrice?.state)))
      .subscribe((states: IState[]) => (this.statesSharedCollection = states));
  }
}
