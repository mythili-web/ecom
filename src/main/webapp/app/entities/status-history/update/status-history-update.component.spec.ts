import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpResponse } from '@angular/common/http';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { FormBuilder } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { RouterTestingModule } from '@angular/router/testing';
import { of, Subject, from } from 'rxjs';

import { StatusHistoryFormService } from './status-history-form.service';
import { StatusHistoryService } from '../service/status-history.service';
import { IStatusHistory } from '../status-history.model';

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

import { StatusHistoryUpdateComponent } from './status-history-update.component';

describe('StatusHistory Management Update Component', () => {
  let comp: StatusHistoryUpdateComponent;
  let fixture: ComponentFixture<StatusHistoryUpdateComponent>;
  let activatedRoute: ActivatedRoute;
  let statusHistoryFormService: StatusHistoryFormService;
  let statusHistoryService: StatusHistoryService;
  let userService: UserService;
  let orderService: OrderService;
  let productService: ProductService;
  let userProfileService: UserProfileService;
  let vendorService: VendorService;
  let paymentService: PaymentService;
  let returnOrderService: ReturnOrderService;
  let categoryService: CategoryService;
  let inventoryService: InventoryService;
  let cartService: CartService;
  let wishlistService: WishlistService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule, RouterTestingModule.withRoutes([])],
      declarations: [StatusHistoryUpdateComponent],
      providers: [
        FormBuilder,
        {
          provide: ActivatedRoute,
          useValue: {
            params: from([{}]),
          },
        },
      ],
    })
      .overrideTemplate(StatusHistoryUpdateComponent, '')
      .compileComponents();

    fixture = TestBed.createComponent(StatusHistoryUpdateComponent);
    activatedRoute = TestBed.inject(ActivatedRoute);
    statusHistoryFormService = TestBed.inject(StatusHistoryFormService);
    statusHistoryService = TestBed.inject(StatusHistoryService);
    userService = TestBed.inject(UserService);
    orderService = TestBed.inject(OrderService);
    productService = TestBed.inject(ProductService);
    userProfileService = TestBed.inject(UserProfileService);
    vendorService = TestBed.inject(VendorService);
    paymentService = TestBed.inject(PaymentService);
    returnOrderService = TestBed.inject(ReturnOrderService);
    categoryService = TestBed.inject(CategoryService);
    inventoryService = TestBed.inject(InventoryService);
    cartService = TestBed.inject(CartService);
    wishlistService = TestBed.inject(WishlistService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('Should call User query and add missing value', () => {
      const statusHistory: IStatusHistory = { id: 456 };
      const createdBy: IUser = { id: 43138 };
      statusHistory.createdBy = createdBy;
      const modifiedBy: IUser = { id: 62119 };
      statusHistory.modifiedBy = modifiedBy;
      const changedBy: IUser = { id: 32335 };
      statusHistory.changedBy = changedBy;

      const userCollection: IUser[] = [{ id: 35803 }];
      jest.spyOn(userService, 'query').mockReturnValue(of(new HttpResponse({ body: userCollection })));
      const additionalUsers = [createdBy, modifiedBy, changedBy];
      const expectedCollection: IUser[] = [...additionalUsers, ...userCollection];
      jest.spyOn(userService, 'addUserToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ statusHistory });
      comp.ngOnInit();

      expect(userService.query).toHaveBeenCalled();
      expect(userService.addUserToCollectionIfMissing).toHaveBeenCalledWith(
        userCollection,
        ...additionalUsers.map(expect.objectContaining)
      );
      expect(comp.usersSharedCollection).toEqual(expectedCollection);
    });

    it('Should call Order query and add missing value', () => {
      const statusHistory: IStatusHistory = { id: 456 };
      const order: IOrder = { id: 75314 };
      statusHistory.order = order;

      const orderCollection: IOrder[] = [{ id: 25239 }];
      jest.spyOn(orderService, 'query').mockReturnValue(of(new HttpResponse({ body: orderCollection })));
      const additionalOrders = [order];
      const expectedCollection: IOrder[] = [...additionalOrders, ...orderCollection];
      jest.spyOn(orderService, 'addOrderToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ statusHistory });
      comp.ngOnInit();

      expect(orderService.query).toHaveBeenCalled();
      expect(orderService.addOrderToCollectionIfMissing).toHaveBeenCalledWith(
        orderCollection,
        ...additionalOrders.map(expect.objectContaining)
      );
      expect(comp.ordersSharedCollection).toEqual(expectedCollection);
    });

    it('Should call Product query and add missing value', () => {
      const statusHistory: IStatusHistory = { id: 456 };
      const product: IProduct = { id: 55129 };
      statusHistory.product = product;

      const productCollection: IProduct[] = [{ id: 94525 }];
      jest.spyOn(productService, 'query').mockReturnValue(of(new HttpResponse({ body: productCollection })));
      const additionalProducts = [product];
      const expectedCollection: IProduct[] = [...additionalProducts, ...productCollection];
      jest.spyOn(productService, 'addProductToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ statusHistory });
      comp.ngOnInit();

      expect(productService.query).toHaveBeenCalled();
      expect(productService.addProductToCollectionIfMissing).toHaveBeenCalledWith(
        productCollection,
        ...additionalProducts.map(expect.objectContaining)
      );
      expect(comp.productsSharedCollection).toEqual(expectedCollection);
    });

    it('Should call UserProfile query and add missing value', () => {
      const statusHistory: IStatusHistory = { id: 456 };
      const user: IUserProfile = { id: 7197 };
      statusHistory.user = user;

      const userProfileCollection: IUserProfile[] = [{ id: 5551 }];
      jest.spyOn(userProfileService, 'query').mockReturnValue(of(new HttpResponse({ body: userProfileCollection })));
      const additionalUserProfiles = [user];
      const expectedCollection: IUserProfile[] = [...additionalUserProfiles, ...userProfileCollection];
      jest.spyOn(userProfileService, 'addUserProfileToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ statusHistory });
      comp.ngOnInit();

      expect(userProfileService.query).toHaveBeenCalled();
      expect(userProfileService.addUserProfileToCollectionIfMissing).toHaveBeenCalledWith(
        userProfileCollection,
        ...additionalUserProfiles.map(expect.objectContaining)
      );
      expect(comp.userProfilesSharedCollection).toEqual(expectedCollection);
    });

    it('Should call Vendor query and add missing value', () => {
      const statusHistory: IStatusHistory = { id: 456 };
      const vendor: IVendor = { id: 72240 };
      statusHistory.vendor = vendor;

      const vendorCollection: IVendor[] = [{ id: 36825 }];
      jest.spyOn(vendorService, 'query').mockReturnValue(of(new HttpResponse({ body: vendorCollection })));
      const additionalVendors = [vendor];
      const expectedCollection: IVendor[] = [...additionalVendors, ...vendorCollection];
      jest.spyOn(vendorService, 'addVendorToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ statusHistory });
      comp.ngOnInit();

      expect(vendorService.query).toHaveBeenCalled();
      expect(vendorService.addVendorToCollectionIfMissing).toHaveBeenCalledWith(
        vendorCollection,
        ...additionalVendors.map(expect.objectContaining)
      );
      expect(comp.vendorsSharedCollection).toEqual(expectedCollection);
    });

    it('Should call Payment query and add missing value', () => {
      const statusHistory: IStatusHistory = { id: 456 };
      const payment: IPayment = { id: 454 };
      statusHistory.payment = payment;

      const paymentCollection: IPayment[] = [{ id: 8292 }];
      jest.spyOn(paymentService, 'query').mockReturnValue(of(new HttpResponse({ body: paymentCollection })));
      const additionalPayments = [payment];
      const expectedCollection: IPayment[] = [...additionalPayments, ...paymentCollection];
      jest.spyOn(paymentService, 'addPaymentToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ statusHistory });
      comp.ngOnInit();

      expect(paymentService.query).toHaveBeenCalled();
      expect(paymentService.addPaymentToCollectionIfMissing).toHaveBeenCalledWith(
        paymentCollection,
        ...additionalPayments.map(expect.objectContaining)
      );
      expect(comp.paymentsSharedCollection).toEqual(expectedCollection);
    });

    it('Should call ReturnOrder query and add missing value', () => {
      const statusHistory: IStatusHistory = { id: 456 };
      const returnOrder: IReturnOrder = { id: 16396 };
      statusHistory.returnOrder = returnOrder;

      const returnOrderCollection: IReturnOrder[] = [{ id: 69066 }];
      jest.spyOn(returnOrderService, 'query').mockReturnValue(of(new HttpResponse({ body: returnOrderCollection })));
      const additionalReturnOrders = [returnOrder];
      const expectedCollection: IReturnOrder[] = [...additionalReturnOrders, ...returnOrderCollection];
      jest.spyOn(returnOrderService, 'addReturnOrderToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ statusHistory });
      comp.ngOnInit();

      expect(returnOrderService.query).toHaveBeenCalled();
      expect(returnOrderService.addReturnOrderToCollectionIfMissing).toHaveBeenCalledWith(
        returnOrderCollection,
        ...additionalReturnOrders.map(expect.objectContaining)
      );
      expect(comp.returnOrdersSharedCollection).toEqual(expectedCollection);
    });

    it('Should call Category query and add missing value', () => {
      const statusHistory: IStatusHistory = { id: 456 };
      const category: ICategory = { id: 29693 };
      statusHistory.category = category;

      const categoryCollection: ICategory[] = [{ id: 2697 }];
      jest.spyOn(categoryService, 'query').mockReturnValue(of(new HttpResponse({ body: categoryCollection })));
      const additionalCategories = [category];
      const expectedCollection: ICategory[] = [...additionalCategories, ...categoryCollection];
      jest.spyOn(categoryService, 'addCategoryToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ statusHistory });
      comp.ngOnInit();

      expect(categoryService.query).toHaveBeenCalled();
      expect(categoryService.addCategoryToCollectionIfMissing).toHaveBeenCalledWith(
        categoryCollection,
        ...additionalCategories.map(expect.objectContaining)
      );
      expect(comp.categoriesSharedCollection).toEqual(expectedCollection);
    });

    it('Should call Inventory query and add missing value', () => {
      const statusHistory: IStatusHistory = { id: 456 };
      const inventory: IInventory = { id: 12178 };
      statusHistory.inventory = inventory;

      const inventoryCollection: IInventory[] = [{ id: 377 }];
      jest.spyOn(inventoryService, 'query').mockReturnValue(of(new HttpResponse({ body: inventoryCollection })));
      const additionalInventories = [inventory];
      const expectedCollection: IInventory[] = [...additionalInventories, ...inventoryCollection];
      jest.spyOn(inventoryService, 'addInventoryToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ statusHistory });
      comp.ngOnInit();

      expect(inventoryService.query).toHaveBeenCalled();
      expect(inventoryService.addInventoryToCollectionIfMissing).toHaveBeenCalledWith(
        inventoryCollection,
        ...additionalInventories.map(expect.objectContaining)
      );
      expect(comp.inventoriesSharedCollection).toEqual(expectedCollection);
    });

    it('Should call Cart query and add missing value', () => {
      const statusHistory: IStatusHistory = { id: 456 };
      const cart: ICart = { id: 2398 };
      statusHistory.cart = cart;

      const cartCollection: ICart[] = [{ id: 31077 }];
      jest.spyOn(cartService, 'query').mockReturnValue(of(new HttpResponse({ body: cartCollection })));
      const additionalCarts = [cart];
      const expectedCollection: ICart[] = [...additionalCarts, ...cartCollection];
      jest.spyOn(cartService, 'addCartToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ statusHistory });
      comp.ngOnInit();

      expect(cartService.query).toHaveBeenCalled();
      expect(cartService.addCartToCollectionIfMissing).toHaveBeenCalledWith(
        cartCollection,
        ...additionalCarts.map(expect.objectContaining)
      );
      expect(comp.cartsSharedCollection).toEqual(expectedCollection);
    });

    it('Should call Wishlist query and add missing value', () => {
      const statusHistory: IStatusHistory = { id: 456 };
      const wishlist: IWishlist = { id: 72074 };
      statusHistory.wishlist = wishlist;

      const wishlistCollection: IWishlist[] = [{ id: 70354 }];
      jest.spyOn(wishlistService, 'query').mockReturnValue(of(new HttpResponse({ body: wishlistCollection })));
      const additionalWishlists = [wishlist];
      const expectedCollection: IWishlist[] = [...additionalWishlists, ...wishlistCollection];
      jest.spyOn(wishlistService, 'addWishlistToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ statusHistory });
      comp.ngOnInit();

      expect(wishlistService.query).toHaveBeenCalled();
      expect(wishlistService.addWishlistToCollectionIfMissing).toHaveBeenCalledWith(
        wishlistCollection,
        ...additionalWishlists.map(expect.objectContaining)
      );
      expect(comp.wishlistsSharedCollection).toEqual(expectedCollection);
    });

    it('Should update editForm', () => {
      const statusHistory: IStatusHistory = { id: 456 };
      const createdBy: IUser = { id: 90727 };
      statusHistory.createdBy = createdBy;
      const modifiedBy: IUser = { id: 49225 };
      statusHistory.modifiedBy = modifiedBy;
      const changedBy: IUser = { id: 12064 };
      statusHistory.changedBy = changedBy;
      const order: IOrder = { id: 30320 };
      statusHistory.order = order;
      const product: IProduct = { id: 90404 };
      statusHistory.product = product;
      const user: IUserProfile = { id: 39794 };
      statusHistory.user = user;
      const vendor: IVendor = { id: 59798 };
      statusHistory.vendor = vendor;
      const payment: IPayment = { id: 197 };
      statusHistory.payment = payment;
      const returnOrder: IReturnOrder = { id: 68005 };
      statusHistory.returnOrder = returnOrder;
      const category: ICategory = { id: 99956 };
      statusHistory.category = category;
      const inventory: IInventory = { id: 60119 };
      statusHistory.inventory = inventory;
      const cart: ICart = { id: 21748 };
      statusHistory.cart = cart;
      const wishlist: IWishlist = { id: 27358 };
      statusHistory.wishlist = wishlist;

      activatedRoute.data = of({ statusHistory });
      comp.ngOnInit();

      expect(comp.usersSharedCollection).toContain(createdBy);
      expect(comp.usersSharedCollection).toContain(modifiedBy);
      expect(comp.usersSharedCollection).toContain(changedBy);
      expect(comp.ordersSharedCollection).toContain(order);
      expect(comp.productsSharedCollection).toContain(product);
      expect(comp.userProfilesSharedCollection).toContain(user);
      expect(comp.vendorsSharedCollection).toContain(vendor);
      expect(comp.paymentsSharedCollection).toContain(payment);
      expect(comp.returnOrdersSharedCollection).toContain(returnOrder);
      expect(comp.categoriesSharedCollection).toContain(category);
      expect(comp.inventoriesSharedCollection).toContain(inventory);
      expect(comp.cartsSharedCollection).toContain(cart);
      expect(comp.wishlistsSharedCollection).toContain(wishlist);
      expect(comp.statusHistory).toEqual(statusHistory);
    });
  });

  describe('save', () => {
    it('Should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IStatusHistory>>();
      const statusHistory = { id: 123 };
      jest.spyOn(statusHistoryFormService, 'getStatusHistory').mockReturnValue(statusHistory);
      jest.spyOn(statusHistoryService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ statusHistory });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: statusHistory }));
      saveSubject.complete();

      // THEN
      expect(statusHistoryFormService.getStatusHistory).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(statusHistoryService.update).toHaveBeenCalledWith(expect.objectContaining(statusHistory));
      expect(comp.isSaving).toEqual(false);
    });

    it('Should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IStatusHistory>>();
      const statusHistory = { id: 123 };
      jest.spyOn(statusHistoryFormService, 'getStatusHistory').mockReturnValue({ id: null });
      jest.spyOn(statusHistoryService, 'create').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ statusHistory: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: statusHistory }));
      saveSubject.complete();

      // THEN
      expect(statusHistoryFormService.getStatusHistory).toHaveBeenCalled();
      expect(statusHistoryService.create).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('Should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IStatusHistory>>();
      const statusHistory = { id: 123 };
      jest.spyOn(statusHistoryService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ statusHistory });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(statusHistoryService.update).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).not.toHaveBeenCalled();
    });
  });

  describe('Compare relationships', () => {
    describe('compareUser', () => {
      it('Should forward to userService', () => {
        const entity = { id: 123 };
        const entity2 = { id: 456 };
        jest.spyOn(userService, 'compareUser');
        comp.compareUser(entity, entity2);
        expect(userService.compareUser).toHaveBeenCalledWith(entity, entity2);
      });
    });

    describe('compareOrder', () => {
      it('Should forward to orderService', () => {
        const entity = { id: 123 };
        const entity2 = { id: 456 };
        jest.spyOn(orderService, 'compareOrder');
        comp.compareOrder(entity, entity2);
        expect(orderService.compareOrder).toHaveBeenCalledWith(entity, entity2);
      });
    });

    describe('compareProduct', () => {
      it('Should forward to productService', () => {
        const entity = { id: 123 };
        const entity2 = { id: 456 };
        jest.spyOn(productService, 'compareProduct');
        comp.compareProduct(entity, entity2);
        expect(productService.compareProduct).toHaveBeenCalledWith(entity, entity2);
      });
    });

    describe('compareUserProfile', () => {
      it('Should forward to userProfileService', () => {
        const entity = { id: 123 };
        const entity2 = { id: 456 };
        jest.spyOn(userProfileService, 'compareUserProfile');
        comp.compareUserProfile(entity, entity2);
        expect(userProfileService.compareUserProfile).toHaveBeenCalledWith(entity, entity2);
      });
    });

    describe('compareVendor', () => {
      it('Should forward to vendorService', () => {
        const entity = { id: 123 };
        const entity2 = { id: 456 };
        jest.spyOn(vendorService, 'compareVendor');
        comp.compareVendor(entity, entity2);
        expect(vendorService.compareVendor).toHaveBeenCalledWith(entity, entity2);
      });
    });

    describe('comparePayment', () => {
      it('Should forward to paymentService', () => {
        const entity = { id: 123 };
        const entity2 = { id: 456 };
        jest.spyOn(paymentService, 'comparePayment');
        comp.comparePayment(entity, entity2);
        expect(paymentService.comparePayment).toHaveBeenCalledWith(entity, entity2);
      });
    });

    describe('compareReturnOrder', () => {
      it('Should forward to returnOrderService', () => {
        const entity = { id: 123 };
        const entity2 = { id: 456 };
        jest.spyOn(returnOrderService, 'compareReturnOrder');
        comp.compareReturnOrder(entity, entity2);
        expect(returnOrderService.compareReturnOrder).toHaveBeenCalledWith(entity, entity2);
      });
    });

    describe('compareCategory', () => {
      it('Should forward to categoryService', () => {
        const entity = { id: 123 };
        const entity2 = { id: 456 };
        jest.spyOn(categoryService, 'compareCategory');
        comp.compareCategory(entity, entity2);
        expect(categoryService.compareCategory).toHaveBeenCalledWith(entity, entity2);
      });
    });

    describe('compareInventory', () => {
      it('Should forward to inventoryService', () => {
        const entity = { id: 123 };
        const entity2 = { id: 456 };
        jest.spyOn(inventoryService, 'compareInventory');
        comp.compareInventory(entity, entity2);
        expect(inventoryService.compareInventory).toHaveBeenCalledWith(entity, entity2);
      });
    });

    describe('compareCart', () => {
      it('Should forward to cartService', () => {
        const entity = { id: 123 };
        const entity2 = { id: 456 };
        jest.spyOn(cartService, 'compareCart');
        comp.compareCart(entity, entity2);
        expect(cartService.compareCart).toHaveBeenCalledWith(entity, entity2);
      });
    });

    describe('compareWishlist', () => {
      it('Should forward to wishlistService', () => {
        const entity = { id: 123 };
        const entity2 = { id: 456 };
        jest.spyOn(wishlistService, 'compareWishlist');
        comp.compareWishlist(entity, entity2);
        expect(wishlistService.compareWishlist).toHaveBeenCalledWith(entity, entity2);
      });
    });
  });
});
