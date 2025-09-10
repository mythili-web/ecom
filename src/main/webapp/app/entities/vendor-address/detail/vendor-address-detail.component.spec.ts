import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';
import { of } from 'rxjs';

import { VendorAddressDetailComponent } from './vendor-address-detail.component';

describe('VendorAddress Management Detail Component', () => {
  let comp: VendorAddressDetailComponent;
  let fixture: ComponentFixture<VendorAddressDetailComponent>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      declarations: [VendorAddressDetailComponent],
      providers: [
        {
          provide: ActivatedRoute,
          useValue: { data: of({ vendorAddress: { id: 123 } }) },
        },
      ],
    })
      .overrideTemplate(VendorAddressDetailComponent, '')
      .compileComponents();
    fixture = TestBed.createComponent(VendorAddressDetailComponent);
    comp = fixture.componentInstance;
  });

  describe('OnInit', () => {
    it('Should load vendorAddress on init', () => {
      // WHEN
      comp.ngOnInit();

      // THEN
      expect(comp.vendorAddress).toEqual(expect.objectContaining({ id: 123 }));
    });
  });
});
