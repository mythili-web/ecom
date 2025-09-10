import { Component, OnInit } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRoute } from '@angular/router';
import { Observable } from 'rxjs';
import { finalize, map } from 'rxjs/operators';

import { ProductMediaFormService, ProductMediaFormGroup } from './product-media-form.service';
import { IProductMedia } from '../product-media.model';
import { ProductMediaService } from '../service/product-media.service';
import { IUser } from 'app/entities/user/user.model';
import { UserService } from 'app/entities/user/user.service';
import { IProduct } from 'app/entities/product/product.model';
import { ProductService } from 'app/entities/product/service/product.service';
import { MediaType } from 'app/entities/enumerations/media-type.model';

@Component({
  selector: 'sys-product-media-update',
  templateUrl: './product-media-update.component.html',
})
export class ProductMediaUpdateComponent implements OnInit {
  isSaving = false;
  productMedia: IProductMedia | null = null;
  mediaTypeValues = Object.keys(MediaType);

  usersSharedCollection: IUser[] = [];
  productsSharedCollection: IProduct[] = [];

  editForm: ProductMediaFormGroup = this.productMediaFormService.createProductMediaFormGroup();

  constructor(
    protected productMediaService: ProductMediaService,
    protected productMediaFormService: ProductMediaFormService,
    protected userService: UserService,
    protected productService: ProductService,
    protected activatedRoute: ActivatedRoute
  ) {}

  compareUser = (o1: IUser | null, o2: IUser | null): boolean => this.userService.compareUser(o1, o2);

  compareProduct = (o1: IProduct | null, o2: IProduct | null): boolean => this.productService.compareProduct(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ productMedia }) => {
      this.productMedia = productMedia;
      if (productMedia) {
        this.updateForm(productMedia);
      }

      this.loadRelationshipsOptions();
    });
  }

  previousState(): void {
    window.history.back();
  }

  save(): void {
    this.isSaving = true;
    const productMedia = this.productMediaFormService.getProductMedia(this.editForm);
    if (productMedia.id !== null) {
      this.subscribeToSaveResponse(this.productMediaService.update(productMedia));
    } else {
      this.subscribeToSaveResponse(this.productMediaService.create(productMedia));
    }
  }

  protected subscribeToSaveResponse(result: Observable<HttpResponse<IProductMedia>>): void {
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

  protected updateForm(productMedia: IProductMedia): void {
    this.productMedia = productMedia;
    this.productMediaFormService.resetForm(this.editForm, productMedia);

    this.usersSharedCollection = this.userService.addUserToCollectionIfMissing<IUser>(
      this.usersSharedCollection,
      productMedia.createdBy,
      productMedia.modifiedBy
    );
    this.productsSharedCollection = this.productService.addProductToCollectionIfMissing<IProduct>(
      this.productsSharedCollection,
      productMedia.product
    );
  }

  protected loadRelationshipsOptions(): void {
    this.userService
      .query()
      .pipe(map((res: HttpResponse<IUser[]>) => res.body ?? []))
      .pipe(
        map((users: IUser[]) =>
          this.userService.addUserToCollectionIfMissing<IUser>(users, this.productMedia?.createdBy, this.productMedia?.modifiedBy)
        )
      )
      .subscribe((users: IUser[]) => (this.usersSharedCollection = users));

    this.productService
      .query()
      .pipe(map((res: HttpResponse<IProduct[]>) => res.body ?? []))
      .pipe(
        map((products: IProduct[]) => this.productService.addProductToCollectionIfMissing<IProduct>(products, this.productMedia?.product))
      )
      .subscribe((products: IProduct[]) => (this.productsSharedCollection = products));
  }
}
