import { Component, OnInit } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRoute } from '@angular/router';
import { Observable } from 'rxjs';
import { finalize, map } from 'rxjs/operators';

import { ProductAttributeFormService, ProductAttributeFormGroup } from './product-attribute-form.service';
import { IProductAttribute } from '../product-attribute.model';
import { ProductAttributeService } from '../service/product-attribute.service';
import { IUser } from 'app/entities/user/user.model';
import { UserService } from 'app/entities/user/user.service';
import { IProduct } from 'app/entities/product/product.model';
import { ProductService } from 'app/entities/product/service/product.service';
import { AttributeType } from 'app/entities/enumerations/attribute-type.model';

@Component({
  selector: 'sys-product-attribute-update',
  templateUrl: './product-attribute-update.component.html',
})
export class ProductAttributeUpdateComponent implements OnInit {
  isSaving = false;
  productAttribute: IProductAttribute | null = null;
  attributeTypeValues = Object.keys(AttributeType);

  usersSharedCollection: IUser[] = [];
  productsSharedCollection: IProduct[] = [];

  editForm: ProductAttributeFormGroup = this.productAttributeFormService.createProductAttributeFormGroup();

  constructor(
    protected productAttributeService: ProductAttributeService,
    protected productAttributeFormService: ProductAttributeFormService,
    protected userService: UserService,
    protected productService: ProductService,
    protected activatedRoute: ActivatedRoute
  ) {}

  compareUser = (o1: IUser | null, o2: IUser | null): boolean => this.userService.compareUser(o1, o2);

  compareProduct = (o1: IProduct | null, o2: IProduct | null): boolean => this.productService.compareProduct(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ productAttribute }) => {
      this.productAttribute = productAttribute;
      if (productAttribute) {
        this.updateForm(productAttribute);
      }

      this.loadRelationshipsOptions();
    });
  }

  previousState(): void {
    window.history.back();
  }

  save(): void {
    this.isSaving = true;
    const productAttribute = this.productAttributeFormService.getProductAttribute(this.editForm);
    if (productAttribute.id !== null) {
      this.subscribeToSaveResponse(this.productAttributeService.update(productAttribute));
    } else {
      this.subscribeToSaveResponse(this.productAttributeService.create(productAttribute));
    }
  }

  protected subscribeToSaveResponse(result: Observable<HttpResponse<IProductAttribute>>): void {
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

  protected updateForm(productAttribute: IProductAttribute): void {
    this.productAttribute = productAttribute;
    this.productAttributeFormService.resetForm(this.editForm, productAttribute);

    this.usersSharedCollection = this.userService.addUserToCollectionIfMissing<IUser>(
      this.usersSharedCollection,
      productAttribute.createdBy,
      productAttribute.modifiedBy
    );
    this.productsSharedCollection = this.productService.addProductToCollectionIfMissing<IProduct>(
      this.productsSharedCollection,
      productAttribute.product
    );
  }

  protected loadRelationshipsOptions(): void {
    this.userService
      .query()
      .pipe(map((res: HttpResponse<IUser[]>) => res.body ?? []))
      .pipe(
        map((users: IUser[]) =>
          this.userService.addUserToCollectionIfMissing<IUser>(users, this.productAttribute?.createdBy, this.productAttribute?.modifiedBy)
        )
      )
      .subscribe((users: IUser[]) => (this.usersSharedCollection = users));

    this.productService
      .query()
      .pipe(map((res: HttpResponse<IProduct[]>) => res.body ?? []))
      .pipe(
        map((products: IProduct[]) =>
          this.productService.addProductToCollectionIfMissing<IProduct>(products, this.productAttribute?.product)
        )
      )
      .subscribe((products: IProduct[]) => (this.productsSharedCollection = products));
  }
}
