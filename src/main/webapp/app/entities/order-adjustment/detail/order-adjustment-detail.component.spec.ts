import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';
import { of } from 'rxjs';

import { OrderAdjustmentDetailComponent } from './order-adjustment-detail.component';

describe('OrderAdjustment Management Detail Component', () => {
  let comp: OrderAdjustmentDetailComponent;
  let fixture: ComponentFixture<OrderAdjustmentDetailComponent>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      declarations: [OrderAdjustmentDetailComponent],
      providers: [
        {
          provide: ActivatedRoute,
          useValue: { data: of({ orderAdjustment: { id: 123 } }) },
        },
      ],
    })
      .overrideTemplate(OrderAdjustmentDetailComponent, '')
      .compileComponents();
    fixture = TestBed.createComponent(OrderAdjustmentDetailComponent);
    comp = fixture.componentInstance;
  });

  describe('OnInit', () => {
    it('Should load orderAdjustment on init', () => {
      // WHEN
      comp.ngOnInit();

      // THEN
      expect(comp.orderAdjustment).toEqual(expect.objectContaining({ id: 123 }));
    });
  });
});
