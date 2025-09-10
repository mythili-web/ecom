import { Component, OnInit } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRoute } from '@angular/router';
import { Observable } from 'rxjs';
import { finalize, map } from 'rxjs/operators';

import { ProductVariantFormService, ProductVariantFormGroup } from './product-variant-form.service';
import { IProductVariant } from '../product-variant.model';
import { ProductVariantService } from '../service/product-variant.service';
import { IUser } from 'app/entities/user/user.model';
import { UserService } from 'app/entities/user/user.service';
import { IProduct } from 'app/entities/product/product.model';
import { ProductService } from 'app/entities/product/service/product.service';

@Component({
  selector: 'sys-product-variant-update',
  templateUrl: './product-variant-update.component.html',
})
export class ProductVariantUpdateComponent implements OnInit {
  isSaving = false;
  productVariant: IProductVariant | null = null;

  usersSharedCollection: IUser[] = [];
  productsSharedCollection: IProduct[] = [];

  editForm: ProductVariantFormGroup = this.productVariantFormService.createProductVariantFormGroup();

  constructor(
    protected productVariantService: ProductVariantService,
    protected productVariantFormService: ProductVariantFormService,
    protected userService: UserService,
    protected productService: ProductService,
    protected activatedRoute: ActivatedRoute
  ) {}

  compareUser = (o1: IUser | null, o2: IUser | null): boolean => this.userService.compareUser(o1, o2);

  compareProduct = (o1: IProduct | null, o2: IProduct | null): boolean => this.productService.compareProduct(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ productVariant }) => {
      this.productVariant = productVariant;
      if (productVariant) {
        this.updateForm(productVariant);
      }

      this.loadRelationshipsOptions();
    });
  }

  previousState(): void {
    window.history.back();
  }

  save(): void {
    this.isSaving = true;
    const productVariant = this.productVariantFormService.getProductVariant(this.editForm);
    if (productVariant.id !== null) {
      this.subscribeToSaveResponse(this.productVariantService.update(productVariant));
    } else {
      this.subscribeToSaveResponse(this.productVariantService.create(productVariant));
    }
  }

  protected subscribeToSaveResponse(result: Observable<HttpResponse<IProductVariant>>): void {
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

  protected updateForm(productVariant: IProductVariant): void {
    this.productVariant = productVariant;
    this.productVariantFormService.resetForm(this.editForm, productVariant);

    this.usersSharedCollection = this.userService.addUserToCollectionIfMissing<IUser>(
      this.usersSharedCollection,
      productVariant.createdBy,
      productVariant.modifiedBy
    );
    this.productsSharedCollection = this.productService.addProductToCollectionIfMissing<IProduct>(
      this.productsSharedCollection,
      productVariant.product
    );
  }

  protected loadRelationshipsOptions(): void {
    this.userService
      .query()
      .pipe(map((res: HttpResponse<IUser[]>) => res.body ?? []))
      .pipe(
        map((users: IUser[]) =>
          this.userService.addUserToCollectionIfMissing<IUser>(users, this.productVariant?.createdBy, this.productVariant?.modifiedBy)
        )
      )
      .subscribe((users: IUser[]) => (this.usersSharedCollection = users));

    this.productService
      .query()
      .pipe(map((res: HttpResponse<IProduct[]>) => res.body ?? []))
      .pipe(
        map((products: IProduct[]) => this.productService.addProductToCollectionIfMissing<IProduct>(products, this.productVariant?.product))
      )
      .subscribe((products: IProduct[]) => (this.productsSharedCollection = products));
  }
}
