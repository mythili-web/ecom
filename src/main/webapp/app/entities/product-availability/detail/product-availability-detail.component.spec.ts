import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';
import { of } from 'rxjs';

import { ProductAvailabilityDetailComponent } from './product-availability-detail.component';

describe('ProductAvailability Management Detail Component', () => {
  let comp: ProductAvailabilityDetailComponent;
  let fixture: ComponentFixture<ProductAvailabilityDetailComponent>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      declarations: [ProductAvailabilityDetailComponent],
      providers: [
        {
          provide: ActivatedRoute,
          useValue: { data: of({ productAvailability: { id: 123 } }) },
        },
      ],
    })
      .overrideTemplate(ProductAvailabilityDetailComponent, '')
      .compileComponents();
    fixture = TestBed.createComponent(ProductAvailabilityDetailComponent);
    comp = fixture.componentInstance;
  });

  describe('OnInit', () => {
    it('Should load productAvailability on init', () => {
      // WHEN
      comp.ngOnInit();

      // THEN
      expect(comp.productAvailability).toEqual(expect.objectContaining({ id: 123 }));
    });
  });
});
