import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';
import { of } from 'rxjs';

import { TicketMessageDetailComponent } from './ticket-message-detail.component';

describe('TicketMessage Management Detail Component', () => {
  let comp: TicketMessageDetailComponent;
  let fixture: ComponentFixture<TicketMessageDetailComponent>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      declarations: [TicketMessageDetailComponent],
      providers: [
        {
          provide: ActivatedRoute,
          useValue: { data: of({ ticketMessage: { id: 123 } }) },
        },
      ],
    })
      .overrideTemplate(TicketMessageDetailComponent, '')
      .compileComponents();
    fixture = TestBed.createComponent(TicketMessageDetailComponent);
    comp = fixture.componentInstance;
  });

  describe('OnInit', () => {
    it('Should load ticketMessage on init', () => {
      // WHEN
      comp.ngOnInit();

      // THEN
      expect(comp.ticketMessage).toEqual(expect.objectContaining({ id: 123 }));
    });
  });
});
