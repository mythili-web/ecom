import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';
import { of } from 'rxjs';

import { OrderAddressDetailComponent } from './order-address-detail.component';

describe('OrderAddress Management Detail Component', () => {
  let comp: OrderAddressDetailComponent;
  let fixture: ComponentFixture<OrderAddressDetailComponent>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      declarations: [OrderAddressDetailComponent],
      providers: [
        {
          provide: ActivatedRoute,
          useValue: { data: of({ orderAddress: { id: 123 } }) },
        },
      ],
    })
      .overrideTemplate(OrderAddressDetailComponent, '')
      .compileComponents();
    fixture = TestBed.createComponent(OrderAddressDetailComponent);
    comp = fixture.componentInstance;
  });

  describe('OnInit', () => {
    it('Should load orderAddress on init', () => {
      // WHEN
      comp.ngOnInit();

      // THEN
      expect(comp.orderAddress).toEqual(expect.objectContaining({ id: 123 }));
    });
  });
});
