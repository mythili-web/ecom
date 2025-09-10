import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';
import { of } from 'rxjs';

import { ShippingMethodDetailComponent } from './shipping-method-detail.component';

describe('ShippingMethod Management Detail Component', () => {
  let comp: ShippingMethodDetailComponent;
  let fixture: ComponentFixture<ShippingMethodDetailComponent>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      declarations: [ShippingMethodDetailComponent],
      providers: [
        {
          provide: ActivatedRoute,
          useValue: { data: of({ shippingMethod: { id: 123 } }) },
        },
      ],
    })
      .overrideTemplate(ShippingMethodDetailComponent, '')
      .compileComponents();
    fixture = TestBed.createComponent(ShippingMethodDetailComponent);
    comp = fixture.componentInstance;
  });

  describe('OnInit', () => {
    it('Should load shippingMethod on init', () => {
      // WHEN
      comp.ngOnInit();

      // THEN
      expect(comp.shippingMethod).toEqual(expect.objectContaining({ id: 123 }));
    });
  });
});
