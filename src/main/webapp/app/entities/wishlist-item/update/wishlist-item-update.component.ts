import { Component, OnInit } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRoute } from '@angular/router';
import { Observable } from 'rxjs';
import { finalize, map } from 'rxjs/operators';

import { WishlistItemFormService, WishlistItemFormGroup } from './wishlist-item-form.service';
import { IWishlistItem } from '../wishlist-item.model';
import { WishlistItemService } from '../service/wishlist-item.service';
import { IProductVariant } from 'app/entities/product-variant/product-variant.model';
import { ProductVariantService } from 'app/entities/product-variant/service/product-variant.service';
import { IProduct } from 'app/entities/product/product.model';
import { ProductService } from 'app/entities/product/service/product.service';
import { IWishlist } from 'app/entities/wishlist/wishlist.model';
import { WishlistService } from 'app/entities/wishlist/service/wishlist.service';

@Component({
  selector: 'sys-wishlist-item-update',
  templateUrl: './wishlist-item-update.component.html',
})
export class WishlistItemUpdateComponent implements OnInit {
  isSaving = false;
  wishlistItem: IWishlistItem | null = null;

  productVariantsSharedCollection: IProductVariant[] = [];
  productsSharedCollection: IProduct[] = [];
  wishlistsSharedCollection: IWishlist[] = [];

  editForm: WishlistItemFormGroup = this.wishlistItemFormService.createWishlistItemFormGroup();

  constructor(
    protected wishlistItemService: WishlistItemService,
    protected wishlistItemFormService: WishlistItemFormService,
    protected productVariantService: ProductVariantService,
    protected productService: ProductService,
    protected wishlistService: WishlistService,
    protected activatedRoute: ActivatedRoute
  ) {}

  compareProductVariant = (o1: IProductVariant | null, o2: IProductVariant | null): boolean =>
    this.productVariantService.compareProductVariant(o1, o2);

  compareProduct = (o1: IProduct | null, o2: IProduct | null): boolean => this.productService.compareProduct(o1, o2);

  compareWishlist = (o1: IWishlist | null, o2: IWishlist | null): boolean => this.wishlistService.compareWishlist(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ wishlistItem }) => {
      this.wishlistItem = wishlistItem;
      if (wishlistItem) {
        this.updateForm(wishlistItem);
      }

      this.loadRelationshipsOptions();
    });
  }

  previousState(): void {
    window.history.back();
  }

  save(): void {
    this.isSaving = true;
    const wishlistItem = this.wishlistItemFormService.getWishlistItem(this.editForm);
    if (wishlistItem.id !== null) {
      this.subscribeToSaveResponse(this.wishlistItemService.update(wishlistItem));
    } else {
      this.subscribeToSaveResponse(this.wishlistItemService.create(wishlistItem));
    }
  }

  protected subscribeToSaveResponse(result: Observable<HttpResponse<IWishlistItem>>): void {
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

  protected updateForm(wishlistItem: IWishlistItem): void {
    this.wishlistItem = wishlistItem;
    this.wishlistItemFormService.resetForm(this.editForm, wishlistItem);

    this.productVariantsSharedCollection = this.productVariantService.addProductVariantToCollectionIfMissing<IProductVariant>(
      this.productVariantsSharedCollection,
      wishlistItem.variant
    );
    this.productsSharedCollection = this.productService.addProductToCollectionIfMissing<IProduct>(
      this.productsSharedCollection,
      wishlistItem.product
    );
    this.wishlistsSharedCollection = this.wishlistService.addWishlistToCollectionIfMissing<IWishlist>(
      this.wishlistsSharedCollection,
      wishlistItem.wishlist
    );
  }

  protected loadRelationshipsOptions(): void {
    this.productVariantService
      .query()
      .pipe(map((res: HttpResponse<IProductVariant[]>) => res.body ?? []))
      .pipe(
        map((productVariants: IProductVariant[]) =>
          this.productVariantService.addProductVariantToCollectionIfMissing<IProductVariant>(productVariants, this.wishlistItem?.variant)
        )
      )
      .subscribe((productVariants: IProductVariant[]) => (this.productVariantsSharedCollection = productVariants));

    this.productService
      .query()
      .pipe(map((res: HttpResponse<IProduct[]>) => res.body ?? []))
      .pipe(
        map((products: IProduct[]) => this.productService.addProductToCollectionIfMissing<IProduct>(products, this.wishlistItem?.product))
      )
      .subscribe((products: IProduct[]) => (this.productsSharedCollection = products));

    this.wishlistService
      .query()
      .pipe(map((res: HttpResponse<IWishlist[]>) => res.body ?? []))
      .pipe(
        map((wishlists: IWishlist[]) =>
          this.wishlistService.addWishlistToCollectionIfMissing<IWishlist>(wishlists, this.wishlistItem?.wishlist)
        )
      )
      .subscribe((wishlists: IWishlist[]) => (this.wishlistsSharedCollection = wishlists));
  }
}
