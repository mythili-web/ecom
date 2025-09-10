import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';
import { of } from 'rxjs';

import { GiftCardDesignDetailComponent } from './gift-card-design-detail.component';

describe('GiftCardDesign Management Detail Component', () => {
  let comp: GiftCardDesignDetailComponent;
  let fixture: ComponentFixture<GiftCardDesignDetailComponent>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      declarations: [GiftCardDesignDetailComponent],
      providers: [
        {
          provide: ActivatedRoute,
          useValue: { data: of({ giftCardDesign: { id: 123 } }) },
        },
      ],
    })
      .overrideTemplate(GiftCardDesignDetailComponent, '')
      .compileComponents();
    fixture = TestBed.createComponent(GiftCardDesignDetailComponent);
    comp = fixture.componentInstance;
  });

  describe('OnInit', () => {
    it('Should load giftCardDesign on init', () => {
      // WHEN
      comp.ngOnInit();

      // THEN
      expect(comp.giftCardDesign).toEqual(expect.objectContaining({ id: 123 }));
    });
  });
});
