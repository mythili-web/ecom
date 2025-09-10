import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';
import { of } from 'rxjs';

import { PaymentMethodTypeDetailComponent } from './payment-method-type-detail.component';

describe('PaymentMethodType Management Detail Component', () => {
  let comp: PaymentMethodTypeDetailComponent;
  let fixture: ComponentFixture<PaymentMethodTypeDetailComponent>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      declarations: [PaymentMethodTypeDetailComponent],
      providers: [
        {
          provide: ActivatedRoute,
          useValue: { data: of({ paymentMethodType: { id: 123 } }) },
        },
      ],
    })
      .overrideTemplate(PaymentMethodTypeDetailComponent, '')
      .compileComponents();
    fixture = TestBed.createComponent(PaymentMethodTypeDetailComponent);
    comp = fixture.componentInstance;
  });

  describe('OnInit', () => {
    it('Should load paymentMethodType on init', () => {
      // WHEN
      comp.ngOnInit();

      // THEN
      expect(comp.paymentMethodType).toEqual(expect.objectContaining({ id: 123 }));
    });
  });
});
