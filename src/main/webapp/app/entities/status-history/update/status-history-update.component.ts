import { Component, OnInit } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRoute } from '@angular/router';
import { Observable } from 'rxjs';
import { finalize, map } from 'rxjs/operators';

import { StatusHistoryFormService, StatusHistoryFormGroup } from './status-history-form.service';
import { IStatusHistory } from '../status-history.model';
import { StatusHistoryService } from '../service/status-history.service';
import { AlertError } from 'app/shared/alert/alert-error.model';
import { EventManager, EventWithContent } from 'app/core/util/event-manager.service';
import { DataUtils, FileLoadError } from 'app/core/util/data-util.service';
import { IUser } from 'app/entities/user/user.model';
import { UserService } from 'app/entities/user/user.service';
import { IOrder } from 'app/entities/order/order.model';
import { OrderService } from 'app/entities/order/service/order.service';
import { IProduct } from 'app/entities/product/product.model';
import { ProductService } from 'app/entities/product/service/product.service';
import { IUserProfile } from 'app/entities/user-profile/user-profile.model';
import { UserProfileService } from 'app/entities/user-profile/service/user-profile.service';
import { IVendor } from 'app/entities/vendor/vendor.model';
import { VendorService } from 'app/entities/vendor/service/vendor.service';
import { IPayment } from 'app/entities/payment/payment.model';
import { PaymentService } from 'app/entities/payment/service/payment.service';
import { IReturnOrder } from 'app/entities/return-order/return-order.model';
import { ReturnOrderService } from 'app/entities/return-order/service/return-order.service';
import { ICategory } from 'app/entities/category/category.model';
import { CategoryService } from 'app/entities/category/service/category.service';
import { IInventory } from 'app/entities/inventory/inventory.model';
import { InventoryService } from 'app/entities/inventory/service/inventory.service';
import { ICart } from 'app/entities/cart/cart.model';
import { CartService } from 'app/entities/cart/service/cart.service';
import { IWishlist } from 'app/entities/wishlist/wishlist.model';
import { WishlistService } from 'app/entities/wishlist/service/wishlist.service';
import { EntityType } from 'app/entities/enumerations/entity-type.model';

@Component({
  selector: 'sys-status-history-update',
  templateUrl: './status-history-update.component.html',
})
export class StatusHistoryUpdateComponent implements OnInit {
  isSaving = false;
  statusHistory: IStatusHistory | null = null;
  entityTypeValues = Object.keys(EntityType);

  usersSharedCollection: IUser[] = [];
  ordersSharedCollection: IOrder[] = [];
  productsSharedCollection: IProduct[] = [];
  userProfilesSharedCollection: IUserProfile[] = [];
  vendorsSharedCollection: IVendor[] = [];
  paymentsSharedCollection: IPayment[] = [];
  returnOrdersSharedCollection: IReturnOrder[] = [];
  categoriesSharedCollection: ICategory[] = [];
  inventoriesSharedCollection: IInventory[] = [];
  cartsSharedCollection: ICart[] = [];
  wishlistsSharedCollection: IWishlist[] = [];

  editForm: StatusHistoryFormGroup = this.statusHistoryFormService.createStatusHistoryFormGroup();

  constructor(
    protected dataUtils: DataUtils,
    protected eventManager: EventManager,
    protected statusHistoryService: StatusHistoryService,
    protected statusHistoryFormService: StatusHistoryFormService,
    protected userService: UserService,
    protected orderService: OrderService,
    protected productService: ProductService,
    protected userProfileService: UserProfileService,
    protected vendorService: VendorService,
    protected paymentService: PaymentService,
    protected returnOrderService: ReturnOrderService,
    protected categoryService: CategoryService,
    protected inventoryService: InventoryService,
    protected cartService: CartService,
    protected wishlistService: WishlistService,
    protected activatedRoute: ActivatedRoute
  ) {}

  compareUser = (o1: IUser | null, o2: IUser | null): boolean => this.userService.compareUser(o1, o2);

  compareOrder = (o1: IOrder | null, o2: IOrder | null): boolean => this.orderService.compareOrder(o1, o2);

  compareProduct = (o1: IProduct | null, o2: IProduct | null): boolean => this.productService.compareProduct(o1, o2);

  compareUserProfile = (o1: IUserProfile | null, o2: IUserProfile | null): boolean => this.userProfileService.compareUserProfile(o1, o2);

  compareVendor = (o1: IVendor | null, o2: IVendor | null): boolean => this.vendorService.compareVendor(o1, o2);

  comparePayment = (o1: IPayment | null, o2: IPayment | null): boolean => this.paymentService.comparePayment(o1, o2);

  compareReturnOrder = (o1: IReturnOrder | null, o2: IReturnOrder | null): boolean => this.returnOrderService.compareReturnOrder(o1, o2);

  compareCategory = (o1: ICategory | null, o2: ICategory | null): boolean => this.categoryService.compareCategory(o1, o2);

  compareInventory = (o1: IInventory | null, o2: IInventory | null): boolean => this.inventoryService.compareInventory(o1, o2);

  compareCart = (o1: ICart | null, o2: ICart | null): boolean => this.cartService.compareCart(o1, o2);

  compareWishlist = (o1: IWishlist | null, o2: IWishlist | null): boolean => this.wishlistService.compareWishlist(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ statusHistory }) => {
      this.statusHistory = statusHistory;
      if (statusHistory) {
        this.updateForm(statusHistory);
      }

      this.loadRelationshipsOptions();
    });
  }

  byteSize(base64String: string): string {
    return this.dataUtils.byteSize(base64String);
  }

  openFile(base64String: string, contentType: string | null | undefined): void {
    this.dataUtils.openFile(base64String, contentType);
  }

  setFileData(event: Event, field: string, isImage: boolean): void {
    this.dataUtils.loadFileToForm(event, this.editForm, field, isImage).subscribe({
      error: (err: FileLoadError) =>
        this.eventManager.broadcast(new EventWithContent<AlertError>('ecomApp.error', { ...err, key: 'error.file.' + err.key })),
    });
  }

  previousState(): void {
    window.history.back();
  }

  save(): void {
    this.isSaving = true;
    const statusHistory = this.statusHistoryFormService.getStatusHistory(this.editForm);
    if (statusHistory.id !== null) {
      this.subscribeToSaveResponse(this.statusHistoryService.update(statusHistory));
    } else {
      this.subscribeToSaveResponse(this.statusHistoryService.create(statusHistory));
    }
  }

  protected subscribeToSaveResponse(result: Observable<HttpResponse<IStatusHistory>>): void {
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

  protected updateForm(statusHistory: IStatusHistory): void {
    this.statusHistory = statusHistory;
    this.statusHistoryFormService.resetForm(this.editForm, statusHistory);

    this.usersSharedCollection = this.userService.addUserToCollectionIfMissing<IUser>(
      this.usersSharedCollection,
      statusHistory.createdBy,
      statusHistory.modifiedBy,
      statusHistory.changedBy
    );
    this.ordersSharedCollection = this.orderService.addOrderToCollectionIfMissing<IOrder>(this.ordersSharedCollection, statusHistory.order);
    this.productsSharedCollection = this.productService.addProductToCollectionIfMissing<IProduct>(
      this.productsSharedCollection,
      statusHistory.product
    );
    this.userProfilesSharedCollection = this.userProfileService.addUserProfileToCollectionIfMissing<IUserProfile>(
      this.userProfilesSharedCollection,
      statusHistory.user
    );
    this.vendorsSharedCollection = this.vendorService.addVendorToCollectionIfMissing<IVendor>(
      this.vendorsSharedCollection,
      statusHistory.vendor
    );
    this.paymentsSharedCollection = this.paymentService.addPaymentToCollectionIfMissing<IPayment>(
      this.paymentsSharedCollection,
      statusHistory.payment
    );
    this.returnOrdersSharedCollection = this.returnOrderService.addReturnOrderToCollectionIfMissing<IReturnOrder>(
      this.returnOrdersSharedCollection,
      statusHistory.returnOrder
    );
    this.categoriesSharedCollection = this.categoryService.addCategoryToCollectionIfMissing<ICategory>(
      this.categoriesSharedCollection,
      statusHistory.category
    );
    this.inventoriesSharedCollection = this.inventoryService.addInventoryToCollectionIfMissing<IInventory>(
      this.inventoriesSharedCollection,
      statusHistory.inventory
    );
    this.cartsSharedCollection = this.cartService.addCartToCollectionIfMissing<ICart>(this.cartsSharedCollection, statusHistory.cart);
    this.wishlistsSharedCollection = this.wishlistService.addWishlistToCollectionIfMissing<IWishlist>(
      this.wishlistsSharedCollection,
      statusHistory.wishlist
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
            this.statusHistory?.createdBy,
            this.statusHistory?.modifiedBy,
            this.statusHistory?.changedBy
          )
        )
      )
      .subscribe((users: IUser[]) => (this.usersSharedCollection = users));

    this.orderService
      .query()
      .pipe(map((res: HttpResponse<IOrder[]>) => res.body ?? []))
      .pipe(map((orders: IOrder[]) => this.orderService.addOrderToCollectionIfMissing<IOrder>(orders, this.statusHistory?.order)))
      .subscribe((orders: IOrder[]) => (this.ordersSharedCollection = orders));

    this.productService
      .query()
      .pipe(map((res: HttpResponse<IProduct[]>) => res.body ?? []))
      .pipe(
        map((products: IProduct[]) => this.productService.addProductToCollectionIfMissing<IProduct>(products, this.statusHistory?.product))
      )
      .subscribe((products: IProduct[]) => (this.productsSharedCollection = products));

    this.userProfileService
      .query()
      .pipe(map((res: HttpResponse<IUserProfile[]>) => res.body ?? []))
      .pipe(
        map((userProfiles: IUserProfile[]) =>
          this.userProfileService.addUserProfileToCollectionIfMissing<IUserProfile>(userProfiles, this.statusHistory?.user)
        )
      )
      .subscribe((userProfiles: IUserProfile[]) => (this.userProfilesSharedCollection = userProfiles));

    this.vendorService
      .query()
      .pipe(map((res: HttpResponse<IVendor[]>) => res.body ?? []))
      .pipe(map((vendors: IVendor[]) => this.vendorService.addVendorToCollectionIfMissing<IVendor>(vendors, this.statusHistory?.vendor)))
      .subscribe((vendors: IVendor[]) => (this.vendorsSharedCollection = vendors));

    this.paymentService
      .query()
      .pipe(map((res: HttpResponse<IPayment[]>) => res.body ?? []))
      .pipe(
        map((payments: IPayment[]) => this.paymentService.addPaymentToCollectionIfMissing<IPayment>(payments, this.statusHistory?.payment))
      )
      .subscribe((payments: IPayment[]) => (this.paymentsSharedCollection = payments));

    this.returnOrderService
      .query()
      .pipe(map((res: HttpResponse<IReturnOrder[]>) => res.body ?? []))
      .pipe(
        map((returnOrders: IReturnOrder[]) =>
          this.returnOrderService.addReturnOrderToCollectionIfMissing<IReturnOrder>(returnOrders, this.statusHistory?.returnOrder)
        )
      )
      .subscribe((returnOrders: IReturnOrder[]) => (this.returnOrdersSharedCollection = returnOrders));

    this.categoryService
      .query()
      .pipe(map((res: HttpResponse<ICategory[]>) => res.body ?? []))
      .pipe(
        map((categories: ICategory[]) =>
          this.categoryService.addCategoryToCollectionIfMissing<ICategory>(categories, this.statusHistory?.category)
        )
      )
      .subscribe((categories: ICategory[]) => (this.categoriesSharedCollection = categories));

    this.inventoryService
      .query()
      .pipe(map((res: HttpResponse<IInventory[]>) => res.body ?? []))
      .pipe(
        map((inventories: IInventory[]) =>
          this.inventoryService.addInventoryToCollectionIfMissing<IInventory>(inventories, this.statusHistory?.inventory)
        )
      )
      .subscribe((inventories: IInventory[]) => (this.inventoriesSharedCollection = inventories));

    this.cartService
      .query()
      .pipe(map((res: HttpResponse<ICart[]>) => res.body ?? []))
      .pipe(map((carts: ICart[]) => this.cartService.addCartToCollectionIfMissing<ICart>(carts, this.statusHistory?.cart)))
      .subscribe((carts: ICart[]) => (this.cartsSharedCollection = carts));

    this.wishlistService
      .query()
      .pipe(map((res: HttpResponse<IWishlist[]>) => res.body ?? []))
      .pipe(
        map((wishlists: IWishlist[]) =>
          this.wishlistService.addWishlistToCollectionIfMissing<IWishlist>(wishlists, this.statusHistory?.wishlist)
        )
      )
      .subscribe((wishlists: IWishlist[]) => (this.wishlistsSharedCollection = wishlists));
  }
}
