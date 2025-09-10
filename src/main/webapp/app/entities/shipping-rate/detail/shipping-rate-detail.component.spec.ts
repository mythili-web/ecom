import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';
import { of } from 'rxjs';

import { ShippingRateDetailComponent } from './shipping-rate-detail.component';

describe('ShippingRate Management Detail Component', () => {
  let comp: ShippingRateDetailComponent;
  let fixture: ComponentFixture<ShippingRateDetailComponent>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      declarations: [ShippingRateDetailComponent],
      providers: [
        {
          provide: ActivatedRoute,
          useValue: { data: of({ shippingRate: { id: 123 } }) },
        },
      ],
    })
      .overrideTemplate(ShippingRateDetailComponent, '')
      .compileComponents();
    fixture = TestBed.createComponent(ShippingRateDetailComponent);
    comp = fixture.componentInstance;
  });

  describe('OnInit', () => {
    it('Should load shippingRate on init', () => {
      // WHEN
      comp.ngOnInit();

      // THEN
      expect(comp.shippingRate).toEqual(expect.objectContaining({ id: 123 }));
    });
  });
});
