import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';
import { of } from 'rxjs';

import { WishlistItemDetailComponent } from './wishlist-item-detail.component';

describe('WishlistItem Management Detail Component', () => {
  let comp: WishlistItemDetailComponent;
  let fixture: ComponentFixture<WishlistItemDetailComponent>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      declarations: [WishlistItemDetailComponent],
      providers: [
        {
          provide: ActivatedRoute,
          useValue: { data: of({ wishlistItem: { id: 123 } }) },
        },
      ],
    })
      .overrideTemplate(WishlistItemDetailComponent, '')
      .compileComponents();
    fixture = TestBed.createComponent(WishlistItemDetailComponent);
    comp = fixture.componentInstance;
  });

  describe('OnInit', () => {
    it('Should load wishlistItem on init', () => {
      // WHEN
      comp.ngOnInit();

      // THEN
      expect(comp.wishlistItem).toEqual(expect.objectContaining({ id: 123 }));
    });
  });
});
