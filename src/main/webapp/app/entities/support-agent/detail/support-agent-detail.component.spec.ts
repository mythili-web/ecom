import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';
import { of } from 'rxjs';

import { SupportAgentDetailComponent } from './support-agent-detail.component';

describe('SupportAgent Management Detail Component', () => {
  let comp: SupportAgentDetailComponent;
  let fixture: ComponentFixture<SupportAgentDetailComponent>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      declarations: [SupportAgentDetailComponent],
      providers: [
        {
          provide: ActivatedRoute,
          useValue: { data: of({ supportAgent: { id: 123 } }) },
        },
      ],
    })
      .overrideTemplate(SupportAgentDetailComponent, '')
      .compileComponents();
    fixture = TestBed.createComponent(SupportAgentDetailComponent);
    comp = fixture.componentInstance;
  });

  describe('OnInit', () => {
    it('Should load supportAgent on init', () => {
      // WHEN
      comp.ngOnInit();

      // THEN
      expect(comp.supportAgent).toEqual(expect.objectContaining({ id: 123 }));
    });
  });
});
