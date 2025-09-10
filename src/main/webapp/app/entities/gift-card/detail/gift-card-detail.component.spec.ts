import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';
import { of } from 'rxjs';

import { GiftCardDetailComponent } from './gift-card-detail.component';

describe('GiftCard Management Detail Component', () => {
  let comp: GiftCardDetailComponent;
  let fixture: ComponentFixture<GiftCardDetailComponent>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      declarations: [GiftCardDetailComponent],
      providers: [
        {
          provide: ActivatedRoute,
          useValue: { data: of({ giftCard: { id: 123 } }) },
        },
      ],
    })
      .overrideTemplate(GiftCardDetailComponent, '')
      .compileComponents();
    fixture = TestBed.createComponent(GiftCardDetailComponent);
    comp = fixture.componentInstance;
  });

  describe('OnInit', () => {
    it('Should load giftCard on init', () => {
      // WHEN
      comp.ngOnInit();

      // THEN
      expect(comp.giftCard).toEqual(expect.objectContaining({ id: 123 }));
    });
  });
});
