import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';
import { of } from 'rxjs';

import { CouponUsageDetailComponent } from './coupon-usage-detail.component';

describe('CouponUsage Management Detail Component', () => {
  let comp: CouponUsageDetailComponent;
  let fixture: ComponentFixture<CouponUsageDetailComponent>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      declarations: [CouponUsageDetailComponent],
      providers: [
        {
          provide: ActivatedRoute,
          useValue: { data: of({ couponUsage: { id: 123 } }) },
        },
      ],
    })
      .overrideTemplate(CouponUsageDetailComponent, '')
      .compileComponents();
    fixture = TestBed.createComponent(CouponUsageDetailComponent);
    comp = fixture.componentInstance;
  });

  describe('OnInit', () => {
    it('Should load couponUsage on init', () => {
      // WHEN
      comp.ngOnInit();

      // THEN
      expect(comp.couponUsage).toEqual(expect.objectContaining({ id: 123 }));
    });
  });
});
