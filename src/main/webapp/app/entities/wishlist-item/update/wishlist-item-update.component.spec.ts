import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpResponse } from '@angular/common/http';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { FormBuilder } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { RouterTestingModule } from '@angular/router/testing';
import { of, Subject, from } from 'rxjs';

import { WishlistItemFormService } from './wishlist-item-form.service';
import { WishlistItemService } from '../service/wishlist-item.service';
import { IWishlistItem } from '../wishlist-item.model';
import { IProductVariant } from 'app/entities/product-variant/product-variant.model';
import { ProductVariantService } from 'app/entities/product-variant/service/product-variant.service';
import { IProduct } from 'app/entities/product/product.model';
import { ProductService } from 'app/entities/product/service/product.service';
import { IWishlist } from 'app/entities/wishlist/wishlist.model';
import { WishlistService } from 'app/entities/wishlist/service/wishlist.service';

import { WishlistItemUpdateComponent } from './wishlist-item-update.component';

describe('WishlistItem Management Update Component', () => {
  let comp: WishlistItemUpdateComponent;
  let fixture: ComponentFixture<WishlistItemUpdateComponent>;
  let activatedRoute: ActivatedRoute;
  let wishlistItemFormService: WishlistItemFormService;
  let wishlistItemService: WishlistItemService;
  let productVariantService: ProductVariantService;
  let productService: ProductService;
  let wishlistService: WishlistService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule, RouterTestingModule.withRoutes([])],
      declarations: [WishlistItemUpdateComponent],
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
      .overrideTemplate(WishlistItemUpdateComponent, '')
      .compileComponents();

    fixture = TestBed.createComponent(WishlistItemUpdateComponent);
    activatedRoute = TestBed.inject(ActivatedRoute);
    wishlistItemFormService = TestBed.inject(WishlistItemFormService);
    wishlistItemService = TestBed.inject(WishlistItemService);
    productVariantService = TestBed.inject(ProductVariantService);
    productService = TestBed.inject(ProductService);
    wishlistService = TestBed.inject(WishlistService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('Should call ProductVariant query and add missing value', () => {
      const wishlistItem: IWishlistItem = { id: 456 };
      const variant: IProductVariant = { id: 61790 };
      wishlistItem.variant = variant;

      const productVariantCollection: IProductVariant[] = [{ id: 53577 }];
      jest.spyOn(productVariantService, 'query').mockReturnValue(of(new HttpResponse({ body: productVariantCollection })));
      const additionalProductVariants = [variant];
      const expectedCollection: IProductVariant[] = [...additionalProductVariants, ...productVariantCollection];
      jest.spyOn(productVariantService, 'addProductVariantToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ wishlistItem });
      comp.ngOnInit();

      expect(productVariantService.query).toHaveBeenCalled();
      expect(productVariantService.addProductVariantToCollectionIfMissing).toHaveBeenCalledWith(
        productVariantCollection,
        ...additionalProductVariants.map(expect.objectContaining)
      );
      expect(comp.productVariantsSharedCollection).toEqual(expectedCollection);
    });

    it('Should call Product query and add missing value', () => {
      const wishlistItem: IWishlistItem = { id: 456 };
      const product: IProduct = { id: 73244 };
      wishlistItem.product = product;

      const productCollection: IProduct[] = [{ id: 53988 }];
      jest.spyOn(productService, 'query').mockReturnValue(of(new HttpResponse({ body: productCollection })));
      const additionalProducts = [product];
      const expectedCollection: IProduct[] = [...additionalProducts, ...productCollection];
      jest.spyOn(productService, 'addProductToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ wishlistItem });
      comp.ngOnInit();

      expect(productService.query).toHaveBeenCalled();
      expect(productService.addProductToCollectionIfMissing).toHaveBeenCalledWith(
        productCollection,
        ...additionalProducts.map(expect.objectContaining)
      );
      expect(comp.productsSharedCollection).toEqual(expectedCollection);
    });

    it('Should call Wishlist query and add missing value', () => {
      const wishlistItem: IWishlistItem = { id: 456 };
      const wishlist: IWishlist = { id: 56684 };
      wishlistItem.wishlist = wishlist;

      const wishlistCollection: IWishlist[] = [{ id: 65909 }];
      jest.spyOn(wishlistService, 'query').mockReturnValue(of(new HttpResponse({ body: wishlistCollection })));
      const additionalWishlists = [wishlist];
      const expectedCollection: IWishlist[] = [...additionalWishlists, ...wishlistCollection];
      jest.spyOn(wishlistService, 'addWishlistToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ wishlistItem });
      comp.ngOnInit();

      expect(wishlistService.query).toHaveBeenCalled();
      expect(wishlistService.addWishlistToCollectionIfMissing).toHaveBeenCalledWith(
        wishlistCollection,
        ...additionalWishlists.map(expect.objectContaining)
      );
      expect(comp.wishlistsSharedCollection).toEqual(expectedCollection);
    });

    it('Should update editForm', () => {
      const wishlistItem: IWishlistItem = { id: 456 };
      const variant: IProductVariant = { id: 11780 };
      wishlistItem.variant = variant;
      const product: IProduct = { id: 11534 };
      wishlistItem.product = product;
      const wishlist: IWishlist = { id: 84370 };
      wishlistItem.wishlist = wishlist;

      activatedRoute.data = of({ wishlistItem });
      comp.ngOnInit();

      expect(comp.productVariantsSharedCollection).toContain(variant);
      expect(comp.productsSharedCollection).toContain(product);
      expect(comp.wishlistsSharedCollection).toContain(wishlist);
      expect(comp.wishlistItem).toEqual(wishlistItem);
    });
  });

  describe('save', () => {
    it('Should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IWishlistItem>>();
      const wishlistItem = { id: 123 };
      jest.spyOn(wishlistItemFormService, 'getWishlistItem').mockReturnValue(wishlistItem);
      jest.spyOn(wishlistItemService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ wishlistItem });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: wishlistItem }));
      saveSubject.complete();

      // THEN
      expect(wishlistItemFormService.getWishlistItem).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(wishlistItemService.update).toHaveBeenCalledWith(expect.objectContaining(wishlistItem));
      expect(comp.isSaving).toEqual(false);
    });

    it('Should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IWishlistItem>>();
      const wishlistItem = { id: 123 };
      jest.spyOn(wishlistItemFormService, 'getWishlistItem').mockReturnValue({ id: null });
      jest.spyOn(wishlistItemService, 'create').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ wishlistItem: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: wishlistItem }));
      saveSubject.complete();

      // THEN
      expect(wishlistItemFormService.getWishlistItem).toHaveBeenCalled();
      expect(wishlistItemService.create).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('Should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IWishlistItem>>();
      const wishlistItem = { id: 123 };
      jest.spyOn(wishlistItemService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ wishlistItem });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(wishlistItemService.update).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).not.toHaveBeenCalled();
    });
  });

  describe('Compare relationships', () => {
    describe('compareProductVariant', () => {
      it('Should forward to productVariantService', () => {
        const entity = { id: 123 };
        const entity2 = { id: 456 };
        jest.spyOn(productVariantService, 'compareProductVariant');
        comp.compareProductVariant(entity, entity2);
        expect(productVariantService.compareProductVariant).toHaveBeenCalledWith(entity, entity2);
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
