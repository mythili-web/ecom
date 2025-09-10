import { TestBed } from '@angular/core/testing';

import { sampleWithRequiredData, sampleWithNewData } from '../wishlist-item.test-samples';

import { WishlistItemFormService } from './wishlist-item-form.service';

describe('WishlistItem Form Service', () => {
  let service: WishlistItemFormService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(WishlistItemFormService);
  });

  describe('Service methods', () => {
    describe('createWishlistItemFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createWishlistItemFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            addedAt: expect.any(Object),
            priority: expect.any(Object),
            notes: expect.any(Object),
            variant: expect.any(Object),
            product: expect.any(Object),
            wishlist: expect.any(Object),
          })
        );
      });

      it('passing IWishlistItem should create a new form with FormGroup', () => {
        const formGroup = service.createWishlistItemFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            addedAt: expect.any(Object),
            priority: expect.any(Object),
            notes: expect.any(Object),
            variant: expect.any(Object),
            product: expect.any(Object),
            wishlist: expect.any(Object),
          })
        );
      });
    });

    describe('getWishlistItem', () => {
      it('should return NewWishlistItem for default WishlistItem initial value', () => {
        // eslint-disable-next-line @typescript-eslint/no-unused-vars
        const formGroup = service.createWishlistItemFormGroup(sampleWithNewData);

        const wishlistItem = service.getWishlistItem(formGroup) as any;

        expect(wishlistItem).toMatchObject(sampleWithNewData);
      });

      it('should return NewWishlistItem for empty WishlistItem initial value', () => {
        const formGroup = service.createWishlistItemFormGroup();

        const wishlistItem = service.getWishlistItem(formGroup) as any;

        expect(wishlistItem).toMatchObject({});
      });

      it('should return IWishlistItem', () => {
        const formGroup = service.createWishlistItemFormGroup(sampleWithRequiredData);

        const wishlistItem = service.getWishlistItem(formGroup) as any;

        expect(wishlistItem).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing IWishlistItem should not enable id FormControl', () => {
        const formGroup = service.createWishlistItemFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewWishlistItem should disable id FormControl', () => {
        const formGroup = service.createWishlistItemFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
