import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';
import { of } from 'rxjs';

import { GiftCardTransactionDetailComponent } from './gift-card-transaction-detail.component';

describe('GiftCardTransaction Management Detail Component', () => {
  let comp: GiftCardTransactionDetailComponent;
  let fixture: ComponentFixture<GiftCardTransactionDetailComponent>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      declarations: [GiftCardTransactionDetailComponent],
      providers: [
        {
          provide: ActivatedRoute,
          useValue: { data: of({ giftCardTransaction: { id: 123 } }) },
        },
      ],
    })
      .overrideTemplate(GiftCardTransactionDetailComponent, '')
      .compileComponents();
    fixture = TestBed.createComponent(GiftCardTransactionDetailComponent);
    comp = fixture.componentInstance;
  });

  describe('OnInit', () => {
    it('Should load giftCardTransaction on init', () => {
      // WHEN
      comp.ngOnInit();

      // THEN
      expect(comp.giftCardTransaction).toEqual(expect.objectContaining({ id: 123 }));
    });
  });
});
