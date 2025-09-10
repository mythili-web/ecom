import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';
import { of } from 'rxjs';

import { ProductMediaDetailComponent } from './product-media-detail.component';

describe('ProductMedia Management Detail Component', () => {
  let comp: ProductMediaDetailComponent;
  let fixture: ComponentFixture<ProductMediaDetailComponent>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      declarations: [ProductMediaDetailComponent],
      providers: [
        {
          provide: ActivatedRoute,
          useValue: { data: of({ productMedia: { id: 123 } }) },
        },
      ],
    })
      .overrideTemplate(ProductMediaDetailComponent, '')
      .compileComponents();
    fixture = TestBed.createComponent(ProductMediaDetailComponent);
    comp = fixture.componentInstance;
  });

  describe('OnInit', () => {
    it('Should load productMedia on init', () => {
      // WHEN
      comp.ngOnInit();

      // THEN
      expect(comp.productMedia).toEqual(expect.objectContaining({ id: 123 }));
    });
  });
});
