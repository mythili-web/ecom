import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';
import { of } from 'rxjs';

import { SupportMetricsDetailComponent } from './support-metrics-detail.component';

describe('SupportMetrics Management Detail Component', () => {
  let comp: SupportMetricsDetailComponent;
  let fixture: ComponentFixture<SupportMetricsDetailComponent>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      declarations: [SupportMetricsDetailComponent],
      providers: [
        {
          provide: ActivatedRoute,
          useValue: { data: of({ supportMetrics: { id: 123 } }) },
        },
      ],
    })
      .overrideTemplate(SupportMetricsDetailComponent, '')
      .compileComponents();
    fixture = TestBed.createComponent(SupportMetricsDetailComponent);
    comp = fixture.componentInstance;
  });

  describe('OnInit', () => {
    it('Should load supportMetrics on init', () => {
      // WHEN
      comp.ngOnInit();

      // THEN
      expect(comp.supportMetrics).toEqual(expect.objectContaining({ id: 123 }));
    });
  });
});
