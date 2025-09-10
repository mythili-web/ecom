import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';
import { of } from 'rxjs';

import { ShipmentTrackingDetailComponent } from './shipment-tracking-detail.component';

describe('ShipmentTracking Management Detail Component', () => {
  let comp: ShipmentTrackingDetailComponent;
  let fixture: ComponentFixture<ShipmentTrackingDetailComponent>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      declarations: [ShipmentTrackingDetailComponent],
      providers: [
        {
          provide: ActivatedRoute,
          useValue: { data: of({ shipmentTracking: { id: 123 } }) },
        },
      ],
    })
      .overrideTemplate(ShipmentTrackingDetailComponent, '')
      .compileComponents();
    fixture = TestBed.createComponent(ShipmentTrackingDetailComponent);
    comp = fixture.componentInstance;
  });

  describe('OnInit', () => {
    it('Should load shipmentTracking on init', () => {
      // WHEN
      comp.ngOnInit();

      // THEN
      expect(comp.shipmentTracking).toEqual(expect.objectContaining({ id: 123 }));
    });
  });
});
