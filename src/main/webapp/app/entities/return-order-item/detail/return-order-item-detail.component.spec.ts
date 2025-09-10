import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';
import { of } from 'rxjs';

import { ReturnOrderItemDetailComponent } from './return-order-item-detail.component';

describe('ReturnOrderItem Management Detail Component', () => {
  let comp: ReturnOrderItemDetailComponent;
  let fixture: ComponentFixture<ReturnOrderItemDetailComponent>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      declarations: [ReturnOrderItemDetailComponent],
      providers: [
        {
          provide: ActivatedRoute,
          useValue: { data: of({ returnOrderItem: { id: 123 } }) },
        },
      ],
    })
      .overrideTemplate(ReturnOrderItemDetailComponent, '')
      .compileComponents();
    fixture = TestBed.createComponent(ReturnOrderItemDetailComponent);
    comp = fixture.componentInstance;
  });

  describe('OnInit', () => {
    it('Should load returnOrderItem on init', () => {
      // WHEN
      comp.ngOnInit();

      // THEN
      expect(comp.returnOrderItem).toEqual(expect.objectContaining({ id: 123 }));
    });
  });
});
