import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';
import { of } from 'rxjs';

import { RegionalPaymentMethodDetailComponent } from './regional-payment-method-detail.component';

describe('RegionalPaymentMethod Management Detail Component', () => {
  let comp: RegionalPaymentMethodDetailComponent;
  let fixture: ComponentFixture<RegionalPaymentMethodDetailComponent>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      declarations: [RegionalPaymentMethodDetailComponent],
      providers: [
        {
          provide: ActivatedRoute,
          useValue: { data: of({ regionalPaymentMethod: { id: 123 } }) },
        },
      ],
    })
      .overrideTemplate(RegionalPaymentMethodDetailComponent, '')
      .compileComponents();
    fixture = TestBed.createComponent(RegionalPaymentMethodDetailComponent);
    comp = fixture.componentInstance;
  });

  describe('OnInit', () => {
    it('Should load regionalPaymentMethod on init', () => {
      // WHEN
      comp.ngOnInit();

      // THEN
      expect(comp.regionalPaymentMethod).toEqual(expect.objectContaining({ id: 123 }));
    });
  });
});
