import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';
import { of } from 'rxjs';

import { TicketEscalationDetailComponent } from './ticket-escalation-detail.component';

describe('TicketEscalation Management Detail Component', () => {
  let comp: TicketEscalationDetailComponent;
  let fixture: ComponentFixture<TicketEscalationDetailComponent>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      declarations: [TicketEscalationDetailComponent],
      providers: [
        {
          provide: ActivatedRoute,
          useValue: { data: of({ ticketEscalation: { id: 123 } }) },
        },
      ],
    })
      .overrideTemplate(TicketEscalationDetailComponent, '')
      .compileComponents();
    fixture = TestBed.createComponent(TicketEscalationDetailComponent);
    comp = fixture.componentInstance;
  });

  describe('OnInit', () => {
    it('Should load ticketEscalation on init', () => {
      // WHEN
      comp.ngOnInit();

      // THEN
      expect(comp.ticketEscalation).toEqual(expect.objectContaining({ id: 123 }));
    });
  });
});
