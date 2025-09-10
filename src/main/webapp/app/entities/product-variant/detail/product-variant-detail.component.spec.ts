import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';
import { of } from 'rxjs';

import { ProductVariantDetailComponent } from './product-variant-detail.component';

describe('ProductVariant Management Detail Component', () => {
  let comp: ProductVariantDetailComponent;
  let fixture: ComponentFixture<ProductVariantDetailComponent>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      declarations: [ProductVariantDetailComponent],
      providers: [
        {
          provide: ActivatedRoute,
          useValue: { data: of({ productVariant: { id: 123 } }) },
        },
      ],
    })
      .overrideTemplate(ProductVariantDetailComponent, '')
      .compileComponents();
    fixture = TestBed.createComponent(ProductVariantDetailComponent);
    comp = fixture.componentInstance;
  });

  describe('OnInit', () => {
    it('Should load productVariant on init', () => {
      // WHEN
      comp.ngOnInit();

      // THEN
      expect(comp.productVariant).toEqual(expect.objectContaining({ id: 123 }));
    });
  });
});
