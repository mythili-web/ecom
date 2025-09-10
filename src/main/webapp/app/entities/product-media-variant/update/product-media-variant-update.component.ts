import { Component, OnInit } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRoute } from '@angular/router';
import { Observable } from 'rxjs';
import { finalize, map } from 'rxjs/operators';

import { ProductMediaVariantFormService, ProductMediaVariantFormGroup } from './product-media-variant-form.service';
import { IProductMediaVariant } from '../product-media-variant.model';
import { ProductMediaVariantService } from '../service/product-media-variant.service';
import { IUser } from 'app/entities/user/user.model';
import { UserService } from 'app/entities/user/user.service';
import { IProductMedia } from 'app/entities/product-media/product-media.model';
import { ProductMediaService } from 'app/entities/product-media/service/product-media.service';
import { IProductVariant } from 'app/entities/product-variant/product-variant.model';
import { ProductVariantService } from 'app/entities/product-variant/service/product-variant.service';

@Component({
  selector: 'sys-product-media-variant-update',
  templateUrl: './product-media-variant-update.component.html',
})
export class ProductMediaVariantUpdateComponent implements OnInit {
  isSaving = false;
  productMediaVariant: IProductMediaVariant | null = null;

  usersSharedCollection: IUser[] = [];
  productMediasSharedCollection: IProductMedia[] = [];
  productVariantsSharedCollection: IProductVariant[] = [];

  editForm: ProductMediaVariantFormGroup = this.productMediaVariantFormService.createProductMediaVariantFormGroup();

  constructor(
    protected productMediaVariantService: ProductMediaVariantService,
    protected productMediaVariantFormService: ProductMediaVariantFormService,
    protected userService: UserService,
    protected productMediaService: ProductMediaService,
    protected productVariantService: ProductVariantService,
    protected activatedRoute: ActivatedRoute
  ) {}

  compareUser = (o1: IUser | null, o2: IUser | null): boolean => this.userService.compareUser(o1, o2);

  compareProductMedia = (o1: IProductMedia | null, o2: IProductMedia | null): boolean =>
    this.productMediaService.compareProductMedia(o1, o2);

  compareProductVariant = (o1: IProductVariant | null, o2: IProductVariant | null): boolean =>
    this.productVariantService.compareProductVariant(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ productMediaVariant }) => {
      this.productMediaVariant = productMediaVariant;
      if (productMediaVariant) {
        this.updateForm(productMediaVariant);
      }

      this.loadRelationshipsOptions();
    });
  }

  previousState(): void {
    window.history.back();
  }

  save(): void {
    this.isSaving = true;
    const productMediaVariant = this.productMediaVariantFormService.getProductMediaVariant(this.editForm);
    if (productMediaVariant.id !== null) {
      this.subscribeToSaveResponse(this.productMediaVariantService.update(productMediaVariant));
    } else {
      this.subscribeToSaveResponse(this.productMediaVariantService.create(productMediaVariant));
    }
  }

  protected subscribeToSaveResponse(result: Observable<HttpResponse<IProductMediaVariant>>): void {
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

  protected updateForm(productMediaVariant: IProductMediaVariant): void {
    this.productMediaVariant = productMediaVariant;
    this.productMediaVariantFormService.resetForm(this.editForm, productMediaVariant);

    this.usersSharedCollection = this.userService.addUserToCollectionIfMissing<IUser>(
      this.usersSharedCollection,
      productMediaVariant.createdBy,
      productMediaVariant.modifiedBy
    );
    this.productMediasSharedCollection = this.productMediaService.addProductMediaToCollectionIfMissing<IProductMedia>(
      this.productMediasSharedCollection,
      productMediaVariant.media
    );
    this.productVariantsSharedCollection = this.productVariantService.addProductVariantToCollectionIfMissing<IProductVariant>(
      this.productVariantsSharedCollection,
      productMediaVariant.variant
    );
  }

  protected loadRelationshipsOptions(): void {
    this.userService
      .query()
      .pipe(map((res: HttpResponse<IUser[]>) => res.body ?? []))
      .pipe(
        map((users: IUser[]) =>
          this.userService.addUserToCollectionIfMissing<IUser>(
            users,
            this.productMediaVariant?.createdBy,
            this.productMediaVariant?.modifiedBy
          )
        )
      )
      .subscribe((users: IUser[]) => (this.usersSharedCollection = users));

    this.productMediaService
      .query()
      .pipe(map((res: HttpResponse<IProductMedia[]>) => res.body ?? []))
      .pipe(
        map((productMedias: IProductMedia[]) =>
          this.productMediaService.addProductMediaToCollectionIfMissing<IProductMedia>(productMedias, this.productMediaVariant?.media)
        )
      )
      .subscribe((productMedias: IProductMedia[]) => (this.productMediasSharedCollection = productMedias));

    this.productVariantService
      .query()
      .pipe(map((res: HttpResponse<IProductVariant[]>) => res.body ?? []))
      .pipe(
        map((productVariants: IProductVariant[]) =>
          this.productVariantService.addProductVariantToCollectionIfMissing<IProductVariant>(
            productVariants,
            this.productMediaVariant?.variant
          )
        )
      )
      .subscribe((productVariants: IProductVariant[]) => (this.productVariantsSharedCollection = productVariants));
  }
}
