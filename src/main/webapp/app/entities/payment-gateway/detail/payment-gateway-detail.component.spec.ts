import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';
import { of } from 'rxjs';

import { PaymentGatewayDetailComponent } from './payment-gateway-detail.component';

describe('PaymentGateway Management Detail Component', () => {
  let comp: PaymentGatewayDetailComponent;
  let fixture: ComponentFixture<PaymentGatewayDetailComponent>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      declarations: [PaymentGatewayDetailComponent],
      providers: [
        {
          provide: ActivatedRoute,
          useValue: { data: of({ paymentGateway: { id: 123 } }) },
        },
      ],
    })
      .overrideTemplate(PaymentGatewayDetailComponent, '')
      .compileComponents();
    fixture = TestBed.createComponent(PaymentGatewayDetailComponent);
    comp = fixture.componentInstance;
  });

  describe('OnInit', () => {
    it('Should load paymentGateway on init', () => {
      // WHEN
      comp.ngOnInit();

      // THEN
      expect(comp.paymentGateway).toEqual(expect.objectContaining({ id: 123 }));
    });
  });
});
