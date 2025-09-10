import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';
import { of } from 'rxjs';

import { ProductMediaVariantDetailComponent } from './product-media-variant-detail.component';

describe('ProductMediaVariant Management Detail Component', () => {
  let comp: ProductMediaVariantDetailComponent;
  let fixture: ComponentFixture<ProductMediaVariantDetailComponent>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      declarations: [ProductMediaVariantDetailComponent],
      providers: [
        {
          provide: ActivatedRoute,
          useValue: { data: of({ productMediaVariant: { id: 123 } }) },
        },
      ],
    })
      .overrideTemplate(ProductMediaVariantDetailComponent, '')
      .compileComponents();
    fixture = TestBed.createComponent(ProductMediaVariantDetailComponent);
    comp = fixture.componentInstance;
  });

  describe('OnInit', () => {
    it('Should load productMediaVariant on init', () => {
      // WHEN
      comp.ngOnInit();

      // THEN
      expect(comp.productMediaVariant).toEqual(expect.objectContaining({ id: 123 }));
    });
  });
});
