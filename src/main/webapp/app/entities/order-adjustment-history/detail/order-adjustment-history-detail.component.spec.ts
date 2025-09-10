import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';
import { of } from 'rxjs';

import { OrderAdjustmentHistoryDetailComponent } from './order-adjustment-history-detail.component';

describe('OrderAdjustmentHistory Management Detail Component', () => {
  let comp: OrderAdjustmentHistoryDetailComponent;
  let fixture: ComponentFixture<OrderAdjustmentHistoryDetailComponent>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      declarations: [OrderAdjustmentHistoryDetailComponent],
      providers: [
        {
          provide: ActivatedRoute,
          useValue: { data: of({ orderAdjustmentHistory: { id: 123 } }) },
        },
      ],
    })
      .overrideTemplate(OrderAdjustmentHistoryDetailComponent, '')
      .compileComponents();
    fixture = TestBed.createComponent(OrderAdjustmentHistoryDetailComponent);
    comp = fixture.componentInstance;
  });

  describe('OnInit', () => {
    it('Should load orderAdjustmentHistory on init', () => {
      // WHEN
      comp.ngOnInit();

      // THEN
      expect(comp.orderAdjustmentHistory).toEqual(expect.objectContaining({ id: 123 }));
    });
  });
});
